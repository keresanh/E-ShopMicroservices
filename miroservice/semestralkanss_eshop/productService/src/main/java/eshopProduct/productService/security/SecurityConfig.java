package eshopProduct.productService.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Security configuration for the product service.
 *
 * This class defines public endpoints, admin-only endpoints
 * and basic authentication for product management.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder productPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Creates in-memory admin user.
     *
     * This user is used for simple authentication in the product service.
     * admin has role ADMIN and can create, update and delete product data.
     *
     * @param productPasswordEncoder password encoder for admin password
     * @return user details service with admin user
     */
    @Bean
    public UserDetailsService productUsers(PasswordEncoder productPasswordEncoder) {
        UserDetails admin = User.builder()
                .username("admin")
                .password(productPasswordEncoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }

    /**
     * Defines security rules for product service endpoints.
     *
     * Get requests for products, categories, ratings, prices and stock
     * are public. Changing data is allowed only for users with ADMIN role.
     *
     * @param http http security configuration
     * @return configured security filter chain
     * @throws Exception if security configuration fails
     */
    @Bean
    public SecurityFilterChain productSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/rest/products/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/rest/categories/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/rest/ratings/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/rest/products/*/prices").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/rest/products/*/stock").permitAll()
                        .requestMatchers("/actuator/**").permitAll()

                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/rest/products/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/rest/products/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/rest/products/**").hasRole("ADMIN")

                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/rest/categories/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/rest/categories/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/rest/categories/**").hasRole("ADMIN")

                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/rest/products/*/prices").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/rest/products/*/stock").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/rest/stock-items/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/rest/stock-items/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .httpBasic(withDefaults());

        return http.build();
    }
}