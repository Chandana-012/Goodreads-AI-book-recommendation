package com.example.goodreads.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.example.goodreads.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Turns on @PreAuthorize checks on controller methods
public class SecurityConfig {

    // Our JWT filter: checks the token on every request
    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    // BCrypt: hashes passwords at register and checks them at login
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Spring Security's own credential checker, exposed so AuthController can use
    // it in /login
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Allow POST from Postman
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin())) // Let the H2 console show its
                                                                                       // frames
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // No
                                                                                                              // session:
                                                                                                              // every
                                                                                                              // request
                                                                                                              // carries
                                                                                                              // the
                                                                                                              // token
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll() // Register and login are open
                        .requestMatchers("/h2-console/**").permitAll() // H2 console is open
                        .anyRequest().authenticated() // Everything else needs a valid token
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class); // Read the token first

        // Basic Auth removed: .httpBasic(...) is gone – only a token logs you in

        return http.build();
    }
}
