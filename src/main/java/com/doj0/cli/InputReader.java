package com.doj0.cli;

import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Collectors;

public class InputReader {

    private final Scanner scanner;

    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

    public String readString(String prompt) {
        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            return null;
        }

        return scanner.nextLine().trim();
    }

    public String readRequiredString(String prompt) {
        while (true) {
            String value = readString(prompt);

            if (value == null) {
                return null;
            }

            if (!value.isBlank()) {
                return value;
            }

            System.out.println("Input cannot be blank.");
        }
    }

    public String readOptionalString(String prompt) {
        String value = readString(prompt);

        if (value == null || value.isBlank()) {
            return null;
        }

        return value;
    }

    public Integer readInt(String prompt) {
        while (true) {
            String value = readString(prompt);

            if (value == null) {
                return null;
            }

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    public Integer readMenuChoice(String prompt, int min, int max) {
        while (true) {
            Integer value = readInt(prompt);

            if (value == null) {
                return null;
            }

            if (value >= min && value <= max) {
                return value;
            }

            System.out.println(
                "Enter a number between " + min + " and " + max + "."
            );
        }
    }

    public Boolean readYesNo(String prompt) {
        while (true) {
            String value = readString(prompt);

            if (value == null) {
                return null;
            }

            if (value.equalsIgnoreCase("y")
                || value.equalsIgnoreCase("yes")) {
                return true;
            }

            if (value.equalsIgnoreCase("n")
                || value.equalsIgnoreCase("no")) {
                return false;
            }

            System.out.println("Enter y or n.");
        }
    }

    public Boolean readOptionalYesNo(String prompt) {
        while (true) {
            String value = readString(prompt);

            if (value == null || value.isBlank()) {
                return null;
            }

            if (value.equalsIgnoreCase("y")
                || value.equalsIgnoreCase("yes")) {
                return true;
            }

            if (value.equalsIgnoreCase("n")
                || value.equalsIgnoreCase("no")) {
                return false;
            }

            System.out.println("Enter y, n, or leave blank.");
        }
    }

    public <E extends Enum<E>> E readEnum(
        String prompt,
        Class<E> type
    ) {
        System.out.println(
            prompt + " (" + enumOptions(type) + ")"
        );

        while (true) {
            String value = readString("> ");

            if (value == null) {
                return null;
            }

            E constant = toEnum(value, type);

            if (constant != null) {
                return constant;
            }

            System.out.println(
                "Invalid option. Valid values: " + enumOptions(type)
            );
        }
    }

    public <E extends Enum<E>> E readOptionalEnum(
        String prompt,
        Class<E> type
    ) {
        while (true) {
            String value = readString(
                prompt + " (" + enumOptions(type)
                    + ", blank to keep): "
            );

            if (value == null || value.isBlank()) {
                return null;
            }

            E constant = toEnum(value, type);

            if (constant != null) {
                return constant;
            }

            System.out.println(
                "Invalid option. Valid values: " + enumOptions(type)
            );
        }
    }

    private <E extends Enum<E>> E toEnum(
        String value,
        Class<E> type
    ) {
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private <E extends Enum<E>> String enumOptions(Class<E> type) {
        return Arrays.stream(type.getEnumConstants())
            .map(Enum::name)
            .collect(Collectors.joining(", "));
    }
}
