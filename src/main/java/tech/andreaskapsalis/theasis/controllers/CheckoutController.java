package tech.andreaskapsalis.theasis.controllers;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.utils.FormValidation;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.User;

public class CheckoutController {
    private static final String NAME_ERROR_MESSAGE = "Γράψε όνομα και επώνυμο.";
    private static final String EMAIL_ERROR_MESSAGE = "Μη-έγκυρη διεύθυνση email.";
    private static final String PHONE_ERROR_MESSAGE = "Μη-έγκυρος αριθμός τηλεφώνου.";
    private static final String CARD_ERROR_MESSAGE = "Η κάρτα έχει 16 ψηφία.";
    private static final String EXPIRY_ERROR_MESSAGE = "Μορφή ΜΜ/ΕΕ.";
    private static final String CVV_ERROR_MESSAGE = "3 ψηφία.";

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
    @FXML private Button confirmButton;

    @FXML
    private void initialize() {
        User currentUser = SessionState.getCurrentUser();

        nameField.setText(currentUser.getName());
        emailField.setText(currentUser.getEmail());
        if(currentUser.getPhone() != null) phoneField.setText(currentUser.getPhone());

        paymentGroup.selectedToggleProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) return;

            String newText = ((RadioButton) newV).getText();
            String oldText = ((RadioButton) oldV).getText();

            if(newText.equalsIgnoreCase("paypal") || newText.equalsIgnoreCase("πληρωμή στο ταμείο")) hideCardInputs();
            else if (newText.equalsIgnoreCase("κάρτα") && !oldText.equalsIgnoreCase("κάρτα")) showCardInputs();
        });

        // η phoneField δέχεται μόνο ψηφία και έως 10
        FormValidation.restrictInput(phoneField, "\\d{0,10}");
        FormValidation.restrictInput(cardField, "\\d{0,16}");
        FormValidation.restrictInput(expField, "\\d{0,2}|\\d{2}/\\d{0,2}");
        FormValidation.restrictInput(cvvField, "\\d{0,3}");

        FormValidation.attachValidation(nameField, nameError, FormValidation::validateName, NAME_ERROR_MESSAGE);
        FormValidation.attachValidation(emailField, emailError, FormValidation::validateEmail, EMAIL_ERROR_MESSAGE);
        FormValidation.attachValidation(phoneField, phoneError, FormValidation::validatePhoneNumber, PHONE_ERROR_MESSAGE);
        FormValidation.attachValidation(cardField, cardError, FormValidation::validateCardNumber, CARD_ERROR_MESSAGE);
        FormValidation.attachValidation(expField, expError, FormValidation::validateExpiryDate, EXPIRY_ERROR_MESSAGE);
        FormValidation.attachValidation(cvvField, cvvError, FormValidation::validateCvv, CVV_ERROR_MESSAGE);

        termsBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> validateTerms());

        confirmButton.disableProperty().bind(Bindings.createBooleanBinding(() -> !isFormValid(),
                nameField.textProperty(), emailField.textProperty(), phoneField.textProperty(),
                cardField.textProperty(), expField.textProperty(), cvvField.textProperty(),
                cardRadio.selectedProperty(), termsBox.selectedProperty()));
    }

    private boolean isFormValid() {
        boolean isCardValid = !cardRadio.isSelected()
                || FormValidation.validateCardNumber(cardField.getText().trim())
                && FormValidation.validateExpiryDate(expField.getText().trim())
                && FormValidation.validateCvv(cvvField.getText().trim());

        return FormValidation.validateName(nameField.getText().trim())
                && FormValidation.validateEmail(emailField.getText().trim())
                && FormValidation.validatePhoneNumber(phoneField.getText().trim())
                && isCardValid
                && termsBox.isSelected();
    }

    private void validateTerms() {
        if (termsBox.isSelected()) Utils.hideNode(termsError);
        else Utils.showNode(termsError);
    }

    private void showCardInputs() {
        Utils.showNode(cardFields);
    }

    private void hideCardInputs() {
        Utils.hideNode(cardFields);
    }

    @FXML
    private void onBack() {
        SceneManager.showScene("seatmap");
    }

    @FXML
    private void onShowTerms() {
    }

    @FXML
    private void onConfirm() {
        SceneManager.showScene("confirmation");
    }
}
