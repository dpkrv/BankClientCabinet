package ru.synergy.academy;

import ru.synergy.academy.model.*;
import ru.synergy.academy.service.*;
import ru.synergy.academy.dao.FileUserDao;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final AuthService auth = new AuthService();
    private static final BankService bank = new BankService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Личный кабинет клиента банка ===");
        while (true) {
            if (auth.getCurrentUser() == null) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private static void showLoginMenu() {
        System.out.print("Логин: ");
        String login = scanner.nextLine();
        System.out.print("Пароль: ");
        String pass = scanner.nextLine();

        if (auth.login(login, pass)) {
            System.out.println("Добро пожаловать, " + auth.getCurrentUser().getFullName() + "!");
        } else {
            System.out.println("Неверный логин или пароль.");
        }
    }

    private static void showMainMenu() {
        User user = auth.getCurrentUser();
        System.out.println("\n--- Меню ---");
        System.out.println("1. Просмотр счета");
        System.out.println("2. История транзакций");
        System.out.println("3. Пополнение");
        System.out.println("4. Снятие");
        System.out.println("5. Перевод");
        System.out.println("6. Смена пароля");
        System.out.println("7. Статистика расходов/доходов");
        if (user.getRole() == Role.ADMIN) {
            System.out.println("8. Админ-панель");
        }
        System.out.println("0. Выход");

        int choice = readInt();
        switch (choice) {
            case 1 -> showAccount();
            case 2 -> showTransactions();
            case 3 -> deposit();
            case 4 -> withdraw();
            case 5 -> transfer();
            case 6 -> changePassword();
            case 7 -> showStatistics();
            case 8 -> {
                if (user.getRole() == Role.ADMIN) adminPanel();
                else System.out.println("Доступ запрещён.");
            }
            case 0 -> {
                auth.logout();
                System.out.println("Выход...");
            }
            default -> System.out.println("Неверный выбор.");
        }
    }

    private static void showAccount() {
        Account acc = auth.getCurrentUser().getAccount();
        System.out.printf("Счет: %s | Тип: %s | Баланс: %.2f RUB\n",
                acc.getAccountNumber(), acc.getType(), acc.getBalance());
        double usdRate = CurrencyService.getUsdRate();
        if (usdRate > 0) {
            System.out.printf("Курс: 1 USD = %.2f RUB\n", 1 / usdRate);
        }
    }

    private static void showTransactions() {
        var list = bank.getLast10Transactions(auth.getCurrentUser());
        System.out.println("Последние 10 транзакций:");
        for (int i = 0; i < list.size(); i++) {
            Transaction t = list.get(i);
            System.out.printf("%d. %s\n", i+1, t);
            System.out.println("   Тип: " + t.getType() + " | Статус: " + t.getStatus());
            if (t.getRecipientLogin() != null) {
                System.out.println("   Получатель: " + t.getRecipientLogin());
            }
        }
    }

    private static void deposit() {
        System.out.print("Сумма пополнения: ");
        double amount = readDouble();
        if (bank.deposit(auth.getCurrentUser(), amount)) {
            System.out.println("Успешно пополнено!");
        } else {
            System.out.println("Ошибка: сумма должна быть положительной.");
        }
    }

    private static void withdraw() {
        System.out.print("Сумма снятия: ");
        double amount = readDouble();
        if (bank.withdraw(auth.getCurrentUser(), amount)) {
            System.out.println("Успешно снято!");
        } else {
            System.out.println("Ошибка: недостаточно средств или неверная сумма.");
        }
    }

    private static void transfer() {
        System.out.print("Логин получателя: ");
        String to = scanner.nextLine();
        System.out.print("Сумма: ");
        double amount = readDouble();
        if (bank.transfer(auth.getCurrentUser(), to, amount)) {
            System.out.println("Перевод выполнен!");
        } else {
            System.out.println("Ошибка: пользователь не найден или недостаточно средств.");
        }
    }

    private static void changePassword() {
        System.out.print("Старый пароль: ");
        String old = scanner.nextLine();
        System.out.print("Новый пароль: ");
        String newP = scanner.nextLine();
        if (auth.changePassword(old, newP)) {
            System.out.println("Пароль изменён.");
        } else {
            System.out.println("Ошибка: неверный старый пароль.");
        }
    }

    private static void showStatistics() {
        System.out.print("Дата с (гггг-ММ-дд): ");
        LocalDateTime from = parseDate(scanner.nextLine() + "T00:00:00");
        System.out.print("Дата по (гггг-ММ-дд): ");
        LocalDateTime to = parseDate(scanner.nextLine() + "T23:59:59");
        if (from == null || to == null) {
            System.out.println("Неверный формат даты.");
            return;
        }
        double income = bank.getIncome(auth.getCurrentUser(), from, to);
        double expense = bank.getExpense(auth.getCurrentUser(), from, to);
        System.out.printf("Доходы: %.2f | Расходы: %.2f | Итог: %.2f\n", income, expense, income - expense);
    }

    private static void adminPanel() {
        System.out.println("Админ-панель: список пользователей");
        new FileUserDao().findAll().forEach(u ->
                System.out.printf("%s | %s | %.2f RUB\n", u.getLogin(), u.getFullName(), u.getAccount().getBalance())
        );
    }

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.print("Введите число: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.print("Введите число: ");
            }
        }
    }

    private static LocalDateTime parseDate(String input) {
        try {
            return LocalDateTime.parse(input);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}