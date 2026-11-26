package tech.andreaskapsalis.theasis.controllers;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.utils.FormValidation;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Seat;
import tech.andreaskapsalis.theasis.data.Showing;
import tech.andreaskapsalis.theasis.data.User;
import tech.andreaskapsalis.theasis.data.Zone;

import java.util.List;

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
    @FXML private StackPane thumbBox;
    @FXML private ImageView thumbImage;
    @FXML private Label summaryTitle;
    @FXML private Label summaryDate;
    @FXML private Label summaryVenue;
    @FXML private VBox summarySeats;
    @FXML private Label totalLabel;
    @FXML private Button confirmButton;

    @FXML
    private void initialize() {
        User user = SessionState.getCurrentUser();
        Performance performance = SessionState.getSelectedPerformance();
        Showing showing = SessionState.getSelectedShowing();

        nameField.setText(user.getName());
        emailField.setText(user.getEmail());
        if(user.getPhone() != null) phoneField.setText(user.getPhone());

        summaryTitle.setText(performance.getTitle());
        summaryDate.setText(showing.getDate());
        summaryVenue.setText(performance.getVenue());
        renderSummarySeats();
        totalLabel.setText("€" + performance.getTotalTicketsPrice(SessionState.getSelectedSeatsBasket()));

        Image thumbnail = Utils.loadThumbnail(performance.getId());
        if (thumbnail != null) Utils.fitCover(thumbBox, thumbImage, thumbnail, 4);   // ίδιο radius με το .rounded (4)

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

    // μια γραμμή ανά επιλεγμένη θέση: "Θέση E2 · Ζώνη Γ ........ €9"
    private void renderSummarySeats() {
        Performance performance = SessionState.getSelectedPerformance();
        List<Seat> seats = SessionState.getSelectedSeatsBasket();

        summarySeats.getChildren().clear();   // φεύγουν οι placeholder γραμμές του FXML
        for (Seat seat : seats) {
            Label seatLabel = new Label("Θέση " + seat.getId());

            Label zoneLabel = new Label(" · " + zoneName(seat.getZone()));
            zoneLabel.getStyleClass().addAll("meta", "subtle");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);   // σπρώχνει την τιμή δεξιά

            Label priceLabel = new Label("€" + performance.getPrices().get(seat.getZone()));
            priceLabel.getStyleClass().add("mono");

            HBox line = new HBox(seatLabel, zoneLabel, spacer, priceLabel);
            line.getStyleClass().addAll("summary-line", "row-divider");
            summarySeats.getChildren().add(line);
        }

        // η τελευταία γραμμή δεν έχει διαχωριστικό
        if (!seats.isEmpty()) summarySeats.getChildren().get(seats.size() - 1).getStyleClass().add("last");
    }

    private static String zoneName(String zoneId) {
        return Data.getZones().stream()
                .filter(zone -> zone.getId().equals(zoneId))
                .map(Zone::getName)
                .findFirst().orElse(zoneId);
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
