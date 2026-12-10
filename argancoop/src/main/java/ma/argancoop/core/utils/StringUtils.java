package ma.argancoop.core.utils;

public final class StringUtils {

    private StringUtils() {}

    public static String capitalize(String input) {
        if (input == null || input.isBlank()) return input;
        return input.substring(0, 1).toUpperCase() + input.substring(1).toLowerCase();
    }

    public static String capitalizeWords(String input) {
        if (input == null || input.isBlank()) return input;
        String[] words = input.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(capitalize(word));
        }
        return sb.toString();
    }

    public static String truncate(String input, int maxLength) {
        if (input == null) return null;
        if (input.length() <= maxLength) return input;
        return input.substring(0, maxLength - 3) + "...";
    }

    public static String clean(String input) {
        return input == null ? "" : input.trim();
    }

    public static boolean equalsIgnoreCase(String a, String b) {
        return a == null ? b == null : a.equalsIgnoreCase(b);
    }

    public static boolean isNumeric(String input) {
        if (input == null || input.isBlank()) return false;
        return input.trim().matches("-?\\d+(\\.\\d+)?");
    }

    public static String generateReference(String prefix, long number) {
        return prefix + String.format("%04d", number);
    }

    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) return email;
        String[] parts = email.split("@");
        if (parts[0].length() <= 2) return email;
        return parts[0].charAt(0) + "***@" + parts[1];
    }
}
