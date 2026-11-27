package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import org.kordamp.ikonli.javafx.FontIcon;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;

import java.io.InputStream;
import java.text.Normalizer;
import java.util.*;
import java.util.function.Predicate;


public class HomepageController {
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
    private FlowPane emptyCriteria;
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
    @FXML
    private Label maxPriceLabel;
    @FXML
    private Label minPriceLabel;

    @FXML
    private HeaderController headerController;

    private static final String THUMBS_DIR = "/tech/andreaskapsalis/theasis/images/thumbnails/";
    private static final Map<String, Image> THUMBNAILS = new HashMap<>();   // για να μη διαβάζονται ξανά από τον δίσκο

    // Ό,τι δείχνουν τώρα η featured κάρτα και το grid
    private List<Performance> shownList;
    private Performance shownFeatured;

    // Είναι sorted κατά δημοφιλία by default
    private List<Performance> performanceList = Data.getPerformances().stream()
            .sorted(Comparator.comparingInt(Performance::getPopularity).reversed())
            .toList();

    @FXML
    private void initialize() {
        // Διώχνουμε τα default placeholders απ'το FXML
        showGrid.getChildren().clear();

        String greetingName = SessionState.getCurrentUser().getName().split(" ")[0].replace("ς", "");
        greetingLabel.setText("Γειά σου, " + greetingName + "!");

        // Φτιάχνουμε την default featured παράσταση και το default grid + τα price labels στο price range
        refresh();

        priceSlider.valueProperty().addListener((obs, o, n) -> {
            paintSliderFill();
            // Στο σύρσιμο η τιμή αλλάζει σε κάθε pixel, τα φίλτρα όμως βλέπουν μόνο ακέραια ευρώ
            if (o.intValue() == n.intValue()) return;
            priceLabel.setText("€" + n.intValue());
            refresh();
        });
        // το .track υπάρχει μόνο αφού δημιουργηθεί το skin του slider
        priceSlider.skinProperty().addListener((obs, o, n) -> paintSliderFill());

        genreBox.valueProperty().addListener((obsV, oldV, newV) -> {
            refresh();
        });

        // Δίνουμε ως callback την refresh
        headerController.setOnSearch(this::refresh);

        // Αναζήτηση όσο γράφει ο χρήστης, χωρίς να χρειάζεται Enter
        headerController.searchTextProperty().addListener((obs, oldV, newV) -> refresh());
    }

    private void refreshPerformances() {
        List<Performance> filteredList = performanceList.stream()
                .filter(genreFilter())
                .filter(priceFilter())
                .filter(nameFilter())
                .toList();

        if (filteredList.isEmpty()) {
            showEmptyCriteria();
            Utils.showNode(emptyState);
            Utils.hideNode(featuredCard);
            Utils.hideNode(showGrid);
        } else {
            Performance featured = pickFeatured(filteredList);

            Utils.hideNode(emptyState);
            Utils.showNode(featuredCard);
            Utils.showNode(showGrid);

            // Ξαναχτίζουμε τις κάρτες μόνο όταν αλλάζουν τα αποτελέσματα
            if (!filteredList.equals(shownList) || featured != shownFeatured) {
                showFeatured(featured);
                renderPerformanceList(filteredList, featured.getTitle());
                shownList = filteredList;
                shownFeatured = featured;
            }
        }
    }

    // Στο empty state δείχνουμε μόνο τα φίλτρα που είναι ενεργά
    private void showEmptyCriteria() {
        emptyCriteria.getChildren().clear();

        String query = headerController.getSearchText().trim();
        if (!query.isEmpty()) addCriteria("fas-search", "\"" + query + "\"");

        String genre = genreBox.getValue();
        if (!"Όλα".equals(genre)) addCriteria("fas-theater-masks", genre);

        if (priceSlider.getValue() < priceSlider.getMax())
            addCriteria("fas-euro-sign", "Τιμή έως €" + (int) priceSlider.getValue());
    }

    private void addCriteria(String iconLiteral, String text) {
        FontIcon icon = new FontIcon(iconLiteral);
        icon.setIconSize(11);
        Label chip = new Label(text, icon);
        chip.getStyleClass().addAll("chip", "empty-chip");
        chip.setMaxWidth(320);   // μεγάλη αναζήτηση: κόβεται με "…" αντί να απλώνει την κάρτα
        emptyCriteria.getChildren().add(chip);
    }

    private void refreshPriceStats() {
        IntSummaryStatistics priceStats = performanceList.stream()
                .filter(genreFilter())
                .filter(priceFilter())
                .filter(nameFilter())
                .flatMap(p -> p.getPrices().values().stream())   // όλες οι ζώνες
                .mapToInt(Integer::intValue)
                .filter(price -> price <= (int) priceSlider.getValue())
                .summaryStatistics();

        if (priceStats.getCount() == 0) {
            minPriceLabel.setText("—");
            maxPriceLabel.setText("—");
            return;
        }

        minPriceLabel.setText("€" + priceStats.getMin());
        maxPriceLabel.setText("€" + priceStats.getMax());
    }
    
    private void refresh() {
        refreshPerformances();
        refreshPriceStats();
    }

    @FXML
    private void onClearFilters() {
        genreBox.setValue("Όλα");
        priceSlider.setValue(40);
        headerController.searchTextProperty().setValue("");
        refresh();
    }

    @FXML
    private void onOpenPerformance(MouseEvent event) {
        String clickedPerformanceId = (String) ((Node) event.getSource()).getUserData();
        // Είναι στημένο δεν θα βγάλει null ποτέ (για το demo)
        SessionState.setSelectedPerformance(Data.getPerformances().stream().filter(p -> p.getId().equalsIgnoreCase(clickedPerformanceId)).findFirst().orElse(null));
        SceneManager.showScene("details");
    }

    // Η λίστα είναι ήδη sorted κατά δημοφιλία, με το "Όλα" προτείνουμε το αγαπημένο genre του χρήστη, αλλιώς το πρώτο αποτέλεσμα
    private Performance pickFeatured(List<Performance> filtered) {
        if ("Όλα".equals(genreBox.getValue())) {
            String fav = SessionState.getCurrentUser().getFavGenres().get(0);
            return filtered.stream()
                    .filter(p -> p.getGenre().equalsIgnoreCase(fav))
                    .findFirst()
                    .orElse(filtered.get(0));
        }
        return filtered.get(0);
    }

    private void showFeatured(Performance performance) {
        IntSummaryStatistics topPrices = performance.getPrices().values().stream()
                .mapToInt(Integer::intValue)
                .summaryStatistics();

        featuredCard.setUserData(performance.getId());
        featuredTitle.setText(performance.getTitle());
        featuredMeta.setText(performance.getGenre() + " · " + performance.getVenue() + " · " + performance.getDuration());
        featuredDescription.setText(performance.getDescription());
        featuredPrice.setText("€" + topPrices.getMin());
        Image featuredImage = loadThumbnail(performance.getId());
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
        String query = normalizeForSearch(headerController.getSearchText().trim());
        return p -> normalizeForSearch(p.getTitle()).contains(query);
    }

    // Αναζήτηση χωρίς διάκριση σε τόνους, διαλυτικά και κεφαλαία. Το NFD χωρίζει το γράμμα από τον τόνο
    // (ά -> α + ´) και το \p{M} σβήνει τους τόνους. Το τελικό ς γίνεται σ, ώστε π.χ. το "ΒΥΣ" να βρίσκει τον "Βυσσινόκηπο".
    private static String normalizeForSearch(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace('ς', 'σ');
    }

    private void renderPerformanceList(List<Performance> performanceList, String featuredPerformanceTitle) {
        showGrid.getChildren().clear();
        List<Performance> rest = performanceList.stream().filter(p -> !p.getTitle().equalsIgnoreCase(featuredPerformanceTitle)).toList();
        for (int i = 0; i < rest.size(); i++) {
            Node card = createPerformanceCard(rest.get(i));
            showGrid.add(card, i % 5, i / 5);   // στήλη = i % 5, γραμμή = i / 5
        }
    }

    // Γεμίζει τη γραμμή του slider ως τη λαβή (brand), ώστε να φαίνεται το επιλεγμένο εύρος τιμής
    private void paintSliderFill() {
        Node track = priceSlider.lookup(".track");
        if (track == null) return;

        double pct = (priceSlider.getValue() - priceSlider.getMin()) / (priceSlider.getMax() - priceSlider.getMin()) * 100;
        track.setStyle(String.format(Locale.ROOT,
                "-fx-background-color: linear-gradient(to right, -brand %.1f%%, -line %.1f%%);", pct, pct));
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
        genre.getStyleClass().add("chip");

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
        icon.setIconSize(12);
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
        return THUMBNAILS.computeIfAbsent(performanceId, HomepageController::readThumbnail);
    }

    private static Image readThumbnail(String performanceId) {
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
