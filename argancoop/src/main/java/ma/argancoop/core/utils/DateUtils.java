package ma.argancoop.core.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public final class DateUtils {

    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DATE_TIME_FORMAT_SECONDS = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter NUMERIC_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private DateUtils() {}

    public static String formatDateTime(LocalDateTime dt) {
        return dt == null ? "" : dt.format(DATE_TIME_FORMAT);
    }

    public static String formatDateTimeSeconds(LocalDateTime dt) {
        return dt == null ? "" : dt.format(DATE_TIME_FORMAT_SECONDS);
    }

    public static String formatDate(LocalDate dt) {
        return dt == null ? "" : dt.format(DATE_FORMAT);
    }

    public static String formatNumericDate(LocalDateTime dt) {
        return dt == null ? "" : dt.format(NUMERIC_DATE_FORMAT);
    }

    public static Optional<LocalDate> parseDate(String input) {
        try {
            return Optional.of(LocalDate.parse(input, DATE_FORMAT));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    public static Optional<LocalDateTime> parseDateTime(String input) {
        try {
            return Optional.of(LocalDateTime.parse(input, DATE_TIME_FORMAT));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    public static LocalDate today() {
        return LocalDate.now();
    }
}
