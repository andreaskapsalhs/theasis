package tech.andreaskapsalis.theasis.controllers;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lombok.Getter;
import org.kordamp.ikonli.javafx.FontIcon;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Seat;
import tech.andreaskapsalis.theasis.data.Showing;

import java.util.*;

public class SeatMapController {
    @FXML private StackPane thumbBox;
    @FXML private ImageView thumbImage;
    @FXML private Label titleLabel;
    @FXML private Label genreChip;
    @FXML private Label dateLabel;
    @FXML private Label timeLabel;
    @FXML private Label venueLabel;
    @FXML private Label hallLabel;
    @FXML private Label durationLabel;
    @FXML private VBox seatRows;
    @FXML private HBox statusBox;
    @FXML private Label statusLabel;
    @FXML private Label countLabel;
    @FXML private Label ticketCountError;
    @FXML private Label criteriaLabel;
    @FXML private VBox suggestionList;
    @FXML private Label seatInfoHint;
    @FXML private VBox seatInfo;
    @FXML private FlowPane chipPane;
    @FXML private Label countWarning;
    @FXML private Label totalLabel;
    @FXML private Button continueBtn;

    @Getter private static final int MIN_TICKETS = 1;
    @Getter private static final int MAX_TICKETS = 4;
    @Getter private final IntegerProperty ticketCount = new SimpleIntegerProperty(1);

    private final Map<String, ToggleButton> seatButtons = new LinkedHashMap<>();
    private final Set<String> selectedSeats = new HashSet<>();

    @FXML
    private void initialize() {
        Showing showing = SessionState.getSelectedShowing();
        fillPerformanceSection(SessionState.getSelectedPerformance(), showing);
        collectSeats(showing);

        ticketCount.addListener((obs, oldVal, newVal) -> {
            countLabel.setText(String.valueOf(newVal.intValue()));
            Utils.hideNode(ticketCountError);
        });

        countLabel.setText(String.valueOf(ticketCount.get()));
    }

    private void collectSeats(Showing showing) {
        Cursor reservedCursor = loadReservedCursor();
        Set<String> reservedIds = new HashSet<>(showing.getReserved());

        for (Node node : seatRows.lookupAll(".seat")) {
            ToggleButton seat = (ToggleButton) node;
            String seatId = (String) seat.getUserData();
            seatButtons.put(seatId, seat);

            if (reservedIds.contains(seatId)) {
                if (!seat.getStyleClass().contains("reserved")) seat.getStyleClass().add("reserved");
                seat.setGraphic(new FontIcon("fas-times"));
            } else {
                seat.getStyleClass().remove("reserved");
                seat.setGraphic(null);
            }

            // custom cursor στο hover πάνω από κρατημένες θέσεις και hand στις ελεύθερες
            if (isBookable(seat)) seat.setCursor(Cursor.HAND);
            else if (reservedCursor != null) seat.setCursor(reservedCursor);
        }
    }

    // Custom cursor για τις reserved θέσεις
    private static Cursor loadReservedCursor() {
        var url = SeatMapController.class.getResource("/tech/andreaskapsalis/theasis/images/utils/cursor.png");
        if (url == null) return null;

        Image image = new Image(url.toExternalForm(), 32, 32, true, true);
        return new ImageCursor(image, 16, 16);
    }

    private boolean isBookable(ToggleButton seat) {
        return !seat.getStyleClass().contains("reserved");
    }

    // Στοιχεία παράστασης + thumbnail στο πάνω section
    private void fillPerformanceSection(Performance performance, Showing showing) {
        if (performance == null) return;

        titleLabel.setText(performance.getTitle());
        genreChip.setText(performance.getGenre());
        venueLabel.setText(performance.getVenue());
        hallLabel.setText(performance.getHall());
        durationLabel.setText(performance.getDuration());

        if (showing != null) {
            dateLabel.setText(showing.getDate());
            timeLabel.setText(showing.getTime());
        } else {
            Utils.hideNode(dateLabel);
            Utils.hideNode(timeLabel);
        }

        Image thumbnail = Utils.loadThumbnail(performance.getId());
        if (thumbnail != null) Utils.fitCover(thumbBox, thumbImage, thumbnail, 4);   // ίδιο radius με το .rounded (4)
    }

    @FXML
    private void onBack() {
        SceneManager.showScene("details");
    }

    @FXML
    private void onSeatClick(ActionEvent event) {
        ToggleButton seat = (ToggleButton) event.getSource();
        String seatId = (String) seat.getUserData();
        
        if (!isBookable(seat)) {
            seat.setSelected(false);
            return;
        }

        if (seat.isSelected()) {
            if (selectedSeats.size() >= ticketCount.get()) {
                seat.setSelected(false);
                Utils.showError(seat.getScene().getWindow(),
                        "Δεν γίνεται να επιλέξεις αυτή τη θέση!",
                        "Έχεις ήδη επιλέξει " + ticketCount.get() + " θέση/εις. Αφαίρεσε μία ή αύξησε τον αριθμό εισιτηρίων."
                );

                return;
            }
            selectedSeats.add(seatId);
        } else {
            selectedSeats.remove(seatId);
        }

        Utils.hideNode(ticketCountError);
    }

    @FXML
    private void onDecrease() {
        if (ticketCount.get() > MIN_TICKETS) {
            ticketCount.set(ticketCount.get() - 1);
        } else {
            showTicketCountError("Επίλεξε τουλάχιστον " + MIN_TICKETS + " εισιτήριο.");
        }
    }

    @FXML
    private void onIncrease() {
        if (ticketCount.get() < MAX_TICKETS) {
            ticketCount.set(ticketCount.get() + 1);
        } else {
            showTicketCountError("Μέγιστος αριθμός εισιτηρίων: " + MAX_TICKETS + ".");
        }
    }

    private void showTicketCountError(String message) {
        ticketCountError.setText(message);
        Utils.showNode(ticketCountError);
    }

    @FXML
    private void onChooseSuggestion(ActionEvent event) {

    }

    @FXML
    private void onContinue() {
    }
}
