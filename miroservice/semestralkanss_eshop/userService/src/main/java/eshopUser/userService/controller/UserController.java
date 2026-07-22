package eshopUser.userService.controller;

import eshopUser.userService.dto.UserDto;
import eshopUser.userService.dto.mapper.UserDtoMapper;
import eshopUser.userService.model.Role;
import eshopUser.userService.model.User;
import eshopUser.userService.security.UserDetailsImpl;
import eshopUser.userService.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing users and their profiles.
 * Provides endpoints for registration, retrieving current user profile data,
 * and managing user wishlists.
 */
@RestController
@RequestMapping("/rest/users")
public class UserController {

    private final UserService userService;
    private final UserDtoMapper dtoMapper;

    public UserController(UserService userService, UserDtoMapper dtoMapper) {
        this.userService = userService;
        this.dtoMapper = dtoMapper;
    }

    /**
     * New user registration
     * An anonymous user can only register as CUSTOMER
     * POST /rest/users/register
     *
     * @param user the user data for registration
     */
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody User user) {
        user.setRole(Role.CUSTOMER);
        userService.persist(user);
    }

    /**
     * Get data of the currently logged-in user
     * GET /rest/users/current
     *
     * @param auth the authentication context containing current user details
     * @return data transfer object with information about current user
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @GetMapping(value = "/current", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto getCurrent(Authentication auth) {
        return dtoMapper.toDto(getUserFromAuth(auth));
    }

    /**
     * Update profile of the currently logged-in user
     * PATCH /rest/users/current
     *
     * @param userDto updated profile details from request body
     * @param auth the authentication context
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @PatchMapping(value = "/current", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProfile(@RequestBody UserDto userDto, Authentication auth) {
        User currentUser = getUserFromAuth(auth);

        userService.updateUserProfile(
                currentUser.getId(),
                userDto.name(),
                userDto.surname(),
                userDto.phoneNumber(),
                userDto.email()
        );
    }

    /**
     * Get wishlist of the current user
     * GET /rest/users/current/wishlist
     *
     * @param auth the authentication context
     * @return list of product IDs present in user's wishlist
     */
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping(value = "/current/wishlist", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Integer> getWishlist(Authentication auth) {
        User currentUser = getUserFromAuth(auth);
        return userService.getWishlistProductIds(currentUser);
    }

    /**
     * Add product to the current user's wishlist
     * POST /rest/users/current/wishlist/{productId}
     *
     * @param productId the unique identifier of the product to add
     * @param auth the authentication context
     */
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping(value = "/current/wishlist/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addToWishlist(@PathVariable Integer productId, Authentication auth) {
        userService.addProductToWishlist(getUserFromAuth(auth), productId);
    }

    /**
     * Remove product from the current user's wishlist
     * DELETE /rest/users/current/wishlist/{productId}
     */
    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping(value = "/current/wishlist/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromWishlist(@PathVariable Integer productId, Authentication auth) {
        userService.removeProductFromWishlist(getUserFromAuth(auth), productId);
    }

    /**
     * Clear wishlist of the current user
     * DELETE /rest/users/current/wishlist
     */
    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping(value = "/current/wishlist")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearWishlist(Authentication auth) {
        userService.clearWishlist(getUserFromAuth(auth));
    }

    private User getUserFromAuth(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UserDetailsImpl) {
            return ((UserDetailsImpl) auth.getPrincipal()).getUser();
        }

        throw new AccessDeniedException("User is not authenticated or invalid details");
    }
}