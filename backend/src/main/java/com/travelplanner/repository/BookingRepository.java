package com.travelplanner.repository;

import com.travelplanner.constants.BookingStatus;
import com.travelplanner.constants.BookingType;
import com.travelplanner.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByTripId(Long tripId);
    List<Booking> findByStatus(BookingStatus status);
    List<Booking> findByBookingType(BookingType bookingType);
    boolean existsByTripIdAndBookingType(Long tripId, BookingType bookingType);
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByBookingType(BookingType bookingType);
    List<Booking> findTop10ByOrderByCreatedAtDesc();
    long countByUserId(Integer userId);
    @Query("select b from Booking b where b.bookingType in :supportedTypes and (:bookingType is null or b.bookingType = :bookingType) and (:status is null or b.status = :status) and (:tripId is null or b.trip.id = :tripId) and (:userId is null or b.user.id = :userId) and (:dateFrom is null or b.travelDate >= :dateFrom) and (:dateTo is null or b.travelDate <= :dateTo) and (:search is null or str(b.id) like concat('%', :search, '%') or lower(b.user.name) like lower(concat('%', :search, '%')) or lower(b.trip.tripName) like lower(concat('%', :search, '%')) or lower(b.destination) like lower(concat('%', :search, '%')))")
    Page<Booking> findAdminBookings(@Param("supportedTypes") List<BookingType> supportedTypes, @Param("bookingType") BookingType bookingType, @Param("status") BookingStatus status, @Param("tripId") Long tripId, @Param("userId") Integer userId, @Param("dateFrom") LocalDate dateFrom, @Param("dateTo") LocalDate dateTo, @Param("search") String search, Pageable pageable);
}
