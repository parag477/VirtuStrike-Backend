package com.virtustrike.gaming.pvt.software.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CORSFilter implements Filter {

	public CORSFilter() {
		System.out.println("CORSFilter: Object created...");
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {

		HttpServletResponse response = (HttpServletResponse) res;
		HttpServletRequest request = (HttpServletRequest) req;

		// Allow origin (for local front-end)
		response.setHeader("Access-Control-Allow-Origin", "http://localhost:4200");

		// CORS Configuration
		response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
		response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type, X-Requested-With");
		response.setHeader("Access-Control-Allow-Credentials", "false"); // "true"
		response.setHeader("Access-Control-Max-Age", "3600");

		// Handle pre-flight requests
		if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			response.setStatus(HttpServletResponse.SC_OK);
		} else {
			chain.doFilter(req, res);
		}
	}

	@Override
	public void init(FilterConfig filterConfig) {
		// No initialization needed
	}

	@Override
	public void destroy() {
		// No resource to cleanup
	}
}