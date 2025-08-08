package com.virtustrike.gaming.pvt.software.security;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.virtustrike.gaming.pvt.software.entity.User;
import com.virtustrike.gaming.pvt.software.repo.UserRepo;
import com.virtustrike.gaming.pvt.software.security.model.TokenClaim;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    private UserRepo userRepo;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        log.info("Request URI: [{}]", requestURI);

        // Allow white-listed URIs
        if (isUriInWhiteList(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Get token from Authorization header
        final String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            log.warn("Authorization header missing or invalid");
            writeErrorResponse(response, 811, "Authorization header must start with Bearer.");
            return;
        }

        final String token = header.substring(7);

        try {
            if (!tokenProvider.validateToken(token)) {
                writeErrorResponse(response, 812, "Invalid token.");
                return;
            }

            if (tokenProvider.isTokenExpired(token)) {
                writeErrorResponse(response, 813, "Token expired.");
                return;
            }

            TokenClaim claims = tokenProvider.getClaims(token);
            if (claims == null || claims.getMobileNumber() == null) {
                writeErrorResponse(response, 815, "Invalid token claims.");
                return;
            }

            User user = userRepo.findByMobileNumberUser(claims.getMobileNumber());
            if (user == null) {
                writeErrorResponse(response, 814, "User not found.");
                return;
            }

            List<SimpleGrantedAuthority> authorities = claims.getRoleList().stream()
            	    .map(SimpleGrantedAuthority::new)
            	    .collect(Collectors.toList());

            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(claims.getEmail(), null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("Token validation error", e);
            writeErrorResponse(response, 413, "Authentication failed.");
        }
    }

    private void writeErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\": \"" + message + "\"}");
    }

    private boolean isUriInWhiteList(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        for (String path : SecurityUrlProvider.WHITE_LIST) {
            if (pathMatcher.match(path, servletPath) || servletPath.startsWith(contextPath + path)) {
                return true;
            }
        }
        return false;
    }
}