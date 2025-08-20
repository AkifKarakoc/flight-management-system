package com.flightservice.repository;

import com.flightservice.entity.Flight;
import com.flightservice.enums.FlightStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Flight Repository - Essential flight data access operations
 */
@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    // ===================== BASIC CRUD & FILTERS =====================

    Page<Flight> findByActiveTrue(Pageable pageable);
    
    List<Flight> findByActiveTrue();

    @Query("SELECT f FROM Flight f WHERE f.flightNumber = :flightNumber " +
            "AND DATE(f.scheduledDeparture) = :date AND f.active = true")
    Optional<Flight> findByFlightNumberAndDate(@Param("flightNumber") String flightNumber,
                                               @Param("date") LocalDate date);

    Page<Flight> findByStatusAndActiveTrue(FlightStatus status, Pageable pageable);
    
    /**
     * Finds flights by flight number (case-insensitive)
     */
    Optional<Flight> findByFlightNumberIgnoreCase(String flightNumber);
    
    /**
     * Finds all active flights ordered by flight number for dropdown purposes
     */
    @Query("SELECT f FROM Flight f WHERE f.active = :active ORDER BY f.flightNumber ASC")
    List<Flight> findByActiveOrderByFlightNumberAsc(@Param("active") Boolean active);

    // ===================== DATE QUERIES =====================

    @Query("SELECT f FROM Flight f WHERE DATE(f.scheduledDeparture) = :date " +
            "AND f.active = true ORDER BY f.scheduledDeparture")
    Page<Flight> findFlightsByDate(@Param("date") LocalDate date, Pageable pageable);

    @Query("SELECT f FROM Flight f WHERE DATE(f.scheduledDeparture) BETWEEN :startDate AND :endDate " +
            "AND f.active = true ORDER BY f.scheduledDeparture")
    Page<Flight> findFlightsByDateRange(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate,
                                        Pageable pageable);

    @Query("SELECT f FROM Flight f WHERE f.airlineId = :airlineId " +
            "AND DATE(f.scheduledDeparture) BETWEEN :startDate AND :endDate " +
            "AND f.active = true ORDER BY f.scheduledDeparture")
    Page<Flight> findFlightsByAirlineAndDateRange(@Param("airlineId") Long airlineId,
                                                  @Param("startDate") LocalDate startDate,
                                                  @Param("endDate") LocalDate endDate,
                                                  Pageable pageable);

    // ===================== BUSINESS OPERATIONS =====================

    @Query("SELECT COUNT(f) > 0 FROM Flight f WHERE f.flightNumber = :flightNumber " +
            "AND DATE(f.scheduledDeparture) = :date AND f.active = true")
    boolean existsByFlightNumberAndDate(@Param("flightNumber") String flightNumber,
                                        @Param("date") LocalDate date);

    @Modifying
    @Query("UPDATE Flight f SET f.active = false WHERE f.id = :id")
    int softDeleteById(@Param("id") Long id);
}