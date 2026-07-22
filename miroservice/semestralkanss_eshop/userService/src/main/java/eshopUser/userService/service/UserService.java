package eshopUser.userService.service;

import eshopUser.userService.dao.UserDao;
import eshopUser.userService.exeption.ShopNotFoundException;
import eshopUser.userService.exeption.ValidationException;
import eshopUser.userService.model.Role;
import eshopUser.userService.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service for managing users.
 * Handles account registration, encryption, profile updates,
 * and customer wishlist management.
 */
@Service
public class UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDao userDao,
                       PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Persists a new user into the database.
     * Encodes the password and initializes a shopping bag for non-admin users.
     *
     * @param user the user entity to register
     * @throws ValidationException if the user login already exists
     */
    @Transactional
    public void persist(User user) {
        Objects.requireNonNull(user);
        if (exists(user.getLogin())) {
            throw new ValidationException("User with login " + user.getLogin() + " already exists.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) {
            user.setRole(Role.CUSTOMER);
        }

        userDao.persist(user);
    }

    /**
     * Checks if a user with the given login exists in the system.
     *
     * @param login the login identifier to check
     * @return true if the user exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean exists(String login) {
        return userDao.findByLogin(login) != null;
    }

    /**
     * Updates the password for the given user with encryption.
     * @param user the target user entity
     * @param newPassword the raw unencrypted new password
     */
    @Transactional
    public void changePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userDao.update(user);
    }

    /**
     * Adds a product to the user's wishlist.
     *
     * @param user the user whose wishlist will be modified
     * @param productId the unique identifier of the product to add
     */
    @Transactional
    public void addProductToWishlist(User user, Integer productId) {
        if (user == null) {
            throw new ValidationException("User must not be null");
        }

        if (productId == null) {
            throw new ValidationException("Product ID must not be null");
        }

        User attachedUser = userDao.find(user.getId());
        if (attachedUser == null) {
            throw ShopNotFoundException.create("User", user.getId());
        }

        if (!attachedUser.getWishlistProductIds().contains(productId)) {
            attachedUser.getWishlistProductIds().add(productId);
            userDao.update(attachedUser);
        }
    }

    /**
     * Removes a product from the user's wishlist.
     */
    @Transactional
    public void removeProductFromWishlist(User user, Integer productId) {
        if (user == null) {
            throw new ValidationException("User must not be null");
        }

        if (productId == null) {
            throw new ValidationException("Product ID must not be null");
        }

        User attachedUser = userDao.find(user.getId());
        if (attachedUser == null) {
            throw ShopNotFoundException.create("User", user.getId());
        }

        boolean removed = attachedUser.getWishlistProductIds().removeIf(id -> id.equals(productId));

        if (removed) {
            userDao.update(attachedUser);
        }
    }

    /**
     * Returns the list of products currently in the user's wishlist.
     */
    @Transactional(readOnly = true)
    public List<Integer> getWishlistProductIds(User user) {
        if (user == null) {
            throw new ValidationException("User must not be null");
        }

        User attachedUser = userDao.find(user.getId());
        if (attachedUser == null) {
            throw ShopNotFoundException.create("User", user.getId());
        }

        return attachedUser.getWishlistProductIds();
    }

    /**
     * Checks if a specific product is present in the user's wishlist.
     */
    @Transactional(readOnly = true)
    public boolean isProductInWishlist(User user, Integer productId) {
        if (user == null) {
            throw new ValidationException("User must not be null");
        }

        if (productId == null) {
            throw new ValidationException("Product ID must not be null");
        }

        User attachedUser = userDao.find(user.getId());
        if (attachedUser == null) {
            throw ShopNotFoundException.create("User", user.getId());
        }

        return attachedUser.getWishlistProductIds().contains(productId);
    }

    /**
     * Updates personal profile information for the specified user.
     *
     * @param userId the unique identifier of the user to update
     * @param name new first name
     * @param surname new last name
     * @param phoneNumber new phone number
     * @param email new email address
     * @return the updated User entity
     */
    @Transactional
    public User updateUserProfile(Integer userId, String name, String surname,
                                  String phoneNumber, String email) {
        User user = userDao.find(userId);
        if (user == null) {
            throw ShopNotFoundException.create("User ", userId);
        }

        user.setName(name);
        user.setSurname(surname);
        user.setPhoneNumber(phoneNumber);
        user.setEmail(email);

        return userDao.update(user);
    }

    /**
     * Finds and returns a User entity by its ID.
     */
    @Transactional(readOnly = true)
    public User getUser(Integer userId) {
        User user = userDao.find(userId);
        if (user == null) {
            throw ShopNotFoundException.create("User ", userId);
        }
        return user;
    }

    /**
     * Completely empties the user's wishlist.
     *
     * @param user the user whose wishlist will be cleared
     */
    @Transactional
    public void clearWishlist(User user) {
        if (user == null) {
            throw new ValidationException("User must not be null");
        }

        User attachedUser = userDao.find(user.getId());
        if (attachedUser == null) {
            throw ShopNotFoundException.create("User", user.getId());
        }

        attachedUser.getWishlistProductIds().clear();
        userDao.update(attachedUser);
    }
}