package eshopBag.bagService.security;

import eshopBag.bagService.exception.ValidationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility class for working with spring security context.
 *
 * This class is used to get information about the currently
 * authenticated customer.
 */
public class SecurityUtils {
    private SecurityUtils() {}

    public static Integer getCurrentCustomerId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Integer)) {
            throw new ValidationException("No authenticated customer found in security context");
        }
        return (Integer) auth.getPrincipal();
    }

    /**
     * Checks if there is an authenticated customer in the current session.
     *
     * @return true if the customer is authenticated, false otherwise
     */
    public static boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof Integer;
    }
}