package tech.andreaskapsalis.theasis.app.utils;

import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FormValidation {
    /**
     * Regex για κωδικό με τους εξής κανόνες για το demo:
     * - τουλάχιστον 8 χαρακτήρες
     * - τουλάχιστον 1 lowercase
     * - τουλάχιστον 1 uppercase
     * - τουλάχιστον 1 αριθμός
     */
    private static final Pattern VALID_PASSWORD_REGEX = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$");

    private static final Pattern VALID_EMAIL_ADDRESS_REGEX = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern VALID_PHONE_REGEX = Pattern.compile("69\\d{8}");

    private static final Pattern VALID_EXPIRY_DATE_REGEX = Pattern.compile("(0[1-9]|1[0-2])/\\d{2}");

    private static final String ERROR_CLASS = "field-error";

    public static boolean validate(TextField field, Label error, Predicate<String> rule, String message) {
        boolean isValid = rule.test(field.getText().trim());

        field.getStyleClass().remove(ERROR_CLASS);

        if (isValid) {
            Utils.hideNode(error);
        } else {
            field.getStyleClass().add(ERROR_CLASS);
            error.setText(message);
            Utils.showNode(error);
        }

        return isValid;
    }

    public static void attachValidation(TextField field, Label error, Predicate<String> rule, String message) {
        field.textProperty().addListener((obs, oldText, newText) -> validate(field, error, rule, message));

        field.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            // Τα άδεια πεδία δεν τα τσεκάρουμε εδώ γιατί το error μετακινεί το layout και χάνεται το κλικ
            // (πχ στους demo λογαριασμούς). Αυτά τα πιάνει το submit
            if (!isFocused && !field.getText().isEmpty()) validate(field, error, rule, message);
        });
    }

    public static void restrictInput(TextField field, String allowedRegex) {
        field.setTextFormatter(
                new TextFormatter<>(change -> change.getControlNewText().matches(allowedRegex) ? change : null));
    }

    public static boolean validateName(String name) {
        return name.split("\\s+").length >= 2;
    }

    public static boolean validateCardNumber(String cardNumber) {
        return cardNumber.length() == 16;
    }

    public static boolean validateExpiryDate(String expiryDate) {
        Matcher matcher = VALID_EXPIRY_DATE_REGEX.matcher(expiryDate);
        return matcher.matches();
    }

    public static boolean validateCvv(String cvv) {
        return cvv.length() == 3;
    }

    public static boolean validateEmail(String emailStr) {
        Matcher matcher = VALID_EMAIL_ADDRESS_REGEX.matcher(emailStr);
        return matcher.matches();
    }

    public static boolean validatePassword(String passStr) {
        Matcher matcher = VALID_PASSWORD_REGEX.matcher(passStr);
        return matcher.matches();
    }

    public static boolean validatePhoneNumber(String phoneNumber) {
        Matcher matcher = VALID_PHONE_REGEX.matcher(phoneNumber);
        return matcher.matches();
    }
}
