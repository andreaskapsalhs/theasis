package tech.andreaskapsalis.theasis.controllers;

import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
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
import javafx.scene.shape.Rectangle;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Showing;
import tech.andreaskapsalis.theasis.data.Zone;

import java.io.InputStream;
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

    private static final String THUMBS_DIR = "/tech/andreaskapsalis/theasis/images/thumbnails/";
    private static final int TOTAL_SEATS = 36;
    private Performance selectedPerformance;

    @FXML
    private void initialize() {
        selectedPerformance = SessionState.getSelectedPerformance();

        Image thumbnail = loadThumbnail(SessionState.getSelectedPerformance().getId());
        if (thumbnail != null) setPosterImage(posterBox, posterImage, thumbnail);
        titleLabel.setText(selectedPerformance.getTitle());
        venueLabel.setText(selectedPerformance.getVenue());
        durationLabel.setText(selectedPerformance.getDuration());
        descriptionLabel.setText(selectedPerformance.getDescription());
        genreChip.setText(selectedPerformance.getGenre());

        fillZoneTable(selectedPerformance);
        fillShowingsTable(selectedPerformance);

        showingGroup.selectedToggleProperty().addListener((obs, oldV, newV) -> {
            String id = (String) newV.getUserData();
            for (Showing s : selectedPerformance.getShowings()) {
                if (s.getId().equals(id)) {
                    SessionState.setSelectedShowing(s);
                    break;
                }
            }
        });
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
            Label freeLabel = new Label(free + "/" + TOTAL_SEATS + " ελεύθερες");
            freeLabel.getStyleClass().add("showing-free");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox content = new HBox(new VBox(date, time), spacer, freeLabel);
            content.getStyleClass().add("showing-content");

            ToggleButton button = new ToggleButton();
            button.getStyleClass().add("showing");
            button.setToggleGroup(showingGroup);
            button.setUserData(showing.getId());
            button.setGraphic(content);
            // ίδιο με το prefWidth="${showing0.width - 26}" του FXML: το graphic γεμίζει το κουμπί
            content.prefWidthProperty().bind(button.widthProperty().subtract(26));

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
            Label rows = new Label(", σειρές " + zone.getRows());
            rows.getStyleClass().addAll("meta", "subtle");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Label priceLabel = new Label("€" + price);
            priceLabel.getStyleClass().add("price");

            HBox row = new HBox(name, rows, spacer, priceLabel);
            row.getStyleClass().addAll("zone-row", "row-divider");
            if (i == zones.size() - 1) row.getStyleClass().add("last");
            zoneTable.getChildren().add(row);
        }
    }

    private static Image loadThumbnail(String performanceId) {
        try (InputStream in = DetailsController.class.getResourceAsStream(THUMBS_DIR + performanceId + ".png")) {
            if (in == null) return null;
            Image image = new Image(in);
            return image.isError() ? null : image;
        } catch (Exception e) {
            return null;
        }
    }

    // Γεμίζει το poster με την εικόνα: κρατά την αναλογία και κάνει center-crop ώστε να καλύπτει όλο το χώρο
    private static void setPosterImage(StackPane box, ImageView view, Image image) {
        view.setImage(image);

        // Inner shadow και από τις τέσσερις πλευρές
        view.setEffect(new InnerShadow(BlurType.GAUSSIAN, Color.rgb(0, 0, 0, 0.45), 24, 0, 0, 0));

        Runnable fit = () -> {
            double w = box.getWidth();
            double h = box.getHeight();
            if (w <= 0 || h <= 0) return;
            Rectangle clip = new Rectangle(w, h);          // ίδιο radius με το .rounded-lg (8)
            clip.setArcWidth(16);
            clip.setArcHeight(16);
            box.setClip(clip);
            double iw = image.getWidth();
            double ih = image.getHeight();
            double scale = Math.max(w / iw, h / ih);       // cover: να καλύπτει και τις δύο διαστάσεις
            double vw = w / scale;                          // ορατό τμήμα της εικόνας (σε pixel εικόνας)
            double vh = h / scale;
            view.setViewport(new Rectangle2D((iw - vw) / 2, (ih - vh) / 2, vw, vh));
            view.setFitWidth(w);
            view.setFitHeight(h);
        };
        box.widthProperty().addListener((obs, oldV, newV) -> fit.run());
        box.heightProperty().addListener((obs, oldV, newV) -> fit.run());
        fit.run();
    }

    @FXML
    private void onBack() {
        SceneManager.showScene("homepage");
    }

    @FXML
    private void onContinue() {
        SceneManager.showScene("seatmap");
    }
}
