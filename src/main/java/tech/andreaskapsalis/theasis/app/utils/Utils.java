package tech.andreaskapsalis.theasis.app.utils;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Utils {
    public static final Pattern VALID_EMAIL_ADDRESS_REGEX = Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$", Pattern.CASE_INSENSITIVE);
    private static final String THUMBS_DIR = "/tech/andreaskapsalis/theasis/images/thumbnails/";
    private static final Duration ERROR_DURATION = Duration.seconds(5);
    private static final String HIDE_TIMER_KEY = "hideTimer";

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

    /**
     * Popup για errors με το στυλ της εφαρμογής (εικονίδιο, τίτλος, μήνυμα και κουμπί).
     * Κλείνει με το κουμπί enter ή escape.
     */
    public static void showError(Window owner, String title, String message) {
        Stage stage = new Stage(StageStyle.TRANSPARENT);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(owner);

        // Το error icon
        FontIcon icon = new FontIcon("fas-exclamation");
        icon.setIconSize(20);
        icon.getStyleClass().add("popup-icon");
        StackPane badge = new StackPane(icon);
        badge.getStyleClass().add("popup-badge");

        // Το popup title
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().addAll("h2", "popup-title");
        titleLabel.setMinWidth(Region.USE_PREF_SIZE);
        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().addAll("body", "popup-message");
        messageLabel.setWrapText(true);
        messageLabel.setPrefWidth(0);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        VBox text = new VBox(8, titleLabel, messageLabel);
        HBox.setHgrow(text, Priority.ALWAYS);

        HBox top = new HBox(16, badge, text);
        top.setAlignment(Pos.TOP_LEFT);

        Button ok = new Button("Εντάξει");
        ok.getStyleClass().addAll("btn", "btn-primary", "popup-button");
        ok.setDefaultButton(true);
        ok.setOnAction(e -> stage.close());
        HBox actions = new HBox(ok);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(24, top, actions);
        card.getStyleClass().add("popup-card");

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(Utils.class
                .getResource("/tech/andreaskapsalis/theasis/styles/common.css").toExternalForm());
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) stage.close();
        });
        stage.setScene(scene);

        stage.setOnShown(e -> {
            stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
            stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
        });

        // blur στο πίσω screen όσο είναι ανοιχτό το popup (επαναφέρεται όταν κλείσει)
        Node backdrop = owner != null && owner.getScene() != null ? owner.getScene().getRoot() : null;
        Effect previousEffect = backdrop != null ? backdrop.getEffect() : null;
        if (backdrop != null) backdrop.setEffect(new GaussianBlur(25));
        stage.setOnHidden(e -> {
            if (backdrop != null) backdrop.setEffect(previousEffect);
        });

        stage.showAndWait();
    }

    public static void showNode(Node node) {
        node.setVisible(true);
        node.setManaged(true);
    }

    public static void hideNode(Node node) {
        node.setVisible(false);
        node.setManaged(false);
    }

    /**
     * Εμφανίζει ένα node (για τώρα μόνο κάποια σχετικά με errors) που κρύβεται μόνο του μετά από 5 δευτερόλεπτα.
     */
    public static void showTemporaryErrorNode(Node node) {
        PauseTransition timer = (PauseTransition) node.getProperties().get(HIDE_TIMER_KEY);
        if (timer == null) {
            timer = new PauseTransition(ERROR_DURATION);
            timer.setOnFinished(e -> hideNode(node));
            node.getProperties().put(HIDE_TIMER_KEY, timer);
        }
        showNode(node);
        timer.playFromStart();
    }

}
