package eshopUser.userService.security;

import eshopUser.userService.dao.UserDao;
import eshopUser.userService.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service used by spring security to load users from the database.
 *
 * This class searches user by login and converts application user
 * entity to spring security user details.
 */
@Service
public class UserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    private final UserDao userDao;

    @Autowired
    public UserDetailsService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Loads user by login.
     *
     * This method is called by spring security during authentication.
     * If user does not exist, username not found exception is thrown.
     *
     * @param login user login
     * @return spring security user details
     * @throws UsernameNotFoundException if user with given login is not found
     */
    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        final User user = userDao.findByLogin(login);
        if (user == null) {
            throw new UsernameNotFoundException("User with username " + login + " not found.");
        }
        return new UserDetailsImpl(user);
    }
}