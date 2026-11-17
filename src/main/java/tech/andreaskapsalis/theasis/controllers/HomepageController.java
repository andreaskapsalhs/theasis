package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import org.kordamp.ikonli.javafx.FontIcon;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;

import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;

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
    private Label criteriaLabel;
    @FXML
    private VBox emptyState;
    @FXML
    private GridPane featuredCard;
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
    private void initialize() {
        // Διώχνουμε τα default placeholders απ'το FXML
        showGrid.getChildren().clear();

        List<Performance> list = Data.getPerformances().stream()
                .sorted(Comparator.comparingInt(Performance::getPopularity).reversed())
                .toList();

        showGrid.getChildren().clear();
        List<Performance> rest = list.stream().skip(1).toList();
        for (int i = 0; i < rest.size(); i++) {
            Node card = createPerformanceCard(rest.get(i));
            showGrid.add(card, i % 5, i / 5);   // στήλη = i % 5, γραμμή = i / 5
        }
    }

    @FXML
    private void onClearFilters() {
    }

    @FXML
    private void onOpenPerformance(MouseEvent event) {
    }

    private Node createPerformanceCard(Performance p) {
        // Poster placeholder
        Region cross = new Region();
        cross.getStyleClass().add("img-ph-cross");
        StackPane poster = new StackPane(cross, new Label("ΑΦΙΣΑ"));
        poster.getStyleClass().addAll("img-ph", "show-poster");
        VBox.setVgrow(poster, Priority.ALWAYS);

        // Τίτλος και είδος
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
}
