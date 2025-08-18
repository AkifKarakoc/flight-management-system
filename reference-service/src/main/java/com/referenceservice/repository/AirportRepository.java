package com.referenceservice.repository;

import com.referenceservice.entity.Airport;
import com.referenceservice.entity.enums.AirportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Airport entity providing data access operations.
 * Extends JpaRepository to provide standard CRUD operations with additional
 * custom query methods for business-specific requirements.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {

    /**
     * Finds an airport by its IATA code (case-insensitive)
     *
     * @param iata the IATA code to search for
     * @return Optional containing the airport if found
     */
    @Query("SELECT a FROM Airport a WHERE UPPER(a.iata) = UPPER(:iata)")
    Optional<Airport> findByIataIgnoreCase(@Param("iata") String iata);

    /**
     * Finds an airport by its ICAO code (case-insensitive)
     *
     * @param icao the ICAO code to search for
     * @return Optional containing the airport if found
     */
    @Query("SELECT a FROM Airport a WHERE UPPER(a.icao) = UPPER(:icao)")
    Optional<Airport> findByIcaoIgnoreCase(@Param("icao") String icao);

    /**
     * Finds all active airports
     *
     * @return List of active airports
     */
    List<Airport> findByActiveTrue();

    /**
     * Finds all active airports with pagination
     *
     * @param pageable pagination information
     * @return Page of active airports
     */
    Page<Airport> findByActiveTrue(Pageable pageable);

    /**
     * Finds airports by type and active status
     *
     * @param type the airport type to filter by
     * @param active the active status to filter by
     * @return List of airports matching the criteria
     */
    List<Airport> findByTypeAndActive(AirportType type, Boolean active);

    /**
     * Finds airports by country (case-insensitive) and active status
     *
     * @param country the country to search for
     * @param active the active status to filter by
     * @return List of airports in the specified country
     */
    @Query("SELECT a FROM Airport a WHERE UPPER(a.country) = UPPER(:country) AND a.active = :active")
    List<Airport> findByCountryIgnoreCaseAndActive(@Param("country") String country, @Param("active") Boolean active);

    /**
     * Searches airports by name or city containing the search term (case-insensitive)
     * Only returns active airports
     *
     * @param searchTerm the term to search for in name or city
     * @return List of airports matching the search criteria
     */
    @Query("SELECT a FROM Airport a WHERE a.active = true AND " +
            "(UPPER(a.name) LIKE UPPER(CONCAT('%', :searchTerm, '%')) OR " +
            "UPPER(a.city) LIKE UPPER(CONCAT('%', :searchTerm, '%')))")
    List<Airport> searchByNameOrCity(@Param("searchTerm") String searchTerm);

    /**
     * Checks if an airport with the given IATA code exists (excluding the specified ID)
     * Used for uniqueness validation during updates
     *
     * @param iata the IATA code to check
     * @param id the ID to exclude from the check
     * @return true if another airport with the same IATA code exists
     */
    @Query("SELECT COUNT(a) > 0 FROM Airport a WHERE UPPER(a.iata) = UPPER(:iata) AND a.id != :id")
    boolean existsByIataIgnoreCaseAndIdNot(@Param("iata") String iata, @Param("id") Long id);

    /**
     * Checks if an airport with the given ICAO code exists (excluding the specified ID)
     * Used for uniqueness validation during updates
     *
     * @param icao the ICAO code to check
     * @param id the ID to exclude from the check
     * @return true if another airport with the same ICAO code exists
     */
    @Query("SELECT COUNT(a) > 0 FROM Airport a WHERE UPPER(a.icao) = UPPER(:icao) AND a.id != :id")
    boolean existsByIcaoIgnoreCaseAndIdNot(@Param("icao") String icao, @Param("id") Long id);
}