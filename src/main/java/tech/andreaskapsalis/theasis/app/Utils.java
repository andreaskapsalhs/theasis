package tech.andreaskapsalis.theasis.app;

import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Utils {
    public static final Pattern VALID_EMAIL_ADDRESS_REGEX = Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$", Pattern.CASE_INSENSITIVE);
    private static final String THUMBS_DIR = "/tech/andreaskapsalis/theasis/images/thumbnails/";

    /**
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

    /**
     * Φορτώνει το thumbnail της παράστασης ή επιστρέφει null αν λείπει.
     */
    public static Image loadThumbnail(String performanceId) {
        return new Image(
                Utils.class.getResource(THUMBS_DIR + performanceId + ".png").toExternalForm());
    }

    // Βάζει την εικόνα στο box σαν "cover" (κόβεται απ'τις άκρες για να γεμίσει όλο το box)
    public static void fitCover(StackPane box, ImageView view, Image image, double radius) {
        view.setImage(image);

        Runnable fit = () -> {
            double w = box.getWidth();
            double h = box.getHeight();
            if (w <= 0 || h <= 0) return;
            Rectangle clip = new Rectangle(w, h);
            clip.setArcWidth(radius * 2);
            clip.setArcHeight(radius * 2);
            box.setClip(clip);
            double iw = image.getWidth();
            double ih = image.getHeight();
            double scale = Math.max(w / iw, h / ih);       // cover: να καλύπτει και τις δύο διαστάσεις
            double vw = w / scale;                          // ορατό τμήμα της εικόνας (σε pixel εικόνας)
            double vh = h / scale;
            view.setViewport(new Rectangle2D((iw - vw) / 2, (ih - vh) / 2, vw, vh));
            view.setFitWidth(w);
            view.setFitHeight(h);
        };

        box.widthProperty().addListener((obs, oldV, newV) -> fit.run());
        box.heightProperty().addListener((obs, oldV, newV) -> fit.run());
        fit.run();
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
