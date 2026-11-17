package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class DetailsController {
    @FXML private Label genreChip;
    @FXML private Label titleLabel;
    @FXML private Label venueLabel;
    @FXML private Label durationLabel;
    @FXML private Label descriptionLabel;
    @FXML private ToggleGroup showingGroup;
    @FXML private GridPane showingGrid;
    @FXML private Label showingError;
    @FXML private VBox zoneTable;

    @FXML
    private void initialize() {
    }

    @FXML
    private void onBack() {
    }

    @FXML
    private void onSelectSeats() {
    }
}
