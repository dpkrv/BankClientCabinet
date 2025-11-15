package ru.synergy.academy.dao;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import ru.synergy.academy.model.*;
import ru.synergy.academy.util.LocalDateTimeAdapter;
import ru.synergy.academy.util.PasswordUtil;
import java.time.LocalDateTime;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class FileUserDao implements UserDao {
    private final String FILE_PATH = "users.txt";
    private final Gson gson;
    private List<User> users;

    public FileUserDao() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
        loadUsers();
        if (users.isEmpty()) {
            initDefaultUsers();
            saveAll();
        }
    }

    private void loadUsers() {
        try {
            if (new File(FILE_PATH).exists()) {
                String content = Files.readString(new File(FILE_PATH).toPath());
                Type type = new TypeToken<List<User>>(){}.getType();
                users = gson.fromJson(content, type);
                if (users == null) users = new ArrayList<>();
            } else {
                users = new ArrayList<>();
            }
        } catch (Exception e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
            users = new ArrayList<>();
        }
    }

    private void saveAll() {
        try (Writer writer = new FileWriter(FILE_PATH)) {
            gson.toJson(users, writer);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    @Override
    public User findByLogin(String login) {
        return users.stream()
                .filter(u -> u.getLogin().equals(login))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    @Override
    public boolean save(User user) {
        if (findByLogin(user.getLogin()) != null) return false;
        users.add(user);
        saveAll();
        return true;
    }

    @Override
    public boolean update(User user) {
        User existing = findByLogin(user.getLogin());
        if (existing == null) return false;
        users.remove(existing);
        users.add(user);
        saveAll();
        return true;
    }

    private void initDefaultUsers() {
        Account acc1 = new Account("40817810099910000001", "Текущий", 50000.0, "user1");
        Account acc2 = new Account("40817810099910000002", "Текущий", 30000.0, "user2");
        Account adminAcc = new Account("40817810099910000003", "Админ", 100000.0, "admin");

        User user1 = new User("user1", PasswordUtil.hashPassword("pass123"), "Иванов И.И.", acc1, Role.USER);
        User user2 = new User("user2", PasswordUtil.hashPassword("pass456"), "Петров П.П.", acc2, Role.USER);
        User admin = new User("admin", PasswordUtil.hashPassword("admin"), "Админ А.А.", adminAcc, Role.ADMIN);

        users.add(user1);
        users.add(user2);
        users.add(admin);

        acc1.deposit(1000, "Зарплата");
        acc1.withdraw(200, "Покупка");
    }
}