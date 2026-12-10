package ma.argancoop.core.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public final class CurrencyUtils {

    private static final String DEVISE_PAR_DEFAUT = "MAD";
    private static final DecimalFormat MONNAIE_FORMAT;

    static {
        MONNAIE_FORMAT = new DecimalFormat("#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.FRANCE));
        MONNAIE_FORMAT.setRoundingMode(RoundingMode.HALF_UP);
    }

    private CurrencyUtils() {}

    public static String formatMonnaie(BigDecimal montant) {
        if (montant == null) return "0,00";
        return MONNAIE_FORMAT.format(montant.setScale(2, RoundingMode.HALF_UP));
    }

    public static String formatMonnaie(BigDecimal montant, String devise) {
        if (montant == null) return "0,00 " + (devise != null ? devise : DEVISE_PAR_DEFAUT);
        return MONNAIE_FORMAT.format(montant.setScale(2, RoundingMode.HALF_UP)) + " " + (devise != null ? devise : DEVISE_PAR_DEFAUT);
    }

    public static String formatMonnaieMAD(BigDecimal montant) {
        return formatMonnaie(montant, DEVISE_PAR_DEFAUT);
    }

    public static String formatNombre(Number value) {
        if (value == null) return "0";
        return NumberFormat.getNumberInstance(Locale.FRANCE).format(value);
    }

    public static String formatPourcentage(double value) {
        return String.format("%.1f%%", value * 100);
    }

    public static Optional<BigDecimal> parseBigDecimal(String input) {
        if (input == null || input.isBlank()) return Optional.empty();
        try {
            String normalized = input.trim().replace(",", ".");
            return Optional.of(new BigDecimal(normalized).setScale(2, RoundingMode.HALF_UP));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public static Optional<Integer> parseInteger(String input) {
        if (input == null || input.isBlank()) return Optional.empty();
        try {
            return Optional.of(Integer.parseInt(input.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal valueOf(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
