package com.travelplanner.service.interfaces;

import com.travelplanner.dto.admin.AdminDashboardResponse;
import com.travelplanner.dto.admin.RecentActivityResponse;

import java.util.List;
import com.travelplanner.dto.admin.AdminUserDetailsResponse;
import com.travelplanner.dto.admin.AdminUserResponse;
import com.travelplanner.dto.admin.PagedUserResponse;
import com.travelplanner.entity.Role;
import com.travelplanner.entity.TripStatus;
import com.travelplanner.dto.admin.AdminTripResponse;
import com.travelplanner.dto.admin.AdminTripDetailsResponse;
import com.travelplanner.dto.admin.PagedTripResponse;
import java.time.LocalDate;
import com.travelplanner.constants.BookingType;
import com.travelplanner.constants.BookingStatus;
import com.travelplanner.dto.admin.AdminBookingResponse;
import com.travelplanner.dto.admin.AdminBookingDetailsResponse;
import com.travelplanner.dto.admin.PagedBookingResponse;
import com.travelplanner.dto.admin.ReportOverviewResponse;
import com.travelplanner.dto.admin.MonthlyReportResponse;
import com.travelplanner.dto.admin.PopularDestinationResponse;
import com.travelplanner.dto.admin.BudgetSummaryResponse;
import com.travelplanner.dto.admin.AdminProfileResponse;
import com.travelplanner.dto.admin.AdminProfileUpdateRequest;
import com.travelplanner.dto.admin.AdminChangePasswordRequest;
import com.travelplanner.dto.admin.SystemSettingsResponse;
import com.travelplanner.dto.admin.SystemSettingsRequest;

public interface AdminService {
    AdminDashboardResponse getDashboardSummary();
    List<RecentActivityResponse> getRecentActivity();
    PagedUserResponse getUsers(int page, int size, String sort);
    PagedUserResponse searchUsers(String term, int page, int size, String sort);
    PagedUserResponse filterUsers(Role role, Boolean enabled, int page, int size, String sort);
    AdminUserDetailsResponse getUser(Integer id);
    AdminUserResponse updateUserStatus(Integer id, boolean enabled);
    void deleteUser(Integer id, String currentAdminEmail);
    PagedTripResponse getTrips(int page, int size, String sort, TripStatus status, String destination, Integer userId, LocalDate startDate, LocalDate endDate, String search);
    AdminTripDetailsResponse getTrip(Long id);
    AdminTripResponse updateTripStatus(Long id, TripStatus status);
    AdminTripResponse duplicateTrip(Long id);
    void deleteTrip(Long id);
    PagedBookingResponse getBookings(int page, int size, String sort, BookingType bookingType, BookingStatus status, Long tripId, Integer userId, LocalDate dateFrom, LocalDate dateTo, String search);
    AdminBookingDetailsResponse getBooking(Long id);
    AdminBookingResponse updateBookingStatus(Long id, BookingStatus status);
    void deleteBooking(Long id);
    ReportOverviewResponse getReportOverview();
    List<MonthlyReportResponse> getMonthlyReports();
    List<PopularDestinationResponse> getPopularDestinations();
    BudgetSummaryResponse getBudgetSummary();
    AdminProfileResponse getAdminProfile(String email);
    AdminProfileResponse updateAdminProfile(String email, AdminProfileUpdateRequest request);
    void changeAdminPassword(String email, AdminChangePasswordRequest request);
    SystemSettingsResponse getSystemSettings();
    SystemSettingsResponse updateSystemSettings(SystemSettingsRequest request);
}
