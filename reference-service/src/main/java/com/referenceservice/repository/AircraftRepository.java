package com.referenceservice.repository;

import com.referenceservice.entity.Aircraft;
import com.referenceservice.entity.enums.AircraftModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Aircraft entity providing data access operations.
 * Extends JpaRepository to provide standard CRUD operations with additional
 * custom query methods for business-specific requirements.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Repository
public interface AircraftRepository extends JpaRepository<Aircraft, Long> {

    /**
     * Finds an aircraft by its registration number (case-insensitive)
     *
     * @param registrationNumber the registration number to search for
     * @return Optional containing the aircraft if found
     */
    @Query("SELECT a FROM Aircraft a WHERE UPPER(a.registrationNumber) = UPPER(:registrationNumber)")
    Optional<Aircraft> findByRegistrationNumberIgnoreCase(@Param("registrationNumber") String registrationNumber);

    /**
     * Finds all active aircraft
     *
     * @return List of active aircraft
     */
    List<Aircraft> findByActiveTrue();

    /**
     * Finds all active aircraft with pagination
     *
     * @param pageable pagination information
     * @return Page of active aircraft
     */
    Page<Aircraft> findByActiveTrue(Pageable pageable);

    /**
     * Finds aircraft by airline ID and active status
     *
     * @param airlineId the airline ID to filter by
     * @param active the active status to filter by
     * @return List of aircraft belonging to the specified airline
     */
    List<Aircraft> findByAirlineIdAndActive(Long airlineId, Boolean active);

    /**
     * Finds aircraft by airline ID with pagination
     *
     * @param airlineId the airline ID to filter by
     * @param pageable pagination information
     * @return Page of aircraft belonging to the specified airline
     */
    Page<Aircraft> findByAirlineId(Long airlineId, Pageable pageable);

    /**
     * Finds aircraft by model and active status
     *
     * @param model the aircraft model to filter by
     * @param active the active status to filter by
     * @return List of aircraft with the specified model
     */
    List<Aircraft> findByModelAndActive(AircraftModel model, Boolean active);

    /**
     * Finds aircraft with capacity within a range
     *
     * @param minCapacity minimum capacity (inclusive)
     * @param maxCapacity maximum capacity (inclusive)
     * @param active the active status to filter by
     * @return List of aircraft with capacity in the specified range
     */
    @Query("SELECT a FROM Aircraft a WHERE a.capacity BETWEEN :minCapacity AND :maxCapacity AND a.active = :active")
    List<Aircraft> findByCapacityRangeAndActive(
            @Param("minCapacity") Integer minCapacity,
            @Param("maxCapacity") Integer maxCapacity,
            @Param("active") Boolean active);

    /**
     * Checks if an aircraft with the given registration number exists (excluding the specified ID)
     * Used for uniqueness validation during updates
     *
     * @param registrationNumber the registration number to check
     * @param id the ID to exclude from the check
     * @return true if another aircraft with the same registration number exists
     */
    @Query("SELECT COUNT(a) > 0 FROM Aircraft a WHERE UPPER(a.registrationNumber) = UPPER(:registrationNumber) AND a.id != :id")
    boolean existsByRegistrationNumberIgnoreCaseAndIdNot(@Param("registrationNumber") String registrationNumber, @Param("id") Long id);

    /**
     * Counts aircraft by airline ID and active status
     *
     * @param airlineId the airline ID to count for
     * @param active the active status to filter by
     * @return count of aircraft for the specified airline
     */
    long countByAirlineIdAndActive(Long airlineId, Boolean active);

    /**
     * Finds aircraft ordered by registration number for dropdown purposes
     *
     * @param active the active status to filter by
     * @return List of aircraft ordered by registration number
     */
    @Query("SELECT a FROM Aircraft a WHERE a.active = :active ORDER BY a.registrationNumber ASC")
    List<Aircraft> findByActiveOrderByRegistrationNumber(@Param("active") Boolean active);
}