package tech.andreaskapsalis.theasis.app;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tech.andreaskapsalis.theasis.app.utils.Responsive;
import tech.andreaskapsalis.theasis.app.utils.SessionState;

/**
 * Στατική κλάση για να αλλάζουμε scenes.
 * Τα CSS μπαίνουν κατευθείαν στο root του κάθε FXML (common.css + το δικό του) για να φαίνονται ΚΑΙ στο SceneBuilder
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SceneManager {
    private static final String BASE_DIR = "/tech/andreaskapsalis/theasis/";
    private static Stage stage;

    @Getter
    private static String currentView;

    public static void initialize(Stage primaryStage) {
        stage = primaryStage;
    }

    private static Parent loadScene(String view) {
        try {
            URL fxml = SceneManager.class.getResource(BASE_DIR + "views/" + view + ".fxml");
            return FXMLLoader.load(fxml);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void showScene(String view) {
        // Τσέκαρεις εάν είναι authenticated πάντα
        if (!view.equals("login") && !SessionState.isLoggedIn()) view = "login";

        Parent root = loadScene(view);
        currentView = view;
        if (stage.getScene() == null) {
            Scene scene = new Scene(root);
            Responsive.install(scene);
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }
    }
}
