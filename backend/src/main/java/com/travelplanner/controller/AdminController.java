package com.travelplanner.controller;

import com.travelplanner.dto.admin.AdminDashboardResponse;
import com.travelplanner.dto.admin.RecentActivityResponse;
import com.travelplanner.service.interfaces.AdminService;
import com.travelplanner.dto.admin.AdminUserDetailsResponse;
import com.travelplanner.dto.admin.AdminUserResponse;
import com.travelplanner.dto.admin.AdminUserStatusRequest;
import com.travelplanner.dto.admin.PagedUserResponse;
import com.travelplanner.dto.admin.AdminTripResponse;
import com.travelplanner.dto.admin.AdminTripDetailsResponse;
import com.travelplanner.dto.admin.AdminTripStatusRequest;
import com.travelplanner.dto.admin.PagedTripResponse;
import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.entity.Role;
import com.travelplanner.entity.TripStatus;
import com.travelplanner.constants.BookingType;
import com.travelplanner.constants.BookingStatus;
import com.travelplanner.dto.admin.AdminBookingResponse;
import com.travelplanner.dto.admin.AdminBookingDetailsResponse;
import com.travelplanner.dto.admin.AdminBookingStatusRequest;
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
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() {
        return adminService.getDashboardSummary();
    }

    @GetMapping("/recent-activity")
    public List<RecentActivityResponse> recentActivity() {
        return adminService.getRecentActivity();
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PagedUserResponse>> users(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "newest") String sort) {
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully.", adminService.getUsers(page, size, sort)));
    }

    @GetMapping("/users/search")
    public ResponseEntity<ApiResponse<PagedUserResponse>> searchUsers(@RequestParam(required = false) String q,
            @RequestParam(required = false) String name, @RequestParam(required = false) String email,
            @RequestParam(required = false) String employeeId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sort) {
        // employeeId is accepted for forward compatibility; the current User entity has no employee-id field.
        String term = q != null ? q : (name != null ? name : (email != null ? email : ""));
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully.", adminService.searchUsers(term, page, size, sort)));
    }

    @GetMapping("/users/filter")
    public ResponseEntity<ApiResponse<PagedUserResponse>> filterUsers(@RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean enabled, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "newest") String sort) {
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully.", adminService.filterUsers(role, enabled, page, size, sort)));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<AdminUserDetailsResponse>> user(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully.", adminService.getUser(id)));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<AdminUserResponse>> updateStatus(@PathVariable Integer id,
            @Valid @RequestBody AdminUserStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("User status updated successfully.", adminService.updateUserStatus(id, request.enabled())));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Integer id, Authentication authentication) {
        adminService.deleteUser(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully.", null));
    }

    @GetMapping("/trips")
    public ResponseEntity<ApiResponse<PagedTripResponse>> trips(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "newest") String sort, @RequestParam(required = false) TripStatus status, @RequestParam(required = false) String destination, @RequestParam(required = false) Integer userId, @RequestParam(required = false) LocalDate startDate, @RequestParam(required = false) LocalDate endDate, @RequestParam(required = false) String search) { return ResponseEntity.ok(ApiResponse.success("Trips retrieved successfully.", adminService.getTrips(page, size, sort, status, destination, userId, startDate, endDate, search))); }
    @GetMapping("/trips/{id}")
    public ResponseEntity<ApiResponse<AdminTripDetailsResponse>> trip(@PathVariable Long id) { return ResponseEntity.ok(ApiResponse.success("Trip retrieved successfully.", adminService.getTrip(id))); }
    @PatchMapping("/trips/{id}/status")
    public ResponseEntity<ApiResponse<AdminTripResponse>> tripStatus(@PathVariable Long id, @Valid @RequestBody AdminTripStatusRequest request) { return ResponseEntity.ok(ApiResponse.success("Trip status updated successfully.", adminService.updateTripStatus(id, request.status()))); }
    @PostMapping("/trips/{id}/duplicate")
    public ResponseEntity<ApiResponse<AdminTripResponse>> duplicateTrip(@PathVariable Long id) { return ResponseEntity.ok(ApiResponse.success("Trip duplicated successfully.", adminService.duplicateTrip(id))); }
    @DeleteMapping("/trips/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTrip(@PathVariable Long id) { adminService.deleteTrip(id); return ResponseEntity.ok(ApiResponse.success("Trip deleted successfully.", null)); }
    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<PagedBookingResponse>> bookings(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "newest") String sort, @RequestParam(required = false) BookingType bookingType, @RequestParam(required = false) BookingStatus status, @RequestParam(required = false) Long tripId, @RequestParam(required = false) Integer userId, @RequestParam(required = false) LocalDate dateFrom, @RequestParam(required = false) LocalDate dateTo, @RequestParam(required = false) String search) { return ResponseEntity.ok(ApiResponse.success("Bookings retrieved successfully.", adminService.getBookings(page, size, sort, bookingType, status, tripId, userId, dateFrom, dateTo, search))); }
    @GetMapping("/bookings/{id}") public ResponseEntity<ApiResponse<AdminBookingDetailsResponse>> booking(@PathVariable Long id) { return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully.", adminService.getBooking(id))); }
    @PatchMapping("/bookings/{id}/status") public ResponseEntity<ApiResponse<AdminBookingResponse>> bookingStatus(@PathVariable Long id, @Valid @RequestBody AdminBookingStatusRequest request) { return ResponseEntity.ok(ApiResponse.success("Booking status updated successfully.", adminService.updateBookingStatus(id, request.status()))); }
    @DeleteMapping("/bookings/{id}") public ResponseEntity<ApiResponse<Void>> deleteBooking(@PathVariable Long id) { adminService.deleteBooking(id); return ResponseEntity.ok(ApiResponse.success("Booking deleted successfully.", null)); }
    @GetMapping("/reports/overview") public ResponseEntity<ApiResponse<ReportOverviewResponse>> reportOverview() { return ResponseEntity.ok(ApiResponse.success("Report overview retrieved successfully.", adminService.getReportOverview())); }
    @GetMapping("/reports/monthly") public ResponseEntity<ApiResponse<List<MonthlyReportResponse>>> monthlyReports() { return ResponseEntity.ok(ApiResponse.success("Monthly reports retrieved successfully.", adminService.getMonthlyReports())); }
    @GetMapping("/reports/popular-destinations") public ResponseEntity<ApiResponse<List<PopularDestinationResponse>>> popularDestinations() { return ResponseEntity.ok(ApiResponse.success("Popular destinations retrieved successfully.", adminService.getPopularDestinations())); }
    @GetMapping("/reports/budget-summary") public ResponseEntity<ApiResponse<BudgetSummaryResponse>> budgetSummary() { return ResponseEntity.ok(ApiResponse.success("Budget summary retrieved successfully.", adminService.getBudgetSummary())); }
    @GetMapping("/profile") public ResponseEntity<ApiResponse<AdminProfileResponse>> profile(Authentication authentication) { return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully.", adminService.getAdminProfile(authentication.getName()))); }
    @PutMapping("/profile") public ResponseEntity<ApiResponse<AdminProfileResponse>> updateProfile(Authentication authentication, @Valid @RequestBody AdminProfileUpdateRequest request) { return ResponseEntity.ok(ApiResponse.success("Profile updated successfully.", adminService.updateAdminProfile(authentication.getName(), request))); }
    @PutMapping("/change-password") public ResponseEntity<ApiResponse<Void>> changePassword(Authentication authentication, @Valid @RequestBody AdminChangePasswordRequest request) { adminService.changeAdminPassword(authentication.getName(), request); return ResponseEntity.ok(ApiResponse.success("Password changed successfully.", null)); }
    @GetMapping("/settings") public ResponseEntity<ApiResponse<SystemSettingsResponse>> settings() { return ResponseEntity.ok(ApiResponse.success("Settings retrieved successfully.", adminService.getSystemSettings())); }
    @PutMapping("/settings") public ResponseEntity<ApiResponse<SystemSettingsResponse>> updateSettings(@Valid @RequestBody SystemSettingsRequest request) { return ResponseEntity.ok(ApiResponse.success("Settings updated successfully.", adminService.updateSystemSettings(request))); }
}
