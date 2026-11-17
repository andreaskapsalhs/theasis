package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CheckoutController {
    @FXML private HBox errorSummary;
    @FXML private Label errorSummaryLabel;
    @FXML private TextField nameField;
    @FXML private Label nameError;
    @FXML private TextField emailField;
    @FXML private Label emailError;
    @FXML private TextField phoneField;
    @FXML private Label phoneError;
    @FXML private ToggleGroup paymentGroup;
    @FXML private RadioButton cardRadio;
    @FXML private GridPane cardFields;
    @FXML private TextField cardField;
    @FXML private Label cardError;
    @FXML private TextField expField;
    @FXML private Label expError;
    @FXML private TextField cvvField;
    @FXML private Label cvvError;
    @FXML private CheckBox termsBox;
    @FXML private Label termsError;
    @FXML private Label summaryTitle;
    @FXML private Label summaryDate;
    @FXML private Label summaryVenue;
    @FXML private VBox summarySeats;
    @FXML private Label totalLabel;

    @FXML
    private void initialize() {
    }

    @FXML
    private void onBack() {
    }

    @FXML
    private void onShowTerms() {
    }

    @FXML
    private void onConfirm() {
    }
}
