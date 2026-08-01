package com.travelplanner.repository;

import com.travelplanner.entity.Trip;
import com.travelplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalDate;

import com.travelplanner.entity.TripStatus;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByCreatedByOrderByStartDateAsc(User createdBy);
    long countByStatus(TripStatus status);
    List<Trip> findTop10ByOrderByCreatedAtDesc();
    long countByCreatedById(Integer userId);
    @Query("select t from Trip t where (:status is null or t.status = :status) and (:destination is null or lower(t.destinationName) like lower(concat('%', :destination, '%'))) and (:userId is null or t.createdBy.id = :userId) and (:startDate is null or t.startDate >= :startDate) and (:endDate is null or t.endDate <= :endDate) and (:search is null or lower(t.tripName) like lower(concat('%', :search, '%')) or lower(t.destinationName) like lower(concat('%', :search, '%')) or lower(t.createdBy.name) like lower(concat('%', :search, '%')))")
    Page<Trip> findAdminTrips(@Param("status") TripStatus status, @Param("destination") String destination, @Param("userId") Integer userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("search") String search, Pageable pageable);
}
