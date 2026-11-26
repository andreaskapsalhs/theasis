package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import tech.andreaskapsalis.theasis.app.SceneManager;

public class ConfirmationController {
    @FXML private Label codeLabel;
    @FXML private Label emailLabel;
    @FXML private GridPane ticketGrid;
    @FXML private Label summaryLabel;
    @FXML private Label totalLabel;

    @FXML
    private void initialize() {
    }

    @FXML
    private void onHome() {
        SceneManager.showScene("homepage");
    }
}
