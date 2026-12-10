package ma.argancoop.core.utils;

import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;

import java.math.BigDecimal;
import java.util.Optional;

public final class ValidationUtils {

    private ValidationUtils() {}

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    public static Optional<String> nonVide(TextInputControl field, String nomChamp) {
        String text = field.getText();
        if (isBlank(text)) {
            field.requestFocus();
            return Optional.of(nomChamp + " est obligatoire.");
        }
        return Optional.empty();
    }

    public static Optional<String> entierValide(TextInputControl field, String nomChamp) {
        Optional<String> empty = nonVide(field, nomChamp);
        if (empty.isPresent()) return empty;
        try {
            Integer.parseInt(field.getText().trim());
            return Optional.empty();
        } catch (NumberFormatException e) {
            field.requestFocus();
            return Optional.of(nomChamp + " doit être un nombre entier valide.");
        }
    }

    public static Optional<String> decimalValide(TextInputControl field, String nomChamp) {
        Optional<String> empty = nonVide(field, nomChamp);
        if (empty.isPresent()) return empty;
        try {
            String normalized = field.getText().trim().replace(",", ".");
            new BigDecimal(normalized);
            return Optional.empty();
        } catch (NumberFormatException e) {
            field.requestFocus();
            return Optional.of(nomChamp + " doit être un nombre décimal valide.");
        }
    }

    public static Optional<String> longueurMax(TextInputControl field, String nomChamp, int max) {
        if (field.getText() != null && field.getText().length() > max) {
            field.requestFocus();
            return Optional.of(nomChamp + " ne doit pas dépasser " + max + " caractères.");
        }
        return Optional.empty();
    }

    public static Optional<String> emailValide(TextField field, String nomChamp) {
        Optional<String> empty = nonVide(field, nomChamp);
        if (empty.isPresent()) return empty;
        String email = field.getText().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            field.requestFocus();
            return Optional.of(nomChamp + " doit être une adresse email valide.");
        }
        return Optional.empty();
    }

    public static Optional<String> telephoneValide(TextField field, String nomChamp) {
        Optional<String> empty = nonVide(field, nomChamp);
        if (empty.isPresent()) return empty;
        String tel = field.getText().trim();
        if (!tel.matches("^[0-9+\\s().-]{6,20}$")) {
            field.requestFocus();
            return Optional.of(nomChamp + " doit être un numéro de téléphone valide.");
        }
        return Optional.empty();
    }

    public static java.util.List<String> validerTout(java.util.List<Optional<String>> validations) {
        return validations.stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }
}
