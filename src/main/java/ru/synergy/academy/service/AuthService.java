package ru.synergy.academy.service;

import ru.synergy.academy.dao.FileUserDao;
import ru.synergy.academy.dao.UserDao;
import ru.synergy.academy.model.User;
import ru.synergy.academy.util.PasswordUtil;

public class AuthService {
    private final UserDao userDao = new FileUserDao();
    private User currentUser;

    public boolean login(String login, String password) {
        User user = userDao.findByLogin(login);
        if (user != null && PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            currentUser = user;
            return true;
        }
        return false;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean changePassword(String oldPass, String newPass) {
        if (currentUser == null || !PasswordUtil.verifyPassword(oldPass, currentUser.getPasswordHash())) {
            return false;
        }
        currentUser.setPasswordHash(PasswordUtil.hashPassword(newPass));
        return userDao.update(currentUser);
    }
}