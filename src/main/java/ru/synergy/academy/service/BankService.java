package ru.synergy.academy.service;

import ru.synergy.academy.dao.FileUserDao;
import ru.synergy.academy.dao.UserDao;
import ru.synergy.academy.model.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class BankService {
    private final UserDao userDao = new FileUserDao();

    public boolean deposit(User user, double amount) {
        if (amount <= 0) return false;
        return user.getAccount().deposit(amount, "Пополнение через кабинет");
    }

    public boolean withdraw(User user, double amount) {
        if (amount <= 0) return false;
        return user.getAccount().withdraw(amount, "Снятие через кабинет");
    }

    public boolean transfer(User from, String toLogin, double amount) {
        if (amount <= 0) return false;
        User to = userDao.findByLogin(toLogin);
        if (to == null || to.equals(from)) return false;
        return from.getAccount().transfer(to.getAccount(), amount, "Перевод клиенту");
    }

    public List<Transaction> getLast10Transactions(User user) {
        return user.getAccount().getTransactions().stream()
                .limit(10)
                .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByPeriod(User user, LocalDateTime from, LocalDateTime to) {
        return user.getAccount().getTransactions().stream()
                .filter(t -> !t.getDate().isBefore(from) && !t.getDate().isAfter(to))
                .collect(Collectors.toList());
    }

    public double getIncome(User user, LocalDateTime from, LocalDateTime to) {
        return getTransactionsByPeriod(user, from, to).stream()
                .filter(t -> t.getAmount() > 0)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getExpense(User user, LocalDateTime from, LocalDateTime to) {
        return getTransactionsByPeriod(user, from, to).stream()
                .filter(t -> t.getAmount() < 0)
                .mapToDouble(t -> -t.getAmount())
                .sum();
    }
}