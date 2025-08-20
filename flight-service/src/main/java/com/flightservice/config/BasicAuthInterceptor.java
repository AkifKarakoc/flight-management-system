package com.flightservice.config;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Basic Authentication Interceptor for service-to-service communication
 * Adds HTTP Basic Auth header to all outgoing requests to reference-service
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
public class BasicAuthInterceptor implements ClientHttpRequestInterceptor {

    private final String authHeader;

    public BasicAuthInterceptor(String username, String password) {
        String credentials = username + ":" + password;
        String encodedCredentials = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        this.authHeader = "Basic " + encodedCredentials;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {
        
        // Add Basic Auth header to every request
        request.getHeaders().set("Authorization", authHeader);
        
        return execution.execute(request, body);
    }
}