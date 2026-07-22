package eshopBag.bagService.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


/**
 * Security configuration for the bag service.
 *
 * This class defines access rules for rest endpoints and registers
 * a custom authentication filter based on customer id.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public CustomerIdAuthFilter customerIdAuthFilter() {
        return new CustomerIdAuthFilter();
    }

    /**
     * Defines security filter chain for http requests.
     *
     * @param http http security configuration
     * @return configured security filter chain
     * @throws Exception if security configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // the service does not store user sessions
                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // csrf protection is disabled because the service is a stateless rest api
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)

                // access rules for endpoints
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/rest/bag/**").hasRole("CUSTOMER")
                        .requestMatchers("/rest/orders/**").hasRole("CUSTOMER")
                        .requestMatchers("/rest/payments/**").hasRole("CUSTOMER")
                        .anyRequest().authenticated()
                )

                .addFilterBefore(customerIdAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}