package com.foodorder.util;

import java.util.Scanner;

/**
 * Robust terminal input helper designed to prevent exceptions and crash loops.
 * Validates types, ranges, strings, and confirmations gracefully.
 * Strips invisible UTF-8 BOM markers and handles EOF scenarios.
 */
public class InputValidator {

    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "0";
            }
            String line = scanner.nextLine();
            if (line != null) {
                line = line.replace("\uFEFF", "").trim();
                if (!line.isEmpty()) {
                    return line;
                }
            }
            System.out.println("  [!] Input cannot be empty. Please try again.");
        }
    }

    public String readString(String prompt, String defaultValue) {
        System.out.print(prompt + (defaultValue != null ? " [" + defaultValue + "]: " : ""));
        if (!scanner.hasNextLine()) {
            return defaultValue;
        }
        String line = scanner.nextLine();
        if (line == null) {
            return defaultValue;
        }
        line = line.replace("\uFEFF", "").trim();
        return line.isEmpty() ? defaultValue : line;
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return min;
            }
            String input = scanner.nextLine();
            try {
                int val = Integer.parseInt(input.replace("\uFEFF", "").trim());
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.printf("  [!] Please enter a whole number between %d and %d.\n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid number format. Please enter digits only.");
            }
        }
    }

    public double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return min;
            }
            String input = scanner.nextLine();
            try {
                double val = Double.parseDouble(input.replace("\uFEFF", "").trim());
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.printf("  [!] Please enter an amount between ₱%.2f and ₱%.2f.\n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid monetary format. Please enter a valid decimal number.");
            }
        }
    }

    public boolean readConfirmation(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            if (!scanner.hasNextLine()) {
                return false;
            }
            String input = scanner.nextLine();
            if (input != null) {
                String trimmed = input.replace("\uFEFF", "").trim().toLowerCase();
                if (trimmed.equals("y") || trimmed.equals("yes")) {
                    return true;
                }
                if (trimmed.equals("n") || trimmed.equals("no")) {
                    return false;
                }
            }
            System.out.println("  [!] Please respond with 'y' for Yes or 'n' for No.");
        }
    }

    public void pressEnterToContinue() {
        System.out.print("\n  >> Press ENTER to continue...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }
}
