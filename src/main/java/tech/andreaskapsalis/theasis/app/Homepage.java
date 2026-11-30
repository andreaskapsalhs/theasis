package tech.andreaskapsalis.theasis.app;

import javafx.scene.image.Image;
import javafx.stage.Stage;
import tech.andreaskapsalis.theasis.app.utils.Config;
import tech.andreaskapsalis.theasis.app.utils.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.User;

public class Homepage extends javafx.application.Application {
    private static final String ICON = "/tech/andreaskapsalis/theasis/images/utils/icon.png";

    @Override
    public void start(Stage stage) {
        SceneManager.initialize(stage);

        stage.setTitle("Theasis");
        stage.getIcons().add(new Image(Homepage.class.getResourceAsStream(ICON)));
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setMaximized(true);

        // Επιβεβαίωση στο κλείσιμο μόνο αν υπάρχουν επιλεγμένες θέσεις που θα χαθούν
        stage.setOnCloseRequest(e -> {
            // Χωρίς scene δεν υπάρχει πού να εμφανιστεί το popup (και δεν έχει επιλεχθεί τίποτα ακόμα)
            if (stage.getScene() == null || !SessionState.hasSelectedSeats()) return;
            boolean confirmed = Utils.showConfirm(
                    stage,
                    "Κλείσιμο εφαρμογής",
                    "Οι θέσεις που έχεις επιλέξει θα χαθούν. Είσαι σίγουρος;",
                    "Κλείσιμο",
                    "Γύρισε πίσω");
            if (!confirmed) e.consume();
        });

        String lastUserEmail = Config.getLastUserEmail();
        User user = null;

        if (lastUserEmail != null) {
            user = Data.getUsers().stream()
                    .filter(u -> u.getEmail().equalsIgnoreCase(lastUserEmail))
                    .findFirst()
                    .orElse(null);
        }

        if (user != null) {
            SessionState.login(user);
            SceneManager.showScene("homepage");
        } else {
            SceneManager.showScene("login");
        }

        stage.show();
    }
}
