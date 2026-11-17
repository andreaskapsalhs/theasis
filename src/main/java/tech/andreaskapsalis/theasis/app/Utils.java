package tech.andreaskapsalis.theasis.app;

import javafx.scene.Node;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Utils {
    public static final Pattern VALID_EMAIL_ADDRESS_REGEX = Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$", Pattern.CASE_INSENSITIVE);
    /*
        Regex για κωδικό με τους εξής κανόνες για το demo:
        - τουλάχιστον 8 χαρακτήρες
        - τουλάχιστον 1 lowercase
        - τουλάχιστον 1 uppercase
        - τουλάχιστον 1 αριθμός
     */
    private static final Pattern VALID_PASSWORD_REGEX = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$");

    public static boolean validateEmail(String emailStr) {
        Matcher matcher = VALID_EMAIL_ADDRESS_REGEX.matcher(emailStr);
        return matcher.matches();
    }

    public static boolean validatePassword(String passStr) {
        Matcher matcher = VALID_PASSWORD_REGEX.matcher(passStr);
        return matcher.matches();
    }

    public static void showNode(Node node) {
        node.setVisible(true);
        node.setManaged(true);
    }

    public static void hideNode(Node node) {
        node.setVisible(false);
        node.setManaged(false);
    }

}
