package com.virtustrike.gaming.pvt.software.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

//	@Bean
//	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//	    http
//	        .authorizeHttpRequests(auth -> auth
//	            .requestMatchers(
//	                "/", "/index.html", "/login.html", "/about.html", "/boking.html",
//	                "/contact.html", "/game.html", "/details.html", "/register.html", "/service.html",
//	                "/css/**", "/js/**", "/images/**", "/videos/**"
//	            ).permitAll()
//	            .anyRequest().authenticated()
//	        )
//	        .formLogin()
//	            .loginPage("/login.html")
//	            .permitAll()
//	        .and()
//	        .csrf().disable();
//
//	    return http.build();
//	}
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

		return http.build();
	}

//	@Bean
//	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//
//		http
//		.csrf(csrf -> csrf.disable()) 
//		.authorizeHttpRequests(auth -> auth.anyRequest().permitAll()); 
//
//	return http.build();
//	}
}