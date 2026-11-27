package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Showing;
import tech.andreaskapsalis.theasis.data.Zone;

import java.util.List;

public class DetailsController {
    @FXML
    private StackPane posterBox;
    @FXML
    private ImageView posterImage;
    @FXML
    private Label genreChip;
    @FXML
    private Label titleLabel;
    @FXML
    private Label venueLabel;
    @FXML
    private Label durationLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private ToggleGroup showingGroup;
    @FXML
    private GridPane showingGrid;
    @FXML
    private Label showingError;
    @FXML
    private VBox zoneTable;
    @FXML
    private Button continueBtn;

    private static final int TOTAL_SEATS = Data.getSeats().size();
    private Performance selectedPerformance;

    @FXML
    private void initialize() {
        selectedPerformance = SessionState.getSelectedPerformance();

        Image thumbnail = Utils.loadThumbnail(SessionState.getSelectedPerformance().getId());
        if (thumbnail != null) setPosterImage(posterBox, posterImage, thumbnail);
        titleLabel.setText(selectedPerformance.getTitle());
        venueLabel.setText(selectedPerformance.getVenue());
        durationLabel.setText(selectedPerformance.getDuration());
        descriptionLabel.setText(selectedPerformance.getDescription());
        genreChip.setText(selectedPerformance.getGenre());

        fillZoneTable(selectedPerformance);
        fillShowingsTable(selectedPerformance);

        showingGroup.selectedToggleProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) {   // το ίδιο κουμπί πατήθηκε ξανά (αποεπιλογή)
                SessionState.setSelectedShowing(null);
                return;
            }
            String id = (String) newV.getUserData();
            for (Showing s : selectedPerformance.getShowings()) {
                if (s.getId().equals(id)) {
                    SessionState.setSelectedShowing(s);
                    break;
                }
            }
        });

        continueBtn.disableProperty().bind(
                showingGroup.selectedToggleProperty().isNull()
        );
    }

    private void fillShowingsTable(Performance performance) {
        // αφαιρούμε τις placeholder γραμμές του FXML (τα columnConstraints μένουν)
        showingGrid.getChildren().clear();

        List<Showing> showings = performance.getShowings();
        for (int i = 0; i < showings.size(); i++) {
            Showing showing = showings.get(i);

            Label date = new Label(showing.getDate());
            date.getStyleClass().add("showing-date");
            Label time = new Label(showing.getTime());
            time.getStyleClass().add("showing-time");

            int free = TOTAL_SEATS - showing.getReserved().size();
            Label freeLabel = new Label(free + "/" + TOTAL_SEATS + " διαθέσιμες");
            freeLabel.getStyleClass().add("showing-free");
            if (free <= TOTAL_SEATS / 4) {
                freeLabel.getStyleClass().add("low");
                freeLabel.setGraphic(new FontIcon("fas-exclamation-circle"));
            }

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox content = new HBox(new VBox(date, time), spacer, freeLabel);
            content.getStyleClass().add("showing-content");

            ToggleButton button = new ToggleButton();
            button.getStyleClass().add("showing");
            button.setToggleGroup(showingGroup);
            button.setUserData(showing.getId());
            button.setGraphic(content);
            // -32 λόγω του padding του κουμπιού (16 αριστερά και 16 δεξιά)
            button.widthProperty().addListener((obs, oldW, newW) -> content.setPrefWidth(newW.doubleValue() - 32));

            showingGrid.add(button, i % 2, i / 2);   // 2 στήλες
        }
    }

    private void fillZoneTable(Performance performance) {
        zoneTable.getChildren().clear();

        List<Zone> zones = Data.getZones();
        for (int i = 0; i < zones.size(); i++) {
            Zone zone = zones.get(i);
            Integer price = performance.getPrices().get(zone.getId());

            Label name = new Label(zone.getName());
            name.getStyleClass().add("zone-name");
            Label rows = new Label(" - σειρές " + zone.getRows());
            rows.getStyleClass().add("zone-rows");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Label priceLabel = new Label("€" + price);
            priceLabel.getStyleClass().add("zone-price");

            HBox row = new HBox(name, rows, spacer, priceLabel);
            row.getStyleClass().addAll("zone-row", "row-divider");
            if (i == zones.size() - 1) row.getStyleClass().add("last");
            zoneTable.getChildren().add(row);
        }
    }

    private static void setPosterImage(StackPane box, ImageView view, Image image) {
        view.setEffect(new InnerShadow(BlurType.GAUSSIAN, Color.rgb(0, 0, 0, 0.45), 24, 0, 0, 0));
        Utils.fitCover(box, view, image, 8);               // ίδιο radius με το .rounded-lg (8)
    }

    @FXML
    private void onBack() {
        SceneManager.showScene("homepage");
    }

    @FXML
    private void onContinue() {
        // άλλαξε το logic flow σε binded continue button (δες στο initialize)
        //        if (showingGroup.getSelectedToggle() == null) {
        //            Utils.showError(titleLabel.getScene().getWindow(),
        //                    "Δεν έχει επιλεχθεί ημερομηνία και ώρα!",
        //                    "Επίλεξε μια ημερομηνία και ώρα για να συνεχίσεις.");
        //            return;
        //        }
        SceneManager.showScene("seatmap");
    }
}
