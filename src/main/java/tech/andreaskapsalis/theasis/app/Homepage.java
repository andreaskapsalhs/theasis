package tech.andreaskapsalis.theasis.app;

import javafx.stage.Stage;

public class Homepage extends javafx.application.Application {
    @Override
    public void start(Stage stage) {
        SceneManager.initialize(stage);
        SceneManager.showScene("login");

        stage.setTitle("Theasis");
        stage.setMinWidth(1200);
        stage.setMinHeight(760);
        stage.setMaximized(true);
        stage.show();
    }
}
