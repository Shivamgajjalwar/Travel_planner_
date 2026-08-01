package com.travelplanner.service.impl;

import com.travelplanner.constants.BookingType;
import com.travelplanner.constants.BookingStatus;
import com.travelplanner.dto.admin.AdminBookingResponse;
import com.travelplanner.dto.admin.AdminBookingDetailsResponse;
import com.travelplanner.dto.admin.PagedBookingResponse;
import com.travelplanner.dto.admin.ReportOverviewResponse;
import com.travelplanner.dto.admin.MonthlyReportResponse;
import com.travelplanner.dto.admin.PopularDestinationResponse;
import com.travelplanner.dto.admin.BudgetSummaryResponse;
import com.travelplanner.dto.admin.AdminDashboardResponse;
import com.travelplanner.dto.admin.RecentActivityResponse;
import com.travelplanner.dto.admin.AdminUserResponse;
import com.travelplanner.dto.admin.AdminUserDetailsResponse;
import com.travelplanner.dto.admin.PagedUserResponse;
import com.travelplanner.entity.Booking;
import com.travelplanner.entity.Trip;
import com.travelplanner.entity.TripStatus;
import com.travelplanner.entity.User;
import com.travelplanner.entity.Role;
import com.travelplanner.dto.admin.AdminTripResponse;
import com.travelplanner.dto.admin.AdminTripDetailsResponse;
import com.travelplanner.dto.admin.PagedTripResponse;
import com.travelplanner.repository.BookingRepository;
import com.travelplanner.repository.BudgetRepository;
import com.travelplanner.repository.ExpenseRepository;
import com.travelplanner.repository.RecommendationItemRepository;
import com.travelplanner.repository.TripRepository;
import com.travelplanner.repository.UserRepository;
import com.travelplanner.repository.SystemSettingsRepository;
import com.travelplanner.entity.SystemSettings;
import com.travelplanner.dto.admin.AdminProfileResponse;
import com.travelplanner.dto.admin.AdminProfileUpdateRequest;
import com.travelplanner.dto.admin.AdminChangePasswordRequest;
import com.travelplanner.dto.admin.SystemSettingsResponse;
import com.travelplanner.dto.admin.SystemSettingsRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.travelplanner.service.interfaces.AdminService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.exception.InvalidPasswordException;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.HashMap;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final BookingRepository bookingRepository;
    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final RecommendationItemRepository recommendationItemRepository;
    private final SystemSettingsRepository systemSettingsRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(UserRepository userRepository, TripRepository tripRepository,
                            BookingRepository bookingRepository, BudgetRepository budgetRepository,
                            ExpenseRepository expenseRepository, RecommendationItemRepository recommendationItemRepository, SystemSettingsRepository systemSettingsRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tripRepository = tripRepository;
        this.bookingRepository = bookingRepository;
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.recommendationItemRepository = recommendationItemRepository;
        this.systemSettingsRepository = systemSettingsRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AdminDashboardResponse getDashboardSummary() {
        return new AdminDashboardResponse(
                userRepository.count(), tripRepository.count(),
                tripRepository.countByStatus(TripStatus.PLANNED),
                tripRepository.countByStatus(TripStatus.CONFIRMED),
                tripRepository.countByStatus(TripStatus.COMPLETED),
                tripRepository.countByStatus(TripStatus.CANCELLED),
                bookingRepository.countByBookingType(BookingType.FLIGHT),
                bookingRepository.countByBookingType(BookingType.TRAIN),
                bookingRepository.countByBookingType(BookingType.CAB),
                budgetRepository.count(), expenseRepository.count(), recommendationItemRepository.count());
    }

    @Override
    public List<RecentActivityResponse> getRecentActivity() {
        return Stream.of(
                        tripRepository.findTop10ByOrderByCreatedAtDesc().stream().map(this::tripActivity),
                        bookingRepository.findTop10ByOrderByCreatedAtDesc().stream().map(this::bookingActivity),
                        userRepository.findTop10ByOrderByCreatedAtDesc().stream()
                                .filter(user -> user.getCreatedAt() != null).map(this::userActivity))
                .flatMap(stream -> stream)
                .sorted(Comparator.comparing(RecentActivityResponse::date,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .toList();
    }

    @Override
    public PagedUserResponse getUsers(int page, int size, String sort) {
        return toPagedResponse(userRepository.findAll(pageable(page, size, sort)));
    }

    @Override
    public PagedUserResponse searchUsers(String term, int page, int size, String sort) {
        return toPagedResponse(userRepository.search(term == null ? "" : term.trim(), pageable(page, size, sort)));
    }

    @Override
    public PagedUserResponse filterUsers(Role role, Boolean enabled, int page, int size, String sort) {
        return toPagedResponse(userRepository.filter(role, enabled, pageable(page, size, sort)));
    }

    @Override
    public AdminUserDetailsResponse getUser(Integer id) {
        User user = findUser(id);
        long trips = tripRepository.countByCreatedById(id);
        long bookings = bookingRepository.countByUserId(id);
        long budgets = budgetRepository.findAll().stream().filter(budget -> tripRepository.findById(budget.getTripId())
                .map(trip -> trip.getCreatedBy().getId().equals(id)).orElse(false)).count();
        long expenses = expenseRepository.findAll().stream().filter(expense -> tripRepository.findById(expense.getTripId())
                .map(trip -> trip.getCreatedBy().getId().equals(id)).orElse(false)).count();
        return new AdminUserDetailsResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getAddress(),
                user.getRole(), isEnabled(user), user.getCreatedAt(), trips, bookings, budgets, expenses, 0);
    }

    @Override
    @Transactional
    public AdminUserResponse updateUserStatus(Integer id, boolean enabled) {
        User user = findUser(id);
        user.setEnabled(enabled);
        return toUserResponse(user);
    }

    @Override
    @Transactional
    public void deleteUser(Integer id, String currentAdminEmail) {
        User user = findUser(id);
        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new IllegalArgumentException("Administrators cannot delete their own account.");
        }
        if (tripRepository.countByCreatedById(id) > 0 || bookingRepository.countByUserId(id) > 0) {
            throw new IllegalStateException("This user cannot be deleted because they have trips or bookings. Disable the account instead.");
        }
        userRepository.delete(user);
    }

    @Override
    public PagedTripResponse getTrips(int page, int size, String sort, TripStatus status, String destination, Integer userId, java.time.LocalDate startDate, java.time.LocalDate endDate, String search) {
        Page<Trip> trips = tripRepository.findAdminTrips(status, blankToNull(destination), userId, startDate, endDate, blankToNull(search), tripPageable(page, size, sort));
        return new PagedTripResponse(trips.map(this::toTripResponse).getContent(), trips.getNumber(), trips.getSize(), trips.getTotalElements(), trips.getTotalPages(), trips.isFirst(), trips.isLast());
    }

    @Override
    public AdminTripDetailsResponse getTrip(Long id) {
        Trip trip = findTrip(id);
        List<Booking> bookings = bookingRepository.findByTripId(id);
        long flights = bookings.stream().filter(b -> b.getBookingType() == BookingType.FLIGHT || b.getBookingType() == BookingType.FLIGHT_ONLY).count();
        long trains = bookings.stream().filter(b -> b.getBookingType() == BookingType.TRAIN).count();
        long cabs = bookings.stream().filter(b -> b.getBookingType() == BookingType.CAB).count();
        return new AdminTripDetailsResponse(id, trip.getTripName(), trip.getDestinationName(), trip.getDescription(), trip.getCreatedBy().getName(), trip.getCreatedBy().getEmail(), trip.getStatus(), trip.getStartDate(), trip.getEndDate(), trip.getBudget(), trip.getCreatedAt(), expenseRepository.countByTripId(id), budgetRepository.existsByTripId(id), flights, trains, cabs, 0, List.of("Created: " + trip.getCreatedAt(), "Last updated: " + trip.getUpdatedAt(), "Current status: " + trip.getStatus()));
    }

    @Override
    @Transactional
    public AdminTripResponse updateTripStatus(Long id, TripStatus target) {
        Trip trip = findTrip(id);
        if (!canTransition(trip.getStatus(), target)) throw new IllegalArgumentException("Invalid trip status transition from " + trip.getStatus() + " to " + target + ".");
        trip.setStatus(target);
        return toTripResponse(trip);
    }

    @Override
    @Transactional
    public AdminTripResponse duplicateTrip(Long id) {
        Trip original = findTrip(id);
        Trip copy = Trip.builder().tripName(original.getTripName() + " (Copy)").destinationName(original.getDestinationName()).destinationPlaceId(original.getDestinationPlaceId()).destinationImageUrl(original.getDestinationImageUrl()).destinationLatitude(original.getDestinationLatitude()).destinationLongitude(original.getDestinationLongitude()).description(original.getDescription()).selectedHotelName(original.getSelectedHotelName()).hotelAddress(original.getHotelAddress()).transportType(original.getTransportType()).transportOrigin(original.getTransportOrigin()).travelDate(original.getTravelDate()).transportCost(original.getTransportCost()).hotelCost(original.getHotelCost()).travellers(original.getTravellers()).startDate(original.getStartDate()).endDate(original.getEndDate()).budget(original.getBudget()).tripType(original.getTripType()).status(TripStatus.PLANNED).createdBy(original.getCreatedBy()).build();
        return toTripResponse(tripRepository.save(copy));
    }

    @Override
    @Transactional
    public void deleteTrip(Long id) {
        Trip trip = findTrip(id);
        if (!bookingRepository.findByTripId(id).isEmpty()) throw new IllegalStateException("This trip cannot be deleted because it has bookings. Cancel it instead.");
        tripRepository.delete(trip);
    }

    @Override
    public PagedBookingResponse getBookings(int page, int size, String sort, BookingType bookingType, BookingStatus status, Long tripId, Integer userId, java.time.LocalDate dateFrom, java.time.LocalDate dateTo, String search) {
        if (bookingType != null && !supportedBookingTypes().contains(bookingType)) throw new IllegalArgumentException("Only flight, train, bus, and cab bookings are supported.");
        Page<Booking> bookings = bookingRepository.findAdminBookings(supportedBookingTypes(), bookingType, status, tripId, userId, dateFrom, dateTo, blankToNull(search), bookingPageable(page, size, sort));
        return new PagedBookingResponse(bookings.map(this::toBookingResponse).getContent(), bookings.getNumber(), bookings.getSize(), bookings.getTotalElements(), bookings.getTotalPages(), bookings.isFirst(), bookings.isLast());
    }
    @Override
    public AdminBookingDetailsResponse getBooking(Long id) {
        Booking booking = findBooking(id); ensureSupported(booking);
        String vehicle = booking.getBookingType() == BookingType.FLIGHT || booking.getBookingType() == BookingType.FLIGHT_ONLY ? joinDetails(booking.getAirline(), booking.getFlightNumber()) : booking.getProvider();
        return new AdminBookingDetailsResponse(booking.getId(), booking.getBookingType(), booking.getStatus(), booking.getUser().getName(), booking.getUser().getEmail(), booking.getTrip().getTripName(), booking.getOrigin(), booking.getDestination(), booking.getTravelDate(), booking.getProvider(), booking.getProviderBookingId(), vehicle, booking.getAmount(), booking.getCurrency(), booking.getCreatedAt(), booking.getUpdatedAt(), budgetRepository.existsByTripId(booking.getTrip().getId()));
    }
    @Override @Transactional
    public AdminBookingResponse updateBookingStatus(Long id, BookingStatus target) {
        Booking booking = findBooking(id); ensureSupported(booking);
        if (!canBookingTransition(booking.getStatus(), target)) throw new IllegalArgumentException("Invalid booking status transition from " + booking.getStatus() + " to " + target + ".");
        booking.setStatus(target); return toBookingResponse(booking);
    }
    @Override @Transactional
    public void deleteBooking(Long id) { Booking booking = findBooking(id); ensureSupported(booking); if (booking.getStatus() == BookingStatus.CONFIRMED) throw new IllegalStateException("Confirmed bookings cannot be deleted. Cancel the booking instead."); bookingRepository.delete(booking); }

    @Override public ReportOverviewResponse getReportOverview() { return new ReportOverviewResponse(userRepository.count(), userRepository.findAll().stream().filter(this::isEnabled).count(), userRepository.findAll().stream().filter(u -> !isEnabled(u)).count(), tripRepository.count(), tripRepository.countByStatus(TripStatus.PLANNED), tripRepository.countByStatus(TripStatus.CONFIRMED), tripRepository.countByStatus(TripStatus.COMPLETED), tripRepository.countByStatus(TripStatus.CANCELLED), bookingRepository.countByBookingType(BookingType.FLIGHT) + bookingRepository.countByBookingType(BookingType.FLIGHT_ONLY), bookingRepository.countByBookingType(BookingType.TRAIN), bookingRepository.countByBookingType(BookingType.CAB), budgetRepository.count(), expenseRepository.count(), recommendationItemRepository.count()); }
    @Override public List<MonthlyReportResponse> getMonthlyReports() { YearMonth now = YearMonth.now(); List<User> users = userRepository.findAll(); List<Trip> trips = tripRepository.findAll(); List<Booking> bookings = bookingRepository.findAll(); return java.util.stream.IntStream.rangeClosed(0, 11).mapToObj(i -> now.minusMonths(11 - i)).map(month -> new MonthlyReportResponse(month.toString(), users.stream().filter(u -> sameMonth(u.getCreatedAt(), month)).count(), trips.stream().filter(t -> sameMonth(t.getCreatedAt(), month)).count(), bookings.stream().filter(b -> sameMonth(b.getCreatedAt(), month) && supportedBookingTypes().contains(b.getBookingType())).count())).toList(); }
    @Override public List<PopularDestinationResponse> getPopularDestinations() { Map<String, long[]> counts = new HashMap<>(); tripRepository.findAll().forEach(t -> counts.computeIfAbsent(t.getDestinationName(), key -> new long[2])[0]++); bookingRepository.findAll().stream().filter(b -> supportedBookingTypes().contains(b.getBookingType())).forEach(b -> { String destination = b.getDestination() == null || b.getDestination().isBlank() ? b.getTrip().getDestinationName() : b.getDestination(); counts.computeIfAbsent(destination, key -> new long[2])[1]++; }); return counts.entrySet().stream().map(e -> new PopularDestinationResponse(e.getKey(), e.getValue()[0], e.getValue()[1])).sorted(Comparator.comparingLong((PopularDestinationResponse d) -> d.tripCount() + d.bookingCount()).reversed()).limit(10).toList(); }
    @Override public BudgetSummaryResponse getBudgetSummary() { List<com.travelplanner.entity.Budget> budgets = budgetRepository.findAll(); List<com.travelplanner.entity.Expense> expenses = expenseRepository.findAll(); if (budgets.isEmpty()) return new BudgetSummaryResponse(BigDecimal.ZERO, average(expenses.stream().map(com.travelplanner.entity.Expense::getAmount).toList()), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO); List<BigDecimal> amounts = budgets.stream().map(com.travelplanner.entity.Budget::getTotalBudget).toList(); BigDecimal remaining = average(budgets.stream().map(b -> b.getTotalBudget().subtract(expenses.stream().filter(e -> e.getBudget().getId().equals(b.getId())).map(com.travelplanner.entity.Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add))).toList()); return new BudgetSummaryResponse(average(amounts), average(expenses.stream().map(com.travelplanner.entity.Expense::getAmount).toList()), amounts.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO), amounts.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO), remaining); }
    @Override public AdminProfileResponse getAdminProfile(String email) { return toProfile(userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Admin not found."))); }
    @Override @Transactional public AdminProfileResponse updateAdminProfile(String email, AdminProfileUpdateRequest request) { User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Admin not found.")); user.setName(request.fullName()); user.setPhone(request.phone()); user.setDepartment(request.department()); return toProfile(user); }
    @Override @Transactional public void changeAdminPassword(String email, AdminChangePasswordRequest request) { if (!request.newPassword().equals(request.confirmPassword())) throw new IllegalArgumentException("New password and confirmation must match."); User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Admin not found.")); if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) throw new InvalidPasswordException("Current password is incorrect."); user.setPassword(passwordEncoder.encode(request.newPassword())); }
    @Override public SystemSettingsResponse getSystemSettings() { return toSettings(settings()); }
    @Override @Transactional public SystemSettingsResponse updateSystemSettings(SystemSettingsRequest request) { SystemSettings settings = settings(); settings.setApplicationName(request.applicationName()); settings.setSupportEmail(request.supportEmail()); settings.setDefaultCurrency(request.defaultCurrency()); settings.setDefaultTimeZone(request.defaultTimeZone()); settings.setAllowUserRegistration(request.allowUserRegistration()); settings.setMaintenanceMode(request.maintenanceMode()); return toSettings(settings); }

    private Pageable pageable(int page, int size, String sort) {
        String requestedSort = sort == null ? "newest" : sort.toLowerCase();
        Sort order = switch (requestedSort) {
            case "oldest" -> Sort.by("createdAt").ascending();
            case "name" -> Sort.by("name").ascending();
            default -> Sort.by("createdAt").descending();
        };
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), order);
    }

    private Pageable tripPageable(int page, int size, String sort) {
        Sort order = switch (sort == null ? "newest" : sort.toLowerCase()) {
            case "oldest" -> Sort.by("createdAt").ascending();
            case "destination" -> Sort.by("destinationName").ascending();
            default -> Sort.by("createdAt").descending();
        };
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), order);
    }
    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private Trip findTrip(Long id) { return tripRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Trip not found.")); }
    private AdminTripResponse toTripResponse(Trip trip) { return new AdminTripResponse(trip.getId(), trip.getTripName(), trip.getDestinationName(), trip.getCreatedBy().getId(), trip.getCreatedBy().getName(), trip.getStatus(), trip.getStartDate(), trip.getEndDate(), trip.getBudget(), trip.getCreatedAt()); }
    private boolean canTransition(TripStatus current, TripStatus target) { if (current == target) return true; return switch (current) { case PLANNED -> target == TripStatus.CONFIRMED || target == TripStatus.CANCELLED; case CONFIRMED -> target == TripStatus.ONGOING || target == TripStatus.CANCELLED; case ONGOING -> target == TripStatus.COMPLETED || target == TripStatus.CANCELLED; case CANCELLED -> target == TripStatus.PLANNED; case COMPLETED -> false; }; }
    private Pageable bookingPageable(int page, int size, String sort) { Sort order = switch (sort == null ? "newest" : sort.toLowerCase()) { case "oldest" -> Sort.by("createdAt").ascending(); case "traveldate" -> Sort.by("travelDate").ascending(); default -> Sort.by("createdAt").descending(); }; return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), order); }
    private List<BookingType> supportedBookingTypes() { return List.of(BookingType.FLIGHT, BookingType.FLIGHT_ONLY, BookingType.TRAIN, BookingType.BUS, BookingType.CAB); }
    private Booking findBooking(Long id) { return bookingRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found.")); }
    private void ensureSupported(Booking booking) { if (!supportedBookingTypes().contains(booking.getBookingType())) throw new IllegalArgumentException("Only flight, train, bus, and cab bookings are supported."); }
    private AdminBookingResponse toBookingResponse(Booking booking) { return new AdminBookingResponse(booking.getId(), booking.getBookingType(), booking.getUser().getName(), booking.getTrip().getTripName(), booking.getOrigin(), booking.getDestination(), booking.getTravelDate(), booking.getStatus(), booking.getCreatedAt()); }
    private String joinDetails(String first, String second) { return String.join(" ", java.util.stream.Stream.of(first, second).filter(value -> value != null && !value.isBlank()).toList()); }
    private boolean canBookingTransition(BookingStatus current, BookingStatus target) { if (current == target) return true; return switch (current) { case PENDING, PENDING_PAYMENT -> target == BookingStatus.CONFIRMED || target == BookingStatus.CANCELLED; case CONFIRMED -> target == BookingStatus.COMPLETED || target == BookingStatus.CANCELLED; case COMPLETED, CANCELLED, FAILED -> false; }; }
    private boolean sameMonth(LocalDateTime date, YearMonth month) { return date != null && YearMonth.from(date).equals(month); }
    private BigDecimal average(List<BigDecimal> values) { return values.isEmpty() ? BigDecimal.ZERO : values.stream().reduce(BigDecimal.ZERO, BigDecimal::add).divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP); }
    private AdminProfileResponse toProfile(User user) { return new AdminProfileResponse(user.getName(), user.getEmail(), user.getRole(), null, user.getPhone(), user.getDepartment(), user.getCreatedAt(), null); }
    private SystemSettings settings() { return systemSettingsRepository.findById(1L).orElseGet(() -> systemSettingsRepository.save(SystemSettings.builder().id(1L).applicationName("Travel Planner").supportEmail("support@travelplanner.com").defaultCurrency("INR").defaultTimeZone("Asia/Kolkata").allowUserRegistration(true).maintenanceMode(false).build())); }
    private SystemSettingsResponse toSettings(SystemSettings s) { return new SystemSettingsResponse(s.getApplicationName(), s.getSupportEmail(), s.getDefaultCurrency(), s.getDefaultTimeZone(), s.getAllowUserRegistration(), s.getMaintenanceMode()); }

    private PagedUserResponse toPagedResponse(Page<User> users) {
        return new PagedUserResponse(users.map(this::toUserResponse).getContent(), users.getNumber(), users.getSize(),
                users.getTotalElements(), users.getTotalPages(), users.isFirst(), users.isLast());
    }

    private AdminUserResponse toUserResponse(User user) {
        return new AdminUserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), isEnabled(user),
                user.getCreatedAt(), tripRepository.countByCreatedById(user.getId()), bookingRepository.countByUserId(user.getId()));
    }

    private User findUser(Integer id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private boolean isEnabled(User user) { return user.getEnabled() == null || user.getEnabled(); }

    private RecentActivityResponse tripActivity(Trip trip) {
        return new RecentActivityResponse("Trip", trip.getTripName(), trip.getCreatedBy().getName(),
                trip.getCreatedAt(), trip.getStatus().name());
    }

    private RecentActivityResponse bookingActivity(Booking booking) {
        return new RecentActivityResponse("Booking", booking.getBookingType().name() + " booking",
                booking.getUser().getName(), booking.getCreatedAt(), booking.getStatus().name());
    }

    private RecentActivityResponse userActivity(User user) {
        return new RecentActivityResponse("User", user.getName(), user.getName(), user.getCreatedAt(), "REGISTERED");
    }
}
