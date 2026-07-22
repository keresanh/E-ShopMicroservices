package eshopUser.userService.security;

import eshopUser.userService.model.User;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility class for working with spring security context.
 *
 * This class helps to get the currently authenticated user
 * from the security context.
 */
public class SecurityUtils {

    /**
     * Retrieves the currently authenticated user entity.
     *
     * @return the current User object, or null if the user is not authenticated
     */
    public static User getCurrentUser() {
        final UserDetailsImpl ud = getCurrentUserDetails();
        return ud != null ? ud.getUser() : null;
    }

    /**
     * Retrieves the detailed user principal from the security context.
     *
     * @return the current UserDetailsImpl instance, or null if not available
     */
    public static UserDetailsImpl getCurrentUserDetails() {
        final SecurityContext context = SecurityContextHolder.getContext();
        if (context.getAuthentication() != null && context.getAuthentication().getPrincipal() instanceof UserDetailsImpl) {
            return (UserDetailsImpl) context.getAuthentication().getPrincipal();
        }
        return null;
    }

    /**
     * Checks if the current request is unauthenticated or anonymous.
     *
     * @return true if the current user is anonymous, false otherwise
     */
    public static boolean isAuthenticatedAnonymously() {
        return getCurrentUserDetails() == null;
    }
}