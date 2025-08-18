package com.flightservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * JWT Authentication Filter
 *
 * Validates JWT tokens and sets authentication context.
 * Implements Zero-Trust principle by validating every request.
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    @Value("${security.jwt.header:Authorization}")
    private String jwtHeader;

    @Value("${security.jwt.prefix:Bearer }")
    private String jwtPrefix;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        logger.debug("JWT Filter processing request: {}", request.getRequestURI());

        String token = extractTokenFromRequest(request);
        logger.debug("Extracted token: {}", token != null ? "Present" : "Not found");

        if (token != null && validateToken(token)) {
            try {
                // Parse claims from token
                Claims claims = parseToken(token);
                String username = claims.getSubject();
                String role = claims.get("role", String.class);

                logger.debug("Token parsed successfully - username: {}, role: {}", username, role);

                // Create authentication object
                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role));
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);

                // Set authentication in security context
                SecurityContextHolder.getContext().setAuthentication(authentication);

                logger.debug("Successfully authenticated user: {} with role: {}", username, role);

            } catch (Exception e) {
                logger.warn("Invalid JWT token: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        } else {
            logger.debug("Token validation failed or token not present");
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts JWT token from request header
     *
     * @param request HTTP request
     * @return JWT token or null if not found
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(jwtHeader);

        if (bearerToken != null && bearerToken.startsWith(jwtPrefix)) {
            return bearerToken.substring(jwtPrefix.length());
        }

        return null;
    }

    /**
     * Validates JWT token format and signature
     *
     * @param token JWT token
     * @return true if token is valid
     */
    private boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            logger.debug("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Parses JWT token and extracts claims
     *
     * @param token JWT token
     * @return Claims object
     */
    private Claims parseToken(String token) {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);  // ← BASE64 decode ekle
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);

        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Skip filter for public endpoints
     *
     * @param request HTTP request
     * @return true if filter should be skipped
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        // Skip filter for health check and documentation endpoints
        return path.startsWith("/actuator/") ||
                path.startsWith("/swagger-ui/") ||
                path.startsWith("/api-docs/") ||
                path.equals("/swagger-ui.html");
    }
}