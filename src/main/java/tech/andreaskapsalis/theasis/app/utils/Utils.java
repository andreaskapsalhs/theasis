package tech.andreaskapsalis.theasis.app.utils;

import java.util.concurrent.atomic.AtomicBoolean;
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
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.kordamp.ikonli.javafx.FontIcon;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Utils {
    private static final String THUMBS_DIR = "/tech/andreaskapsalis/theasis/images/thumbnails/";
    private static final Duration ERROR_DURATION = Duration.seconds(5);
    private static final String HIDE_TIMER_KEY = "hideTimer";
    private static final double POPUP_TEXT_MAX_WIDTH = 440;

    // Είναι στημένο να μην είναι null οπότε δεν χρειαζόμαστε null safety για το demo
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
            double scale = Math.max(w / iw, h / ih);
            double vw = w / scale;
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
        showPopup(owner, title, message, "Εντάξει", null);
    }

    /**
     * Popup επιβεβαίωσης με δύο κουμπιά. Επιστρέφει true μόνο αν πατηθεί το κουμπί επιβεβαίωσης.
     * (!) Το focus ξεκινάει στο κουμπί ακύρωσης, οπότε το enter, το space και το escape ακυρώνουν τη πράξη
     */
    public static boolean showConfirm(
            Window owner, String title, String message, String confirmText, String cancelText) {
        return showPopup(owner, title, message, confirmText, cancelText);
    }

    // Αν το cancelText είναι null βγαίνει μόνο το κουμπί επιβεβαίωσης (error popup)
    private static boolean showPopup(
            Window owner, String title, String message, String confirmText, String cancelText) {
        // γιατί τα lambdas θέλουν effectively final boolean
        AtomicBoolean confirmed = new AtomicBoolean(false);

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
        // Τα μικρά μηνύματα μένουν σε μία γραμμή, τα μεγάλα αναδιπλώνονται αντί να ανοίγουν πολύ το popup
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(POPUP_TEXT_MAX_WIDTH);
        VBox text = new VBox(8, titleLabel, messageLabel);
        HBox.setHgrow(text, Priority.ALWAYS);

        HBox top = new HBox(16, badge, text);
        top.setAlignment(Pos.TOP_LEFT);

        Button ok = new Button(confirmText);
        ok.getStyleClass().addAll("btn", "btn-primary", "popup-button");
        ok.setOnAction(e -> {
            confirmed.set(true);
            stage.close();
        });
        HBox actions = new HBox(12, ok);
        actions.setAlignment(Pos.CENTER_RIGHT);

        // Το κουμπί που παίρνει το focus όταν ανοίγει το popup.
        // Το focused κουμπί πατιέται με και με enter/space
        // πριν φτάσει το enter στο default button, οπότε πρέπει να είναι η ασφαλής επιλογή
        Button initialFocus = ok;

        if (cancelText == null) {
            ok.setDefaultButton(true);
        } else {
            // η έμφαση (primary) πάει στην ασφαλή επιλογή
            // ενώ η καταστροφική (π.χ. το logout) είναι outline κόκκινο ώστε να ξεχωρίζει χωρίς να τραβάει το μάτι
            // πρώτη
            ok.getStyleClass().setAll("button", "btn", "btn-secondary", "btn-danger", "popup-button");

            Button cancel = new Button(cancelText);
            cancel.getStyleClass().addAll("btn", "btn-primary", "popup-button");
            cancel.setDefaultButton(true);
            cancel.setOnAction(e -> stage.close());
            actions.getChildren().add(cancel);
            initialFocus = cancel;
        }
        Button focusOnShow = initialFocus;

        VBox card = new VBox(24, top, actions);
        card.getStyleClass().add("popup-card");

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets()
                .add(Utils.class
                        .getResource("/tech/andreaskapsalis/theasis/styles/common.css")
                        .toExternalForm());
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) stage.close();
        });
        stage.setScene(scene);

        stage.setOnShown(e -> {
            stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
            stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
            focusOnShow.requestFocus();
        });

        // blur στο από πίσω screen όσο είναι ανοιχτό το popup
        Node backdrop = owner.getScene().getRoot();
        Effect previousEffect = backdrop.getEffect();
        backdrop.setEffect(new GaussianBlur(25));
        stage.setOnHidden(e -> backdrop.setEffect(previousEffect));

        stage.showAndWait();
        return confirmed.get();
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
