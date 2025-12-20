package org.example.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Scanner;

public class Bcrypt {
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public static String hashPassword(String plainPassword) {
        return encoder.encode(plainPassword);
    }

    public static boolean verifyPassword(String plainPassword, String storedHash) {
        return encoder.matches(plainPassword, storedHash);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Выберите действие:");
        System.out.println("1 — Сгенерировать хэш пароля");
        System.out.println("2 — Проверить пароль по хэшу");
        System.out.print("Ваш выбор: ");
        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            System.out.print("Введите пароль для хэширования: ");
            String password = scanner.nextLine();
            String hash = hashPassword(password);
            System.out.println("\nСгенерированный хэш:");
            System.out.println(hash);
        } else if (choice.equals("2")) {
            System.out.print("Введите пароль для проверки: ");
            String password = scanner.nextLine();
            System.out.print("Введите сохранённый хэш: ");
            String hash = scanner.nextLine();

            boolean ok = verifyPassword(password, hash);
            System.out.println("\nРезультат проверки: " + (ok ? "Пароль совпадает" : " Пароль неверный"));
        } else {
            System.out.println("Некорректный выбор. Запустите программу снова.");
        }

        scanner.close();
    }
}
