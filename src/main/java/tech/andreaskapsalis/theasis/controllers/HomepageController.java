package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class HomepageController {
    @FXML private ComboBox<String> genreBox;
    @FXML private Slider priceSlider;
    @FXML private Label priceLabel;
    @FXML private Label greetingLabel;
    @FXML private Label criteriaLabel;
    @FXML private VBox emptyState;
    @FXML private GridPane featuredCard;
    @FXML private Label featuredTitle;
    @FXML private Label featuredMeta;
    @FXML private Label featuredDescription;
    @FXML private Label featuredPrice;
    @FXML private GridPane showGrid;

    @FXML
    private void initialize() {
    }

    @FXML
    private void onClearFilters() {
    }

    @FXML
    private void onOpenPerformance(MouseEvent event) {
    }
}
