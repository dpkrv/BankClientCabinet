package ru.synergy.academy.dao;

import ru.synergy.academy.model.User;
import java.util.List;

public interface UserDao {
    User findByLogin(String login);
    List<User> findAll();
    boolean save(User user);
    boolean update(User user);
}