package tech.andreaskapsalis.theasis.app;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import tech.andreaskapsalis.theasis.app.utils.SessionState;
import tech.andreaskapsalis.theasis.app.utils.UiScale;

/**
 * Στατική κλάση για να αλλάζουμε scenes.
 * Τα CSS μπαίνουν κατευθείαν στο root του κάθε FXML (common.css + το δικό του) για να φαίνονται ΚΑΙ στο SceneBuilder
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SceneManager {
    private static final String BASE_DIR = "/tech/andreaskapsalis/theasis/";
    private static Stage stage;
    private static final UiScale.ScaledRoot scaledRoot = new UiScale.ScaledRoot();

    public static void initialize(Stage primaryStage) {
        stage = primaryStage;
        UiScale.scalePopups();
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

        // Το FXML μπαίνει μέσα στο ScaledRoot για να κλιμακώνεται ανάλογα με το μέγεθος του παραθύρου
        Parent root = loadScene(view);
        scaledRoot.setContent(root);
        if (stage.getScene() == null) stage.setScene(new Scene(scaledRoot));
    }
}
