package eshopUser.userService.dao;

import jakarta.persistence.NoResultException;
import eshopUser.userService.model.User;
import org.springframework.stereotype.Repository;

@Repository
public class UserDao extends BaseDao<User>{
    public UserDao() { super(User.class); }

    public User findByLogin(String login) {
        try {
            return entityManager.createQuery(
                            "SELECT u FROM User u WHERE u.login = :login", User.class)
                    .setParameter("login", login)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
