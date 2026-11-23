package tech.andreaskapsalis.theasis.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.Utils;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Showing;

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
    @FXML private Label criteriaLabel;
    @FXML private VBox suggestionList;
    @FXML private Label seatInfoHint;
    @FXML private VBox seatInfo;
    @FXML private FlowPane chipPane;
    @FXML private Label countWarning;
    @FXML private Label totalLabel;
    @FXML private Button continueBtn;

    @FXML
    private void initialize() {
        fillPerformanceSection(SessionState.getSelectedPerformance(), SessionState.getSelectedShowing());
    }

    // Στοιχεία παράστασης + thumbnail στο πάνω band (αν λείπει η επιλογή μένουν τα placeholders του FXML)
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
    }

    @FXML
    private void onDecrease() {
    }

    @FXML
    private void onIncrease() {
    }

    @FXML
    private void onChooseSuggestion(ActionEvent event) {
    }

    @FXML
    private void onContinue() {
    }
}
