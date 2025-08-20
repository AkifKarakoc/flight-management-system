package com.referenceservice.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Service class for JWT token operations including generation, validation, and parsing.
 * Handles all JWT-related functionality for the authentication system.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Service
@Slf4j
public class JwtService {

    @Value("${security.jwt.secret}")
    private String secretKey;

    @Value("${security.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Extracts username from JWT token
     *
     * @param token the JWT token
     * @return username from token claims
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts expiration date from JWT token
     *
     * @param token the JWT token
     * @return expiration date from token claims
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extracts a specific claim from JWT token
     *
     * @param token the JWT token
     * @param claimsResolver function to resolve the claim
     * @param <T> type of the claim
     * @return the extracted claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Generates JWT token for user without extra claims
     *
     * @param userDetails the user details
     * @return generated JWT token
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates JWT token for user with extra claims
     *
     * @param extraClaims additional claims to include in token
     * @param userDetails the user details
     * @return generated JWT token
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        log.debug("Generating JWT token for user: {}", userDetails.getUsername());

        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    /**
     * Builds JWT token with specified parameters
     *
     * @param extraClaims additional claims to include
     * @param userDetails the user details
     * @param expiration token expiration time in milliseconds
     * @return built JWT token
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration) {

        // Add user role to claims
        extraClaims.put("role", userDetails.getAuthorities().iterator().next().getAuthority());

        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Validates JWT token against user details
     *
     * @param token the JWT token to validate
     * @param userDetails the user details to validate against
     * @return true if token is valid
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        boolean isValid = (username.equals(userDetails.getUsername())) && !isTokenExpired(token);

        log.debug("Token validation for user {}: {}", username, isValid);
        return isValid;
    }

    /**
     * Checks if JWT token is expired
     *
     * @param token the JWT token to check
     * @return true if token is expired
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extracts all claims from JWT token
     *
     * @param token the JWT token
     * @return all claims from the token
     */
    private Claims extractAllClaims(String token) {
        try {
            return Jwts
                    .parserBuilder()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("Error extracting claims from token: {}", e.getMessage());
            throw new RuntimeException("Invalid JWT token");
        }
    }

    /**
     * Gets the signing key for JWT operations
     *
     * @return the signing key
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Extracts role from JWT token
     *
     * @param token the JWT token
     * @return role from token claims
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * Refreshes JWT token if it's still valid and not expired
     * Following reference-service pattern for token operations
     *
     * @param token the current JWT token
     * @return new JWT token with fresh expiration
     * @throws RuntimeException if token is invalid or expired
     */
    public String refreshToken(String token) {
        log.debug("Refreshing JWT token");

        try {
            // Validate token is not expired
            if (isTokenExpired(token)) {
                log.warn("Cannot refresh expired token");
                throw new RuntimeException("Token has expired and cannot be refreshed");
            }

            // Extract username and role from current token
            String username = extractUsername(token);
            String role = extractRole(token);

            // Create new token with same claims but fresh expiration
            Map<String, Object> claims = new HashMap<>();
            claims.put("role", role);

            String newToken = Jwts
                    .builder()
                    .setClaims(claims)
                    .setSubject(username)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                    .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                    .compact();

            log.debug("Successfully refreshed token for user: {}", username);
            return newToken;

        } catch (Exception e) {
            log.error("Failed to refresh token: {}", e.getMessage());
            throw new RuntimeException("Invalid token for refresh: " + e.getMessage());
        }
    }
}