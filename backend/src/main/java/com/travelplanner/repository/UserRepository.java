package com.travelplanner.repository;

import java.util.Optional;
import java.util.List;

import com.travelplanner.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;

import com.travelplanner.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);
    List<User> findTop10ByOrderByCreatedAtDesc();

    @Query("select u from User u where lower(u.name) like lower(concat('%', :term, '%')) or lower(u.email) like lower(concat('%', :term, '%'))")
    Page<User> search(@Param("term") String term, Pageable pageable);

    @Query("select u from User u where (:role is null or u.role = :role) and (:enabled is null or u.enabled = :enabled or (:enabled = true and u.enabled is null))")
    Page<User> filter(@Param("role") Role role, @Param("enabled") Boolean enabled, Pageable pageable);

}
