package org.example;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final DatabaseManager dbManager = new DatabaseManager();
    private static String string1 = "";
    private static String string2 = "";

    public static void main(String[] args) {
        dbManager.connect();
        showMenu();
    }

    private static void showMenu() {
        while (true) {
            System.out.println("\n=== СТРОКОВЫЙ ПРОЦЕССОР ===");
            System.out.println("1. Вывести все таблицы из MySQL");
            System.out.println("2. Создать таблицу в MySQL");
            System.out.println("3. Ввести две строки с клавиатуры");
            System.out.println("4. Подсчитать размер ранее введенных строк");
            System.out.println("5. Объединить две строки в единое целое");
            System.out.println("6. Сравнить две ранее введенные строки");
            System.out.println("7. Сохранить все данные из MySQL в Excel");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // очистка буфера

            switch (choice) {
                case 1:
                    showAllTables();
                    break;
                case 2:
                    createTable();
                    break;
                case 3:
                    inputStrings();
                    break;
                case 4:
                    calculateLength();
                    break;
                case 5:
                    concatenateStrings();
                    break;
                case 6:
                    compareStrings();
                    break;
                case 7:
                    saveToExcel();
                    break;
                case 0:
                    System.out.println("Выход из программы...");
                    dbManager.disconnect();
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private static void showAllTables() {
        try {
            System.out.println("\n--- Все таблицы в базе данных ---");
            dbManager.showAllTables();
        } catch (SQLException e) {
            System.out.println("Ошибка при получении таблиц: " + e.getMessage());
        }
    }

    private static void createTable() {
        try {
            dbManager.createStringsTable();
            System.out.println("Таблица успешно создана!");
        } catch (SQLException e) {
            System.out.println("Ошибка при создании таблицы: " + e.getMessage());
        }
    }

    private static void inputStrings() {
        System.out.println("\n--- Ввод строк ---");

        System.out.print("Введите первую строку (не менее 50 символов): ");
        string1 = scanner.nextLine();

        while (string1.length() < 50) {
            System.out.println("Строка должна содержать не менее 50 символов!");
            System.out.print("Введите первую строку: ");
            string1 = scanner.nextLine();
        }

        System.out.print("Введите вторую строку (не менее 50 символов): ");
        string2 = scanner.nextLine();

        while (string2.length() < 50) {
            System.out.println("Строка должна содержать не менее 50 символов!");
            System.out.print("Введите вторую строку: ");
            string2 = scanner.nextLine();
        }

        try {
            dbManager.saveStrings(string1, string2);
            System.out.println("Строки сохранены в базу данных!");
            System.out.println("Первая строка: " + string1);
            System.out.println("Вторая строка: " + string2);
        } catch (SQLException e) {
            System.out.println("Ошибка при сохранении строк: " + e.getMessage());
        }
    }

    private static void calculateLength() {
        if (string1.isEmpty() || string2.isEmpty()) {
            System.out.println("Сначала введите строки (пункт 3)!");
            return;
        }

        int length1 = string1.length();
        int length2 = string2.length();

        System.out.println("\n--- Длины строк ---");
        System.out.println("Длина первой строки: " + length1);
        System.out.println("Длина второй строки: " + length2);

        try {
            dbManager.saveLengths(length1, length2);
            System.out.println("Результаты сохранены в базу данных!");
        } catch (SQLException e) {
            System.out.println("Ошибка при сохранении длин: " + e.getMessage());
        }
    }

    private static void concatenateStrings() {
        if (string1.isEmpty() || string2.isEmpty()) {
            System.out.println("Сначала введите строки (пункт 3)!");
            return;
        }

        String concatenated = string1 + string2;

        System.out.println("\n--- Объединенная строка ---");
        System.out.println("Результат: " + concatenated);

        try {
            dbManager.saveConcatenation(concatenated);
            System.out.println("Результат сохранен в базу данных!");
        } catch (SQLException e) {
            System.out.println("Ошибка при сохранении объединенной строки: " + e.getMessage());
        }
    }

    private static void compareStrings() {
        if (string1.isEmpty() || string2.isEmpty()) {
            System.out.println("Сначала введите строки (пункт 3)!");
            return;
        }

        boolean areEqual = string1.equals(string2);
        int comparison = string1.compareTo(string2);

        System.out.println("\n--- Сравнение строк ---");
        System.out.println("Первая строка: " + string1);
        System.out.println("Вторая строка: " + string2);
        System.out.println("Строки " + (areEqual ? "равны" : "не равны"));

        if (comparison == 0) {
            System.out.println("Строки идентичны");
        } else if (comparison < 0) {
            System.out.println("Первая строка лексикографически меньше второй");
        } else {
            System.out.println("Первая строка лексикографически больше второй");
        }

        try {
            dbManager.saveComparison(areEqual, comparison);
            System.out.println("Результат сравнения сохранен в базу данных!");
        } catch (SQLException e) {
            System.out.println("Ошибка при сохранении сравнения: " + e.getMessage());
        }
    }

    private static void saveToExcel() {
        try {
            ExcelExporter.exportToExcel(dbManager.getConnection());
            System.out.println("Данные успешно экспортированы в Excel файл!");
        } catch (Exception e) {
            System.out.println("Ошибка при экспорте в Excel: " + e.getMessage());
        }
    }
}