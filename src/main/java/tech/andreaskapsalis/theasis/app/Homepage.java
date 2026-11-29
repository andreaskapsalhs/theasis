package tech.andreaskapsalis.theasis.app;

import javafx.scene.image.Image;
import javafx.stage.Stage;
import tech.andreaskapsalis.theasis.app.utils.Config;
import tech.andreaskapsalis.theasis.app.utils.SessionState;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.User;

public class Homepage extends javafx.application.Application {
    private static final String ICON = "/tech/andreaskapsalis/theasis/images/utils/icon.png";

    @Override
    public void start(Stage stage) {
        SceneManager.initialize(stage);

        stage.setTitle("Theasis");
        stage.getIcons().add(new Image(Homepage.class.getResourceAsStream(ICON)));
        stage.setMinWidth(1200);
        stage.setMinHeight(760);
        stage.setMaximized(true);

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
