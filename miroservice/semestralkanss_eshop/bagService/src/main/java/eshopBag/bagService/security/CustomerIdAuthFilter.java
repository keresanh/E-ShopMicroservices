package eshopBag.bagService.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Simplified authentication filter used for the semester project.
 * The authenticated customer is identified by the X-Customer-Id header.
 * This keeps bag, order and payment endpoints protected without JWT.
 */
public class CustomerIdAuthFilter extends OncePerRequestFilter {

    public static final String CUSTOMER_ID_HEADER = "X-Customer-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(CUSTOMER_ID_HEADER);

        if (header != null && !header.isBlank()) {
            try {
                Integer customerId = Integer.parseInt(header.trim());
                var auth = new UsernamePasswordAuthenticationToken(
                        customerId,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (NumberFormatException ignored) {}
        }

        chain.doFilter(request, response);
    }
}
