package com.virtustrike.gaming.pvt.software.security;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String jsonResponse = String.format(
                "{" +
                        "\"status\": 401," +
                        "\"error\": \"Unauthorized\"," +
                        "\"message\": \"Authentication required. Please log in to access this resource.\"," +
                        "\"path\": \"%s\"," +
                        "\"timestamp\": \"%s\"" +
                        "}",
                request.getRequestURI(),
                timestamp
        );

        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
    }
}