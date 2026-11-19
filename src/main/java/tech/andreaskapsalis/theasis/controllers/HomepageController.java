package tech.andreaskapsalis.theasis.controllers;

import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import org.kordamp.ikonli.javafx.FontIcon;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;

import java.io.InputStream;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;


public class HomepageController {
    private static final String THUMBS_DIR = "/tech/andreaskapsalis/theasis/images/thumbnails/";

    @FXML
    private ComboBox<String> genreBox;
    @FXML
    private Slider priceSlider;
    @FXML
    private Label priceLabel;
    @FXML
    private Label greetingLabel;
    @FXML
    private VBox emptyState;
    @FXML
    private GridPane featuredCard;
    @FXML
    private StackPane featuredPoster;
    @FXML
    private Label featuredTitle;
    @FXML
    private Label featuredMeta;
    @FXML
    private Label featuredDescription;
    @FXML
    private Label featuredPrice;
    @FXML
    private GridPane showGrid;

    @FXML HeaderController headerController;

    // Είναι sorted κατά δημοφιλία by default
    private List<Performance> performanceList = Data.getPerformances().stream()
            .sorted(Comparator.comparingInt(Performance::getPopularity).reversed())
            .toList();

    @FXML
    private void initialize() {
        // Διώχνουμε τα default placeholders απ'το FXML
        showGrid.getChildren().clear();

        String greetingName = SessionState.getCurrentUser().getName().split(" ")[0].replace("ς", "");
        greetingLabel.setText("Γειά σου, " + greetingName);

        // Κάνουμε render τo default featured perf
        showFeatured(null);

        // Φτιάχνουμε το αρχικό grid
        renderPerformanceList(performanceList, featuredTitle.getText());

        priceSlider.valueProperty().addListener((obs, o, n) -> {
            priceLabel.setText("€" + n.intValue());
            refresh();
        });

        genreBox.valueProperty().addListener((obsV, oldV, newV) -> {
            refresh();
        });

        // Δίνουμε ως callback την refresh
        headerController.setOnSearch(this::refresh);
    }

    private void refresh() {
        showFeatured(genreBox.getValue().equals("Όλα") ? null : genreBox.getValue());
        List<Performance> filteredList = performanceList.stream()
                .filter(genreFilter())
                .filter(priceFilter())
                .filter(nameFilter())
                .toList();
        renderPerformanceList(filteredList, featuredTitle.getText());
    }

    @FXML
    private void onClearFilters() {
        genreBox.setValue("Όλα");
        priceSlider.setValue(40);
    }

    @FXML
    private void onOpenPerformance(MouseEvent event) {
    }

    private void showFeatured(String genre) {
        if (genre == null)
            genre = SessionState.getCurrentUser().getFavGenres().get(0);

        String finalGenre = genre;
        // Η προτεινόμενη παράσταση για το demo είναι το πιο δημοφιλές performance του αγαπημένου genre του user Ή του δοσμένου genre.
        Performance featuredPerformance = performanceList.stream()
                .filter(
                        p -> p.getGenre().equalsIgnoreCase(finalGenre)
                )
                .findFirst()
                .orElse(null);

        // Είναι στημένο να μην είναι null οπότε δεν χρειαζόμαστε null safety για το demo
        assert featuredPerformance != null;
        IntSummaryStatistics topPrices = featuredPerformance.getPrices().values().stream()
                .mapToInt(Integer::intValue)
                .summaryStatistics();

        featuredCard.setUserData(featuredPerformance.getId());
        featuredTitle.setText(featuredPerformance.getTitle());
        featuredMeta.setText(featuredPerformance.getGenre() + " · " + featuredPerformance.getVenue() + " · " + featuredPerformance.getDuration());
        featuredDescription.setText(featuredPerformance.getDescription());
        featuredPrice.setText("€" + topPrices.getMin());
        Image featuredImage = loadThumbnail(featuredPerformance.getId());
        if (featuredImage != null) setPosterImage(featuredPoster, featuredImage, true, false, false, true);   // radius 8 0 0 8
    }

    private Predicate<Performance> genreFilter() {
        String genre = genreBox.getValue();
        return p -> "Όλα".equals(genre) || p.getGenre().equalsIgnoreCase(genre);
    }

    private Predicate<Performance> priceFilter() {
        int maxPrice = (int) priceSlider.getValue();
        return p -> p.getPrices().values().stream()
                .mapToInt(Integer::intValue).min().orElse(Integer.MAX_VALUE) <= maxPrice;
    }

    private Predicate<Performance> nameFilter() {
        String query = headerController.getSearchText().trim().toLowerCase();
        return p -> p.getTitle().toLowerCase().contains(query);
    }

    private void renderPerformanceList(List<Performance> performanceList, String featuredPerformanceTitle) {
        showGrid.getChildren().clear();
        List<Performance> rest = performanceList.stream().filter(p -> !p.getTitle().equalsIgnoreCase(featuredPerformanceTitle)).toList();
        for (int i = 0; i < rest.size(); i++) {
            Node card = createPerformanceCard(rest.get(i));
            showGrid.add(card, i % 5, i / 5);   // στήλη = i % 5, γραμμή = i / 5
        }
    }

    private Node createPerformanceCard(Performance p) {
        // Poster placeholder
        Region cross = new Region();
        cross.getStyleClass().add("img-ph-cross");
        StackPane poster = new StackPane(cross, new Label("ΑΦΙΣΑ"));
        poster.getStyleClass().addAll("img-ph", "show-poster");
        VBox.setVgrow(poster, Priority.ALWAYS);
        Image thumbnail = loadThumbnail(p.getId());
        if (thumbnail != null) setPosterImage(poster, thumbnail, true, true, false, false);   // radius 8 8 0 0

        // Τίτλος + είδος
        Label title = new Label(p.getTitle());
        title.getStyleClass().add("title");
        title.setWrapText(true);

        Label genre = new Label(p.getGenre());
        genre.getStyleClass().add("caption");

        // Εύρος τιμής: €min–max
        IntSummaryStatistics prices = p.getPrices().values().stream()
                .mapToInt(Integer::intValue)
                .summaryStatistics();
        Label price = new Label("€" + prices.getMin() + "–" + prices.getMax());
        price.getStyleClass().addAll("meta", "ink");

        // Δημοφιλία με εικονίδιο
        Label popularity = new Label(p.getPopularity() + "%");
        popularity.getStyleClass().add("caption");
        popularity.setGraphic(new FontIcon("fas-chart-line"));

        FontIcon icon = new FontIcon("fas-chart-line");
        icon.setIconSize(10);
        popularity.setGraphic(icon);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox stats = new HBox(price, spacer, popularity);
        stats.getStyleClass().add("show-stats");

        VBox body = new VBox(title, genre, stats);
        body.getStyleClass().add("show-body");

        // Η κάρτα
        VBox card = new VBox(poster, body);
        card.getStyleClass().addAll("card", "show-card");
        card.setUserData(p.getId());                       // για το onOpenPerformance
        card.setOnMouseClicked(this::onOpenPerformance);   // αντί για onMouseClicked="#..." στο fxml
        return card;
    }

    private static Image loadThumbnail(String performanceId) {
        try (InputStream in = HomepageController.class.getResourceAsStream(THUMBS_DIR + performanceId + ".png")) {
            if (in == null) return null;
            Image image = new Image(in);
            return image.isError() ? null : image;
        } catch (Exception e) {
            return null;
        }
    }

    // Στρογγυλεύει μόνο τις γωνίες που στρογγυλεύει και το CSS της κάρτας (tl, tr, br, bl)
    private static Shape roundedClip(double w, double h, double r, boolean tl, boolean tr, boolean br, boolean bl) {
        Shape shape = new Rectangle(0, 0, w, h);
        ((Rectangle) shape).setArcWidth(2 * r);
        ((Rectangle) shape).setArcHeight(2 * r);
        if (!tl) shape = Shape.union(shape, new Rectangle(0, 0, r, r));
        if (!tr) shape = Shape.union(shape, new Rectangle(w - r, 0, r, r));
        if (!br) shape = Shape.union(shape, new Rectangle(w - r, h - r, r, r));
        if (!bl) shape = Shape.union(shape, new Rectangle(0, h - r, r, r));
        return shape;
    }

    // Γεμίζει το poster με την εικόνα: κρατά την αναλογία και κάνει center-crop ώστε να καλύπτει όλο το χώρο
    private static void setPosterImage(StackPane box, Image image, boolean tl, boolean tr, boolean br, boolean bl) {
        ImageView view = new ImageView(image);
        view.setPreserveRatio(true);
        view.setManaged(false);   // να μην επηρεάζει το μέγεθος του poster (αλλιώς φουσκώνει το layout)

        // Inner shadow και από τις τέσσερις πλευρές
        view.setEffect(new InnerShadow(BlurType.GAUSSIAN, Color.rgb(0, 0, 0, 0.45), 24, 0, 0, 0));

        Runnable fit = () -> {
            double w = box.getWidth();
            double h = box.getHeight();
            if (w <= 0 || h <= 0) return;
            box.setClip(roundedClip(w, h, 8, tl, tr, br, bl));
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

        box.getChildren().setAll(view);
    }
}
