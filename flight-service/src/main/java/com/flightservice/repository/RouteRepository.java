package com.flightservice.repository;

import com.flightservice.entity.Route;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Route Repository - Essential route data access operations
 */
@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    // ===================== BASIC CRUD & FILTERS =====================

    Page<Route> findByActiveTrue(Pageable pageable);

    List<Route> findByActiveTrue();

    Optional<Route> findByNameIgnoreCaseAndActiveTrue(String name);
    
    /**
     * Finds routes by name (case-insensitive) - Spring Data JPA handles this automatically
     */
    Optional<Route> findByNameIgnoreCase(String name);
    
    /**
     * Finds all active routes ordered by name for dropdown purposes
     */
    @Query("SELECT r FROM Route r WHERE r.active = :active ORDER BY r.name ASC")
    List<Route> findByActiveOrderByNameAsc(@Param("active") Boolean active);

    // ===================== SEARCH OPERATIONS =====================

    @Query("SELECT r FROM Route r WHERE r.active = true AND " +
            "LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Route> findByActiveAndNameContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);

    // ===================== ROUTE QUERIES =====================

    List<Route> findByOriginAirportIdAndDestinationAirportIdAndActiveTrue(
            Long originAirportId, Long destinationAirportId);

    boolean existsByOriginAirportIdAndDestinationAirportIdAndActiveTrue(
            Long originAirportId, Long destinationAirportId);

    // ===================== BUSINESS OPERATIONS =====================

    @Modifying
    @Query("UPDATE Route r SET r.active = false WHERE r.id = :id")
    int softDeleteById(@Param("id") Long id);
}