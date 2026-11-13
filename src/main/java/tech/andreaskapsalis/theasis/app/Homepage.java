package tech.andreaskapsalis.theasis.app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class Homepage extends javafx.application.Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Homepage.class.getResource("/tech/andreaskapsalis/theasis/views/homepage.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(
                Objects.requireNonNull(Homepage.class.getResource("/tech/andreaskapsalis/theasis/styles/homepage.css")).toExternalForm()
        );

        stage.setTitle("Theasis");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}
