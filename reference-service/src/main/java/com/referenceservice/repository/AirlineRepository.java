package com.referenceservice.repository;

import com.referenceservice.entity.Airline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Airline entity providing data access operations.
 * Extends JpaRepository to provide standard CRUD operations with additional
 * custom query methods for business-specific requirements.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Repository
public interface AirlineRepository extends JpaRepository<Airline, Long> {

    /**
     * Finds an airline by its IATA code (case-insensitive)
     *
     * @param iata the IATA code to search for
     * @return Optional containing the airline if found
     */
    @Query("SELECT a FROM Airline a WHERE UPPER(a.iata) = UPPER(:iata)")
    Optional<Airline> findByIataIgnoreCase(@Param("iata") String iata);

    /**
     * Finds an airline by its ICAO code (case-insensitive)
     *
     * @param icao the ICAO code to search for
     * @return Optional containing the airline if found
     */
    @Query("SELECT a FROM Airline a WHERE UPPER(a.icao) = UPPER(:icao)")
    Optional<Airline> findByIcaoIgnoreCase(@Param("icao") String icao);

    /**
     * Finds all active airlines
     *
     * @return List of active airlines
     */
    List<Airline> findByActiveTrue();

    /**
     * Finds all active airlines with pagination
     *
     * @param pageable pagination information
     * @return Page of active airlines
     */
    Page<Airline> findByActiveTrue(Pageable pageable);

    /**
     * Finds airlines by country (case-insensitive) and active status
     *
     * @param country the country to search for
     * @param active the active status to filter by
     * @return List of airlines in the specified country
     */
    @Query("SELECT a FROM Airline a WHERE UPPER(a.country) = UPPER(:country) AND a.active = :active")
    List<Airline> findByCountryIgnoreCaseAndActive(@Param("country") String country, @Param("active") Boolean active);

    /**
     * Searches airlines by name containing the search term (case-insensitive)
     * Only returns active airlines
     *
     * @param searchTerm the term to search for in airline name
     * @return List of airlines matching the search criteria
     */
    @Query("SELECT a FROM Airline a WHERE a.active = true AND " +
            "UPPER(a.name) LIKE UPPER(CONCAT('%', :searchTerm, '%'))")
    List<Airline> searchByName(@Param("searchTerm") String searchTerm);

    /**
     * Checks if an airline with the given IATA code exists (excluding the specified ID)
     * Used for uniqueness validation during updates
     *
     * @param iata the IATA code to check
     * @param id the ID to exclude from the check
     * @return true if another airline with the same IATA code exists
     */
    @Query("SELECT COUNT(a) > 0 FROM Airline a WHERE UPPER(a.iata) = UPPER(:iata) AND a.id != :id")
    boolean existsByIataIgnoreCaseAndIdNot(@Param("iata") String iata, @Param("id") Long id);

    /**
     * Checks if an airline with the given ICAO code exists (excluding the specified ID)
     * Used for uniqueness validation during updates
     *
     * @param icao the ICAO code to check
     * @param id the ID to exclude from the check
     * @return true if another airline with the same ICAO code exists
     */
    @Query("SELECT COUNT(a) > 0 FROM Airline a WHERE UPPER(a.icao) = UPPER(:icao) AND a.id != :id")
    boolean existsByIcaoIgnoreCaseAndIdNot(@Param("icao") String icao, @Param("id") Long id);

    /**
     * Finds all airlines ordered by name for dropdown/selection purposes
     *
     * @param active the active status to filter by
     * @return List of airlines ordered by name
     */
    @Query("SELECT a FROM Airline a WHERE a.active = :active ORDER BY a.name ASC")
    List<Airline> findByActiveOrderByName(@Param("active") Boolean active);
}