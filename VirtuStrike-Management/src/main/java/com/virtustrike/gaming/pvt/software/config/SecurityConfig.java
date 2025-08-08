// //SecurityConfig.java
// package com.virtustrike.gaming.pvt.software.config;

// import com.virtustrike.gaming.pvt.software.security.JwtAuthenticationFilter;
// import com.virtustrike.gaming.pvt.software.security.RestAuthenticationEntryPoint;
// import com.virtustrike.gaming.pvt.software.security.SecurityUrlProvider;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
// import org.springframework.web.cors.CorsConfiguration;
// import org.springframework.web.cors.CorsConfigurationSource;
// import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// import java.util.List;

// @Configuration
// @EnableWebSecurity
// @EnableMethodSecurity
// public class SecurityConfig {

//     @Autowired
//     private JwtAuthenticationFilter jwtAuthenticationFilter;

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         http
//             .csrf().disable()
//             .authorizeHttpRequests()
//                 .requestMatchers(SecurityUrlProvider.WHITE_LIST).permitAll()
//                 .requestMatchers("/admin/**").hasAnyRole("ADMIN","USER")
//                 .requestMatchers("/user/**").permitAll()
//                 .anyRequest().authenticated()
//             .and()
//             .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//             .and()
//             .exceptionHandling().authenticationEntryPoint(new RestAuthenticationEntryPoint());

//         http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

//         return http.build();
//     }

//     @Bean
//     public CorsConfigurationSource corsConfigurationSource() {
//         CorsConfiguration config = new CorsConfiguration();
//         config.setAllowedOrigins(List.of(
//             "http://localhost:4200",
//             "https://virtustrike-fe.vercel.app",
//             "http://virtustrike-frontend.s3-website.ap-south-1.amazonaws.com",
//             "https://virtustrike.com",
//             "http://virtustrike.com",
//             "https://www.virtustrike.com"   // Add this
//         ));
//         config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//         config.setAllowedHeaders(List.of("*"));
//         config.setAllowCredentials(true);
//         config.setMaxAge(3600L);

//         UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//         source.registerCorsConfiguration("/**", config);
//         return source;
//     }

// }

package com.virtustrike.gaming.pvt.software.config;

import com.virtustrike.gaming.pvt.software.security.JwtAuthenticationFilter;
import com.virtustrike.gaming.pvt.software.security.RestAuthenticationEntryPoint;
import com.virtustrike.gaming.pvt.software.security.SecurityUrlProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors().and()
            .csrf().disable()
            .authorizeHttpRequests()
                .requestMatchers(SecurityUrlProvider.WHITE_LIST).permitAll()
                .requestMatchers("/admin/**").hasAnyRole("ADMIN","USER")
                .requestMatchers("/user/**").hasAnyRole("ADMIN","USER")
                .anyRequest().authenticated()
            .and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .exceptionHandling().authenticationEntryPoint(new RestAuthenticationEntryPoint());

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}