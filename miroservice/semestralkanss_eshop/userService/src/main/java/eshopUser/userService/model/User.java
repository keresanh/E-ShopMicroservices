package eshopUser.userService.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shop_user")
public class User extends AbstractEntity{

    @Basic(optional = false)
    @Column(name = "login", nullable = false, unique = true)
    private String login;

    @Basic(optional = false)
    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @Column(name = "name")
    private String name;

    @Column(name = "surname")
    private String surname;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @ElementCollection
    @CollectionTable(
            name = "user_wishlist",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Column(name = "product_id")
    private List<Integer> wishlistProductIds = new ArrayList<>();

    public void editPassword(String newPassword) {
        this.password = newPassword;
    }

    public void editLogin(String newLogin) {
        this.login = newLogin;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Integer> getWishlistProductIds() {
        return wishlistProductIds;
    }

    public void setWishlistProductIds(List<Integer> wishlistProductIds) {
        this.wishlistProductIds = wishlistProductIds;
    }
}
