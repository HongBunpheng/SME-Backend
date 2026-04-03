package com.wingbank.smeportal.config;

import com.wingbank.smeportal.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final com.wingbank.smeportal.security.AppUserDetailsService userDetailsService;
    @org.springframework.beans.factory.annotation.Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/h2-console/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/**").hasAuthority("dashboard:view")
                        .requestMatchers(HttpMethod.GET, "/api/transactions").hasAuthority("transaction:view")
                        .requestMatchers(HttpMethod.GET, "/api/transactions/business/**").hasAuthority("transaction:view")
                        .requestMatchers(HttpMethod.POST, "/api/transactions").hasAuthority("transaction:manage")
                        .requestMatchers(HttpMethod.PATCH, "/api/transactions/**").hasAuthority("transaction:manage")
                        .requestMatchers(HttpMethod.DELETE, "/api/transactions/**").hasAuthority("transaction:manage")
                        .requestMatchers(HttpMethod.GET, "/api/reports").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/reports/business/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/reports").authenticated()
                        .requestMatchers("/api/users/**").hasAuthority("staff:manage")
                        .requestMatchers(HttpMethod.POST, "/api/customer-service/requests").hasAnyAuthority("support:request", "support:manage", "admin:manage")
                        .requestMatchers(HttpMethod.GET, "/api/customer-service/requests/business/**").hasAnyAuthority("support:request", "support:manage", "admin:manage")
                        .requestMatchers(HttpMethod.POST, "/api/customer-service/requests/*/messages").hasAnyAuthority("support:request", "support:reply", "support:manage", "admin:manage")
                        .requestMatchers(HttpMethod.PATCH, "/api/customer-service/requests/*").hasAnyAuthority("support:request", "support:manage", "admin:manage")
                        .requestMatchers("/api/support-ops/**").hasAuthority("support:manage")
                        .requestMatchers("/api/admin/roles/**").hasAuthority("admin:manage")
                        .requestMatchers("/api/businesses").hasAuthority("admin:manage")
                        .requestMatchers("/api/notifications/**").authenticated()
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }

    @Bean
    AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());
        configuration.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
