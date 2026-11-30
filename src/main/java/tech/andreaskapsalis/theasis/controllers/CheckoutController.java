package tech.andreaskapsalis.theasis.controllers;

import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextFlow;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.utils.Config;
import tech.andreaskapsalis.theasis.app.utils.FormValidation;
import tech.andreaskapsalis.theasis.app.utils.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Seat;
import tech.andreaskapsalis.theasis.data.Showing;
import tech.andreaskapsalis.theasis.data.User;

public class CheckoutController {
    private static final String NAME_ERROR_MESSAGE = "Γράψε όνομα και επώνυμο.";
    private static final String EMAIL_ERROR_MESSAGE = "Μη-έγκυρη διεύθυνση email.";
    private static final String PHONE_ERROR_MESSAGE = "Μη-έγκυρος αριθμός τηλεφώνου.";
    private static final String CARD_ERROR_MESSAGE = "Η κάρτα έχει 16 ψηφία.";
    private static final String EXPIRY_FORMAT_ERROR_MESSAGE = "Μορφή ΜΜ/ΕΕ.";
    private static final String EXPIRED_CARD_ERROR_MESSAGE = "Η κάρτα έχει λήξει.";
    private static final String CVV_ERROR_MESSAGE = "3 ψηφία.";

    @FXML
    private TextField nameField;

    @FXML
    private Label nameError;

    @FXML
    private TextField emailField;

    @FXML
    private Label emailError;

    @FXML
    private TextField phoneField;

    @FXML
    private Label phoneError;

    @FXML
    private ToggleGroup paymentGroup;

    @FXML
    private RadioButton cardRadio;

    @FXML
    private GridPane cardFields;

    @FXML
    private TextField cardField;

    @FXML
    private Label cardError;

    @FXML
    private TextField expField;

    @FXML
    private Label expError;

    @FXML
    private TextField cvvField;

    @FXML
    private Label cvvError;

    @FXML
    private CheckBox termsBox;

    @FXML
    private Label termsError;

    @FXML
    private TextFlow termsText;

    @FXML
    private StackPane thumbBox;

    @FXML
    private ImageView thumbImage;

    @FXML
    private Label summaryTitle;

    @FXML
    private Label summaryDate;

    @FXML
    private Label summaryVenue;

    @FXML
    private VBox summarySeats;

    @FXML
    private Label totalLabel;

    @FXML
    private Button confirmButton;

    @FXML
    private void initialize() {
        User user = SessionState.getCurrentUser();
        Performance performance = SessionState.getSelectedPerformance();
        Showing showing = SessionState.getSelectedShowing();

        nameField.setText(user.getName());
        emailField.setText(user.getEmail());
        if (Config.getLastUserPhone() != null) phoneField.setText(Config.getLastUserPhone());

        summaryTitle.setText(performance.getTitle());
        summaryDate.setText(showing.getDate() + " " + showing.getTime());
        summaryVenue.setText(performance.getVenue());
        renderSummarySeats();
        totalLabel.setText("€" + performance.getTotalTicketsPrice(SessionState.getSelectedSeats()));

        Utils.fitCover(thumbBox, thumbImage, Utils.loadThumbnail(performance.getId()), 4);

        paymentGroup.selectedToggleProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) return;

            String newText = ((RadioButton) newV).getText();
            String oldText = ((RadioButton) oldV).getText();

            if (newText.equalsIgnoreCase("paypal") || newText.equalsIgnoreCase("πληρωμή στο ταμείο"))
                Utils.hideNode(cardFields);
            else if (newText.equalsIgnoreCase("κάρτα") && !oldText.equalsIgnoreCase("κάρτα"))
                Utils.showNode(cardFields);
        });

        // η phoneField δέχεται μόνο ψηφία και έως 10
        FormValidation.restrictInput(phoneField, "\\d{0,10}");
        FormValidation.restrictInput(cardField, "\\d{0,16}");
        FormValidation.formatExpiryInput(expField);
        FormValidation.restrictInput(cvvField, "\\d{0,3}");

        FormValidation.attachValidation(nameField, nameError, FormValidation::validateName, NAME_ERROR_MESSAGE);
        FormValidation.attachValidation(emailField, emailError, FormValidation::validateEmail, EMAIL_ERROR_MESSAGE);
        FormValidation.attachValidation(
                phoneField, phoneError, FormValidation::validatePhoneNumber, PHONE_ERROR_MESSAGE);
        FormValidation.attachValidation(cardField, cardError, FormValidation::validateCardNumber, CARD_ERROR_MESSAGE);
        FormValidation.attachValidation(
                expField,
                expError,
                FormValidation::validateExpiryDate,
                value -> FormValidation.validateExpiryFormat(value)
                        ? EXPIRED_CARD_ERROR_MESSAGE
                        : EXPIRY_FORMAT_ERROR_MESSAGE);
        FormValidation.attachValidation(cvvField, cvvError, FormValidation::validateCvv, CVV_ERROR_MESSAGE);

        termsBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> validateTerms());
        // κλικ στο κείμενο αλλάζει το checkbox (όπως ένα label), εκτός αν πατήθηκε κάποιο από τα links
        termsText.setOnMouseClicked(e -> {
            if (!isInsideHyperlink((Node) e.getTarget())) termsBox.setSelected(!termsBox.isSelected());
        });

        confirmButton
                .disableProperty()
                .bind(Bindings.createBooleanBinding(
                        () -> !isFormValid(),
                        nameField.textProperty(),
                        emailField.textProperty(),
                        phoneField.textProperty(),
                        cardField.textProperty(),
                        expField.textProperty(),
                        cvvField.textProperty(),
                        cardRadio.selectedProperty(),
                        termsBox.selectedProperty()));
    }

    private void renderSummarySeats() {
        Performance performance = SessionState.getSelectedPerformance();
        List<Seat> seats = SessionState.getSelectedSeats();

        summarySeats.getChildren().clear();
        for (Seat seat : seats) {
            Label seatLabel = new Label("Θέση " + seat.getId());

            Label zoneLabel = new Label(" - " + Data.getZoneName(seat.getZone()));
            zoneLabel.getStyleClass().addAll("meta", "subtle");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label priceLabel = new Label("€" + performance.getPrices().get(seat.getZone()));
            priceLabel.getStyleClass().add("num");

            HBox line = new HBox(seatLabel, zoneLabel, spacer, priceLabel);
            line.getStyleClass().addAll("summary-line", "row-divider");
            summarySeats.getChildren().add(line);
        }

        if (!seats.isEmpty())
            summarySeats.getChildren().get(seats.size() - 1).getStyleClass().add("last");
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

    private boolean isInsideHyperlink(Node node) {
        for (Node n = node; n != null && n != termsText; n = n.getParent()) {
            if (n instanceof Hyperlink) return true;
        }
        return false;
    }

    private void validateTerms() {
        if (termsBox.isSelected()) Utils.hideNode(termsError);
        else Utils.showNode(termsError);
    }

    @FXML
    private void onBack() {
        SceneManager.showScene("seatmap");
    }

    @FXML
    private void onConfirm() {
        SessionState.getSelectedShowing().reserve(SessionState.getSelectedSeats());
        SessionState.setBookingEmail(emailField.getText());
        Config.setLastUserPhone(phoneField.getText());

        SceneManager.showScene("confirmation");
    }
}
