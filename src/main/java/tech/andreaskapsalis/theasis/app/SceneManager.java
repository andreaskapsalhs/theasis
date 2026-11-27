package tech.andreaskapsalis.theasis.app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Objects;

/**
 * Στατική κλάση για να αλλάζουμε scenes.
 * Τα CSS μπαίνουν κατευθείαν στο root του κάθε FXML (common.css + το δικό του) για να φαίνονται ΚΑΙ στο SceneBuilder
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SceneManager {
    private static final String BASE_DIR = "/tech/andreaskapsalis/theasis/";
    private static Stage stage;

    public static void initialize(Stage primaryStage) {
        stage = primaryStage;
    }

    private static Parent loadScene(String view) {
        try {
            URL fxml = Objects.requireNonNull(
                    SceneManager.class.getResource(BASE_DIR + "views/" + view + ".fxml"),
                    view
            );

            return FXMLLoader.load(fxml);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void showScene(String view) {
        // Τσέκαρεις εάν είναι authenticated πάντα
        if (!view.equals("login") && !SessionState.isLoggedIn()) view = "login";

        Parent root = loadScene(view);
        if (stage.getScene() == null) stage.setScene(new Scene(root));
        else stage.getScene().setRoot(root);
    }
}
