package tech.andreaskapsalis.theasis.app.seatmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Path;
import lombok.RequiredArgsConstructor;
import org.kordamp.ikonli.javafx.FontIcon;
import tech.andreaskapsalis.theasis.app.seatmap.SeatSuggester.Suggestion;
import tech.andreaskapsalis.theasis.controllers.SeatMapController;
import tech.andreaskapsalis.theasis.data.Seat;

// Κλάση για ό,τι χρειάζεται για την σχεδίαση στο SeatMap (χάρτης, κάρτες προτάσεων, λεπτομέρειες θέσης)
// (!) Υπήρξε εκτεταμένη χρήση του Claude Opus 5.5.
@RequiredArgsConstructor
public class SeatMapRenderer {
    // Θέσεις που γίνονται marked μαζί στον χάρτη, με εικονίδιο και rank (για το χρώμα του κάθε suggestion)
    public record SeatMark(List<Seat> seats, String icon, int rank) {}

    private record RuleStyle(String label, String icon) {}

    private static final Map<String, RuleStyle> RULE_STYLES = Map.of(
            "topTogether", new RuleStyle("Κορυφαίες διπλανές θέσεις", "fas-crown"),
            "topAlone", new RuleStyle("Κορυφαία ορατότητα & άνεση", "fas-eye"),
            "topAllAround", new RuleStyle("Ισορροπημένη επιλογή", "fas-balance-scale"),
            "cheapestTogether", new RuleStyle("Οικονομικότερες διπλανές θέσεις", "fas-coins"),
            "bestVisibilityTogether", new RuleStyle("Διπλανές θέσεις με καλύτερη θέα", "fas-eye"),
            "cheapestVisibilityAlone", new RuleStyle("Οικονομικότερες ισορροπημένες", "fas-tag"));

    // Πόσο έξω απ'τις θέσεις είναι το πλαίσιο
    // (!) αν γίνει πάνω από 6 ακουμπάνε μεταξύ τους
    private static final double OUTLINE_PADDING = 4;
    private static final double BADGE_OFFSET = 8;

    // Για να πέφτει η γραμμή της ζώνης στη μέση του κενού ανάμεσα στις ζώνες (το κενό είναι 40px)
    private static final double ZONE_GAP_OFFSET = 12;
    private static final double ZONE_LINE_HALF_WIDTH = 640;

    private final VBox seatRows;
    private final Pane zoneBands;
    private final Pane groupOverlay;
    // seatId -> το κουμπί της θέσης (το γεμίζει ο controller)
    private final Map<String, ToggleButton> seatButtons;

    private List<SeatMark> outlineGroups = List.of();

    // ξανασχεδιάζει τον χάρτη κάθε φορά που αλλάζει το layout
    public void watchLayout() {
        // (!) Με βοήθεια από το Opus 5.5
        // Με pickOnBounds τα HBox πιάνουν κλικ σε όλο το bounds τους, που μετά το bendRows περιλαμβάνει και
        // τις ανεβασμένες θέσεις τους, οπότε "έκλεβαν" τα κλικ από το κάτω μέρος των θέσεων της από πάνω σειράς
        for (Node row : seatRows.getChildren()) {
            row.setPickOnBounds(false);
            row.lookup(".seats").setPickOnBounds(false);
        }

        groupOverlay.layoutBoundsProperty().addListener((obs, oldVal, newVal) -> drawGroupOutlines());
        seatRows.needsLayoutProperty().addListener((obs, oldVal, needsLayout) -> {
            if (needsLayout) return;
            bendRows();
            drawZoneBands();
            drawGroupOutlines();
        });
    }

    public void showGroupOutlines(List<SeatMark> groups) {
        outlineGroups = groups;
        Platform.runLater(this::drawGroupOutlines); // αφού γίνει το layout αλλιώς βγαίνουν λάθος οι θέσεις
    }

    public static Label createBadge(String iconLiteral) {
        Label badge = new Label();
        badge.setGraphic(new FontIcon(iconLiteral));
        badge.getStyleClass().add("suggestion-badge");
        badge.setMouseTransparent(true);
        return badge;
    }

    public static String rankClass(int rank) {
        return "rank-" + rank;
    }

    // Η κάρτα μιας πρότασης στα δεξιά, το "Επιλογή" καλεί το chooseSuggestion του controller
    public static VBox buildSuggestionCard(
            int rank, Suggestion suggestion, Map<String, Integer> zonePrices, SeatMapController controller) {
        List<Seat> seats = suggestion.seatsList();
        int total =
                seats.stream().mapToInt(seat -> zonePrices.get(seat.getZone())).sum();

        RuleStyle style = styleOf(suggestion);

        Label titleLabel = new Label(style.label());
        titleLabel.getStyleClass().add("section-label");
        titleLabel.setWrapText(true);
        Label cardBadge = createBadge(style.icon());
        cardBadge.getStyleClass().add(rankClass(rank));
        HBox titleRow = new HBox(8, cardBadge, titleLabel);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        FlowPane seatTags = new FlowPane(6, 6);
        seatTags.setAlignment(Pos.CENTER_LEFT);
        seatTags.setRowValignment(VPos.CENTER);
        for (Seat seat : seats) {
            Label tag = new Label(seat.getRow() + seat.getNumber());
            tag.getStyleClass().add("seat-tag");
            seatTags.getChildren().add(tag);
        }

        // Scores (μέσος όρος απ'όλες τις θέσεις, 1..5)
        double avgPrice = 0;
        double avgVisibility = 0;
        double avgComfort = 0;
        for (Seat seat : seats) {
            avgPrice += 1 + 4 * SeatSuggester.priceScore(seat, zonePrices);
            avgVisibility += seat.getVisibility();
            avgComfort += seat.getComfort();
        }
        avgPrice = avgPrice / seats.size();
        avgVisibility = avgVisibility / seats.size();
        avgComfort = avgComfort / seats.size();
        HBox scores = new HBox(
                buildScore("Οικονομία", avgPrice),
                buildScore("Ορατότητα", avgVisibility),
                buildScore("Άνεση", avgComfort));
        scores.getStyleClass().add("suggestion-scores");
        for (Node score : scores.getChildren()) {
            HBox.setHgrow(score, Priority.ALWAYS);
        }

        Label totalValue = new Label("€" + total);
        totalValue.getStyleClass().add("h3");
        Label totalCaption = new Label("σύνολο");
        totalCaption.getStyleClass().add("tiny");
        HBox totalBox = new HBox(6, totalValue, totalCaption);
        totalBox.setAlignment(Pos.BASELINE_LEFT);

        Button choose = new Button("Επιλογή");
        choose.getStyleClass().add("btn-xs");
        choose.setOnAction(event -> controller.chooseSuggestion(seats));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(totalBox, spacer, choose);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("suggestion-footer");

        VBox card = new VBox(titleRow, seatTags, scores, footer);
        card.getStyleClass().addAll("surface", "suggestion");
        return card;
    }

    public static VBox buildMetric(String iconLiteral, String name, int score) {
        Label label = new Label(name, new FontIcon(iconLiteral));

        Label value = new Label(score + "/5");
        value.getStyleClass().add("tiny");
        HBox dots = buildDots(score);
        dots.getChildren().add(value);

        VBox metric = new VBox(label, dots);
        metric.getStyleClass().add("seat-metric");
        HBox.setHgrow(metric, Priority.ALWAYS);
        metric.setPrefWidth(0);
        metric.setMaxWidth(Double.MAX_VALUE);
        return metric;
    }

    public static String iconOf(Suggestion suggestion) {
        return styleOf(suggestion).icon();
    }

    // Ζωγραφίζει ένα dashed πλαίσιο γύρω από όλες τις θέσεις κάθε ομάδας
    // (καμπυλωτό όπως οι σειρές, (!) δες ArcGeometry.outline)
    private void drawGroupOutlines() {
        groupOverlay.getChildren().clear();
        if (outlineGroups.isEmpty() || seatRows.getChildren().isEmpty()) return;

        Region firstRow = (Region) seatRows.getChildren().get(0);
        double axis = groupOverlay
                .sceneToLocal(firstRow.localToScene(firstRow.getWidth() / 2, 0))
                .getX();

        for (SeatMark mark : outlineGroups) {
            Point2D center = ArcGeometry.centerFor(
                    centerInOverlay(seatButtons.get(mark.seats().get(0).getId())), axis);

            List<Point2D> corners = new ArrayList<>();
            for (Seat seat : mark.seats()) {
                ToggleButton button = seatButtons.get(seat.getId());
                Bounds b = button.getLayoutBounds();
                corners.add(groupOverlay.sceneToLocal(button.localToScene(b.getMinX(), b.getMinY())));
                corners.add(groupOverlay.sceneToLocal(button.localToScene(b.getMaxX(), b.getMinY())));
                corners.add(groupOverlay.sceneToLocal(button.localToScene(b.getMinX(), b.getMaxY())));
                corners.add(groupOverlay.sceneToLocal(button.localToScene(b.getMaxX(), b.getMaxY())));
            }
            ArcGeometry.Span seatsSpan = ArcGeometry.spanOf(center, corners);

            Path outline = ArcGeometry.outline(center, seatsSpan.grow(OUTLINE_PADDING));
            outline.getStyleClass().addAll("rec-group", rankClass(mark.rank()));
            outline.setManaged(false);

            Label badge = createBadge(mark.icon());
            badge.getStyleClass().add(rankClass(mark.rank()));
            badge.setManaged(false);
            groupOverlay.getChildren().addAll(outline, badge);

            outline.applyCss();
            badge.applyCss();
            badge.autosize();
            double badgeAngle = seatsSpan.toAngle() + (BADGE_OFFSET - badge.getWidth() / 2) / seatsSpan.inner();
            Point2D badgeCenter =
                    ArcGeometry.pointAt(center, badgeAngle, seatsSpan.inner() - BADGE_OFFSET + badge.getHeight() / 2);
            badge.relocate(badgeCenter.getX() - badge.getWidth() / 2, badgeCenter.getY() - badge.getHeight() / 2);
            badge.setRotate(-Math.toDegrees(badgeAngle));
        }
    }

    // Στο FXML οι σειρές είναι ίσιες, εδώ τις κάνουμε καμπύλες. Κάθε θέση ανεβαίνει και γέρνει
    // ανάλογα πόσο μακριά είναι απ'τη μέση
    private void bendRows() {
        for (Node rowNode : seatRows.getChildren()) {
            HBox row = (HBox) rowNode;
            double axis = row.getWidth() / 2;
            double outerLift = 0;

            for (Node cell : row.getChildren()) {
                if (cell.getStyleClass().contains("row-letter")) {
                    cell.setTranslateY(-ArcGeometry.lift(centerX(cell) - axis));
                } else if (cell.getStyleClass().contains("seats")) {
                    for (Node seat : ((HBox) cell).getChildren()) {
                        double dx = cell.getLayoutX() + centerX(seat) - axis;
                        seat.setTranslateY(-ArcGeometry.lift(dx));
                        seat.setRotate(ArcGeometry.tilt(dx));
                        outerLift = Math.max(outerLift, ArcGeometry.lift(dx));
                    }
                }
            }

            for (Node cell : row.getChildren()) {
                if (cell instanceof VBox) {
                    cell.setTranslateY(-outerLift);
                }
            }
        }
    }

    private void drawZoneBands() {
        zoneBands.getChildren().clear();
        List<HBox> rows = new ArrayList<>();
        for (Node node : seatRows.getChildren()) {
            rows.add((HBox) node);
        }
        if (rows.isEmpty()) return;

        double originX = seatRows.getLayoutX() - zoneBands.getLayoutX();
        double originY = seatRows.getLayoutY() - zoneBands.getLayoutY();
        double axis = originX + rows.get(0).getLayoutX() + rows.get(0).getWidth() / 2;

        List<Double> boundaries = new ArrayList<>();
        for (HBox row : rows)
            if (row.getStyleClass().contains("zone-break"))
                boundaries.add(originY + row.getLayoutY() + ZONE_GAP_OFFSET);
        HBox lastRow = rows.get(rows.size() - 1);
        boundaries.add(originY + lastRow.getLayoutY() + lastRow.getHeight() + ZONE_GAP_OFFSET);

        for (double y : boundaries) {
            Path line = ArcGeometry.rowCurve(axis, y, ZONE_LINE_HALF_WIDTH);
            line.getStyleClass().add("zone-arc");
            zoneBands.getChildren().add(line);
            line.applyCss();
        }
    }

    private Point2D centerInOverlay(ToggleButton seat) {
        Bounds local = seat.getLayoutBounds();
        return groupOverlay.sceneToLocal(seat.localToScene(local.getCenterX(), local.getCenterY()));
    }

    private static double centerX(Node node) {
        return node.getLayoutX() + node.getLayoutBounds().getWidth() / 2;
    }

    private static VBox buildScore(String name, double average) {
        Label label = new Label(name);
        label.getStyleClass().add("tiny");

        VBox score = new VBox(label, buildDots(Math.round(average * 2) / 2.0));
        score.getStyleClass().add("score");
        return score;
    }

    private static HBox buildDots(double filled) {
        HBox dots = new HBox();
        dots.getStyleClass().add("dots");
        for (int i = 0; i < 5; i++) {
            Region dot = new Region();
            dot.getStyleClass().add("rating-dot");
            if (i + 1 <= filled) dot.getStyleClass().add("on");
            else if (i < filled) dot.getStyleClass().add("half");
            dots.getChildren().add(dot);
        }
        return dots;
    }

    private static RuleStyle styleOf(Suggestion suggestion) {
        return RULE_STYLES.get(suggestion.name());
    }
}
