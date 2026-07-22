package eshopUser.userService.security;
import eshopUser.userService.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

/**
 * Spring security representation of application user.
 *
 * This class adapts the user entity to UserDetails interface,
 * so spring security can use it for authentication and authorization.
 */
public class UserDetailsImpl implements UserDetails {

    private final User user;

    private final Set<GrantedAuthority> authorities;

    public UserDetailsImpl(User user) {
        Objects.requireNonNull(user);
        this.user = user;
        this.authorities = new HashSet<>();
        addUserRole();
    }

    public UserDetailsImpl(User user, Collection<GrantedAuthority> authorities) {
        Objects.requireNonNull(user);
        Objects.requireNonNull(authorities);
        this.user = user;
        this.authorities = new HashSet<>();
        addUserRole();
        this.authorities.addAll(authorities);
    }

    /**
     * Adds user role as spring security authority.
     *
     * Spring security expects roles in format ROLE_NAME,
     * for example ROLE_CUSTOMER or ROLE_ADMIN.
     */
    private void addUserRole() {
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.unmodifiableCollection(authorities);
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getLogin();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public User getUser() {
        return user;
    }
}

