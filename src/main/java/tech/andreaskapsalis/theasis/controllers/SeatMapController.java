package tech.andreaskapsalis.theasis.controllers;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Path;
import lombok.Getter;
import org.kordamp.ikonli.javafx.FontIcon;
import tech.andreaskapsalis.theasis.app.utils.ArcGeometry;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SeatSuggester;
import tech.andreaskapsalis.theasis.app.SeatSuggester.Suggestion;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Seat;
import tech.andreaskapsalis.theasis.data.Showing;
import tech.andreaskapsalis.theasis.data.Zone;

import java.util.*;
import java.util.stream.Collectors;

public class SeatMapController {
    @FXML
    private StackPane thumbBox;
    @FXML
    private ImageView thumbImage;
    @FXML
    private Label titleLabel;
    @FXML
    private Label genreChip;
    @FXML
    private Label dateLabel;
    @FXML
    private Label timeLabel;
    @FXML
    private Label venueLabel;
    @FXML
    private Label hallLabel;
    @FXML
    private Label durationLabel;
    @FXML
    private Pane zoneBands;
    @FXML
    private VBox seatRows;
    @FXML
    private Pane groupOverlay;
    @FXML
    private HBox statusBox;
    @FXML
    private Label statusLabel;
    @FXML
    private Label countLabel;
    @FXML
    private Label ticketCountError;
    @FXML
    private Label criteriaLabel;
    @FXML
    private VBox suggestionList;
    @FXML
    private HBox seatInfo;
    @FXML
    private Label seatInfoTitle;
    @FXML
    private Label seatInfoZone;
    @FXML
    private HBox seatInfoMetrics;
    @FXML
    private FlowPane chipPane;
    @FXML
    private Label totalLabel;
    @FXML
    private Button continueBtn;

    @Getter
    private static final int MIN_TICKETS = 1;
    @Getter
    private static final int MAX_TICKETS = 4;
    @Getter
    private final IntegerProperty ticketCount = new SimpleIntegerProperty(1);

    // Πόσο εξέχει το πλαίσιο από τις θέσεις. Ίδιο με το -fx-border-insets: -4 του .seat.recommended.
    // Πρέπει να είναι < μισό κενό ανάμεσα σε θέσεις (14px) και σειρές (16px), αλλιώς τα πλαίσια ακουμπάνε.
    private static final double OUTLINE_PADDING = 4;
    // Όσο το -fx-translate του .suggestion-badge.on-seat: το badge εξέχει 8px από τη γωνία της θέσης
    private static final double BADGE_OFFSET = 8;

    // Η γραμμή κάθε ζώνης πέφτει στη μέση του κενού ανάμεσα στις ζώνες. Το κενό είναι 40px
    // (8 padding της σειράς από πάνω + 32 του .zone-break), άρα 12px κάτω από την αρχή της σειράς.
    private static final double ZONE_GAP_OFFSET = 12;
    // πόσο απλώνονται οι γραμμές των ζωνών αριστερά-δεξιά (στις άκρες σβήνουν από το CSS)
    private static final double ZONE_LINE_HALF_WIDTH = 640;

    private final Map<String, ToggleButton> seatButtons = new LinkedHashMap<>();
    private final ObservableSet<String> selectedSeatIds = FXCollections.observableSet(new HashSet<>());    // seatId -> badge πρότασης πάνω στη θέση
    private final Map<String, Label> suggestedBadges = new HashMap<>();
    // τμήματα 2+ διπλανών θέσεων, για το outline overlay
    private List<SeatMark> outlineGroups = List.of();


    // Ένα σύνολο θέσεων που σημειώνεται μαζί στον χάρτη: εικονίδιο + κατάταξη (για την διαφορετική απόχρωση του κάθε suggestion)
    private record SeatMark(List<Seat> seats, String icon, int rank) {
    }

    private static final List<String> RANK_CLASSES = List.of("rank-1", "rank-2", "rank-3");

    // πώς εμφανίζεται κάθε κανόνας του SeatSuggester: τίτλος + εικονίδιο badge
    private record RuleStyle(String label, String icon) {
    }

    private static final Map<String, RuleStyle> RULE_STYLES = Map.of(
            "topTogether", new RuleStyle("Κορυφαίες διπλανές θέσεις", "fas-crown"),
            "topAlone", new RuleStyle("Κορυφαία ορατότητα & άνεση", "fas-eye"),
            "topAllAround", new RuleStyle("Ισορροπημένη επιλογή", "fas-balance-scale"),
            "cheapestTogether", new RuleStyle("Οικονομικότερες διπλανές θέσεις", "fas-coins"),
            "bestVisibilityTogether", new RuleStyle("Διπλανές θέσεις με καλύτερη θέα", "fas-eye"),
            "cheapestVisibilityAlone", new RuleStyle("Οικονομικότερες ισορροπημένες", "fas-tag")
    );

    @FXML
    private void initialize() {
        Showing showing = SessionState.getSelectedShowing();
        fillPerformanceSection(SessionState.getSelectedPerformance(), showing);
        collectSeats(showing);

        ticketCount.addListener((obs, oldVal, newVal) -> {
            countLabel.setText(String.valueOf(newVal.intValue()));
            Utils.hideNode(ticketCountError);
            renderSuggestions();
        });

        countLabel.setText(String.valueOf(ticketCount.get()));
        renderSuggestions();

        groupOverlay.layoutBoundsProperty().addListener((obs, oldVal, newVal) -> drawGroupOutlines());
        seatRows.needsLayoutProperty().addListener((obs, oldVal, needsLayout) -> {
            if (needsLayout) return;
            bendRows();
            drawZoneBands();
            drawGroupOutlines();
        });

        // το μήνυμα "δεν έχεις επιλέξει θέσεις" φαίνεται μόνο όσο η επιλογή είναι άδεια
        chipPane.visibleProperty().bind(Bindings.isEmpty(selectedSeatIds));
        chipPane.managedProperty().bind(chipPane.visibleProperty());

        continueBtn.disableProperty().bind(
                Bindings.size(selectedSeatIds).isNotEqualTo(ticketCount)
        );

        Performance performance = SessionState.getSelectedPerformance();
        totalLabel.textProperty().bind(Bindings.createStringBinding(
                () -> "€" + performance.getTotalTicketsPrice(getSelectedSeats()),
                selectedSeatIds
        ));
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
            if (selectedSeatIds.size() >= ticketCount.get()) {
                seat.setSelected(false);
                Utils.showError(seat.getScene().getWindow(),
                        "Δεν γίνεται να επιλέξεις αυτή τη θέση!",
                        "Έχεις ήδη επιλέξει " + ticketCount.get() + " θέση/εις. Αφαίρεσε μία ή αύξησε τον αριθμό εισιτηρίων."
                );

                return;
            }
            selectedSeatIds.add(seatId);
        } else {
            selectedSeatIds.remove(seatId);
        }

        Utils.hideNode(ticketCountError);
    }

    @FXML
    private void onIncrease() {
        if (ticketCount.get() < MAX_TICKETS) {
            ticketCount.set(ticketCount.get() + 1);
            // σε αλλαγή αριθμού εισητηρίων ενώ υπάρχουν selected τα απο-επιλέγουμε
            if (selectedSeatIds.size() < ticketCount.get()) {
                seatButtons.forEach((k, v) -> {
                    if (v.isSelected()) v.setSelected(false);
                });
                selectedSeatIds.clear();
            }
        } else {
            showTicketCountError("Μέγιστος αριθμός εισιτηρίων: " + MAX_TICKETS + ".");
        }
    }

    @FXML
    private void onDecrease() {
        if (ticketCount.get() > MIN_TICKETS) {
            ticketCount.set(ticketCount.get() - 1);
            // σε αλλαγή αριθμού εισητηρίων ενώ υπάρχουν selected τα απο-επιλέγουμε
            if (selectedSeatIds.size() > ticketCount.get()) {
                seatButtons.forEach((k, v) -> {
                    if (v.isSelected()) v.setSelected(false);
                });
                selectedSeatIds.clear();
            }
        } else {
            showTicketCountError("Επίλεξε τουλάχιστον " + MIN_TICKETS + " εισιτήριο.");
        }
    }

    @FXML
    private void onBack() {
        SceneManager.showScene("details");
    }

    @FXML
    private void onContinue() {
        SessionState.setSelectedSeatsBasket(getSelectedSeats());
        SceneManager.showScene("checkout");
    }

    // οι θέσεις της τρέχουσας επιλογής στον χάρτη
    private List<Seat> getSelectedSeats() {
        return Data.getSeats().stream()
                .filter(seat -> selectedSeatIds.contains(seat.getId()))
                .toList();
    }

    private void renderSuggestions() {
        Performance performance = SessionState.getSelectedPerformance();
        String persona = SessionState.getCurrentUser().getPersona();
        criteriaLabel.setText(persona.equals("premium")
                ? "Ορατότητα › Άνεση › Χαμηλή τιμή"
                : "Χαμηλή τιμή › Ορατότητα › Άνεση");

        List<Suggestion> suggestions = SeatSuggester
                .suggest(persona, ticketCount.get(), Data.getSeats(), performance.getPrices())
                .stream()
                .filter(suggestion -> !suggestion.seatsList().isEmpty())   // κανόνες που δεν βρήκαν θέσεις
                .toList();

        suggestionList.getChildren().clear();
        for (int i = 0; i < suggestions.size(); i++)
            suggestionList.getChildren().add(buildSuggestionCard(i + 1, suggestions.get(i), performance.getPrices()));

        if (suggestions.isEmpty()) {
            Label empty = new Label("Δεν βρέθηκαν διαθέσιμες θέσεις για " + ticketCount.get() + " εισιτήρια.");
            empty.getStyleClass().addAll("meta", "subtle");
            empty.setWrapText(true);
            suggestionList.getChildren().add(empty);
        }

        highlightSuggestedSeats(suggestions);
    }

    // Κάθε πρόταση σπάει σε τμήματα διπλανών θέσεων:
    //  - τμήμα 2+ θέσεων -> ένα πλαίσιο + ένα badge για όλο το τμήμα (στο overlay)
    //  - μεμονωμένη θέση -> πλαίσιο + badge πάνω στη θέση
    // Η απόχρωση (rank-1/2/3) ξεχωρίζει τις προτάσεις μεταξύ τους.
    private void highlightSuggestedSeats(List<Suggestion> suggestions) {
        Map<String, SeatMark> singleSeatMarks = new HashMap<>();
        List<SeatMark> runs = new ArrayList<>();

        for (int i = 0; i < suggestions.size(); i++) {
            Suggestion suggestion = suggestions.get(i);
            String icon = styleOf(suggestion).icon();

            for (List<Seat> run : seperateGroupedSeats(suggestion.seatsList())) {
                SeatMark mark = new SeatMark(run, icon, i + 1);
                if (run.size() > 1) runs.add(mark);
                else singleSeatMarks.put(run.get(0).getId(), mark);
            }
        }

        outlineGroups = runs;
        Platform.runLater(this::drawGroupOutlines);   // μετά το layout, για σωστές συντεταγμένες

        seatButtons.forEach((seatId, seat) -> {
            Label badge = suggestedBadges.get(seatId);
            seat.getStyleClass().remove("recommended");
            seat.getStyleClass().removeAll(RANK_CLASSES);
            badge.getStyleClass().removeAll(RANK_CLASSES);

            SeatMark mark = singleSeatMarks.get(seatId);
            if (mark == null) {
                Utils.hideNode(badge);
                return;
            }

            seat.getStyleClass().addAll("recommended", rankClass(mark.rank()));
            badge.getStyleClass().add(rankClass(mark.rank()));
            ((FontIcon) badge.getGraphic()).setIconLiteral(mark.icon());
            Utils.showNode(badge);
        });
    }

    private VBox buildSuggestionCard(int rank, Suggestion suggestion, Map<String, Integer> zonePrices) {
        List<Seat> seats = suggestion.seatsList();
        int total = seats.stream().mapToInt(seat -> zonePrices.get(seat.getZone())).sum();

        RuleStyle style = styleOf(suggestion);

        // 1. Τίτλος: badge + όνομα κανόνα, σε όλο το πλάτος της κάρτας
        Label titleLabel = new Label(style.label());
        titleLabel.getStyleClass().add("section-label");
        titleLabel.setWrapText(true);   // fallback αν δεν χωράει, αντί για "..."
        Label cardBadge = createBadge(style.icon());   // ίδιο badge (εικονίδιο + απόχρωση) με τον χάρτη
        cardBadge.getStyleClass().add(rankClass(rank));
        HBox titleRow = new HBox(8, cardBadge, titleLabel);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        // 2. Θέσεις: ένα tag ανά θέση
        FlowPane seatTags = new FlowPane(6, 6);
        seatTags.setAlignment(Pos.CENTER_LEFT);
        seatTags.setRowValignment(VPos.CENTER);
        for (Seat seat : seats) {
            Label tag = new Label(seat.getRow() + seat.getNumber());
            tag.getStyleClass().add("seat-tag");
            seatTags.getChildren().add(tag);
        }

        // 3. Scores: κάθε score είναι ο μέσος όρος όλων των θέσεων της πρότασης, σε κλίμακα 1-5
        double avgPrice = seats.stream()
                .mapToDouble(seat -> 1 + 4 * SeatSuggester.priceScore(seat, zonePrices))   // 0..1 -> 1..5
                .average().orElse(0);
        double avgVisibility = seats.stream().mapToInt(Seat::getVisibility).average().orElse(0);
        double avgComfort = seats.stream().mapToInt(Seat::getComfort).average().orElse(0);
        HBox scores = new HBox(
                buildScore("Τιμή", avgPrice),
                buildScore("Ορατότητα", avgVisibility),
                buildScore("Άνεση", avgComfort));
        scores.getStyleClass().add("suggestion-scores");
        scores.getChildren().forEach(score -> HBox.setHgrow(score, Priority.ALWAYS));   // ίσες στήλες

        // 4. Footer: σύνολο αριστερά, ενέργεια δεξιά (το βλέμμα τελειώνει στο κουμπί)
        Label totalValue = new Label("€" + total);
        totalValue.getStyleClass().add("h3");
        Label totalCaption = new Label("σύνολο");
        totalCaption.getStyleClass().add("tiny");
        HBox totalBox = new HBox(6, totalValue, totalCaption);
        totalBox.setAlignment(Pos.BASELINE_LEFT);

        Button choose = new Button("Επιλογή");
        choose.getStyleClass().add("btn-xs");
        choose.setOnAction(event -> onChooseSuggestion(seats));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(totalBox, spacer, choose);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("suggestion-footer");

        VBox card = new VBox(titleRow, seatTags, scores, footer);
        card.getStyleClass().addAll("box", "suggestion");
        return card;
    }

    private void onChooseSuggestion(List<Seat> seats) {
        // η πρόταση αντικαθιστά την τρέχουσα επιλογή
        for (String seatId : selectedSeatIds) seatButtons.get(seatId).setSelected(false);
        selectedSeatIds.clear();

        for (Seat suggestedSeat : seats) {
            String seatId = suggestedSeat.getId();
            ToggleButton seat = seatButtons.get(seatId);
            if (!isBookable(seat)) continue;
            seat.setSelected(true);
            selectedSeatIds.add(seatId);
        }

        Utils.hideNode(ticketCountError);
    }

    private void collectSeats(Showing showing) {
        Cursor reservedCursor = loadReservedCursor();
        Set<String> reservedIds = new HashSet<>(showing.getReserved());

        for (Node node : List.copyOf(seatRows.lookupAll(".seat"))) {
            ToggleButton seat = (ToggleButton) node;
            String seatId = (String) seat.getUserData();
            seatButtons.put(seatId, seat);
            suggestedBadges.put(seatId, attachBadge(seat));

            if (reservedIds.contains(seatId)) {
                if (!seat.getStyleClass().contains("reserved")) seat.getStyleClass().add("reserved");
                seat.setGraphic(new FontIcon("fas-times"));
            } else {
                seat.getStyleClass().remove("reserved");
                seat.setGraphic(null);
            }

            seat.hoverProperty().addListener((obs, wasHovered, hovered) -> {
                if (hovered) showSeatInfo(seat);
                else seatInfo.setVisible(false);
            });

            // custom cursor στο hover πάνω από κρατημένες θέσεις και hand στις ελεύθερες
            if (isBookable(seat)) seat.setCursor(Cursor.HAND);
            else if (reservedCursor != null) seat.setCursor(reservedCursor);
        }
    }

    // Γεμίζει και εμφανίζει την κάρτα λεπτομερειών κάτω από τον χάρτη
    private void showSeatInfo(ToggleButton button) {
        String seatId = (String) button.getUserData();
        Seat seat = Data.getSeats().stream()
                .filter(s -> s.getId().equals(seatId))
                .findFirst().orElse(null);
        if (seat == null) return;

        int price = SessionState.getSelectedPerformance().getPrices().get(seat.getZone());
        String zoneText = describeZones(List.of(seat)) + " • €" + price;
        if (!isBookable(button)) zoneText += " • Κρατημένη";

        seatInfoTitle.setText("Θέση " + seatId);
        seatInfoZone.setText(zoneText);
        seatInfoMetrics.getChildren().setAll(
                buildMetric("far-eye", "Ορατότητα", seat.getVisibility()),
                buildMetric("fas-chair", "Άνεση", seat.getComfort()),
                buildMetric("fas-chalkboard-teacher", "Απόσταση από σκηνή", distanceScore(seat)),
                buildMetric("fas-walking", "Πρόσβαση", seat.getAccess())
        );
        seatInfo.setVisible(true);
    }

    // Τα μέτρα σε κλίμακα 1-5: η κοντινότερη στη σκηνή σειρά παίρνει 5, η μακρινότερη 1
    private static int distanceScore(Seat seat) {
        DoubleSummaryStatistics range = Data.getSeats().stream()
                .mapToDouble(Seat::getDistance)
                .summaryStatistics();
        double span = range.getMax() - range.getMin();
        if (span == 0) return 5;
        return (int) Math.round(5 - 4 * (seat.getDistance() - range.getMin()) / span);
    }

    // Μια στήλη της κάρτας: εικονίδιο + όνομα, και από κάτω οι κουκκίδες με το x/5
    private static VBox buildMetric(String iconLiteral, String name, int score) {
        Label label = new Label(name, new FontIcon(iconLiteral));

        Label value = new Label(score + "/5");
        value.getStyleClass().add("tiny");
        HBox dots = buildDots(score);
        dots.getChildren().add(value);

        VBox metric = new VBox(label, dots);
        metric.getStyleClass().add("seat-metric");
        HBox.setHgrow(metric, Priority.ALWAYS);
        metric.setPrefWidth(0);                   // ίσες στήλες, ανεξάρτητα από το μήκος της ετικέτας
        metric.setMaxWidth(Double.MAX_VALUE);
        return metric;
    }

    // Στοιχεία παράστασης + thumbnail στο πάνω section
    private void fillPerformanceSection(Performance performance, Showing showing) {
        if (performance == null) return;

        titleLabel.setText(performance.getTitle());
        genreChip.setText(performance.getGenre());
        venueLabel.setText(performance.getVenue());
        hallLabel.setText(performance.getHall());
        durationLabel.setText(performance.getDuration());

        // οι τιμές των ζωνών στον χάρτη αλλάζουν ανά παράσταση (userData = zone id)
        for (Node node : seatRows.lookupAll(".zone-price")) {
            Label priceLabel = (Label) node;
            priceLabel.setText("€" + performance.getPrices().get((String) priceLabel.getUserData()) + " / θέση");
        }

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

    // Ζωγραφίζει ένα διακεκομμένο πλαίσιο γύρω από όλες τις θέσεις κάθε ομάδας
    // (καμπυλωτό όπως οι σειρές, δες ArcGeometry.outline)
    private void drawGroupOutlines() {
        groupOverlay.getChildren().clear();
        if (outlineGroups.isEmpty() || seatRows.getChildren().isEmpty()) return;

        // η μέση της αίθουσας, μετρημένη πάνω στο overlay
        Region firstRow = (Region) seatRows.getChildren().get(0);
        double axis = groupOverlay.sceneToLocal(firstRow.localToScene(firstRow.getWidth() / 2, 0)).getX();

        for (SeatMark mark : outlineGroups) {
            Point2D center = ArcGeometry.centerFor(centerInOverlay(seatButtons.get(mark.seats().get(0).getId())), axis);

            // οι 4 γωνίες κάθε θέσης της ομάδας, μετά το γείρε/ανέβα
            List<Point2D> corners = new ArrayList<>();
            for (Seat seat : mark.seats()) {
                ToggleButton button = seatButtons.get(seat.getId());
                Bounds local = button.getLayoutBounds();
                for (double x : new double[]{local.getMinX(), local.getMaxX()})
                    for (double y : new double[]{local.getMinY(), local.getMaxY()})
                        corners.add(groupOverlay.sceneToLocal(button.localToScene(x, y)));
            }
            ArcGeometry.Span seatsSpan = ArcGeometry.spanOf(center, corners);

            Path outline = ArcGeometry.outline(center, seatsSpan.grow(OUTLINE_PADDING));
            outline.getStyleClass().addAll("rec-group", rankClass(mark.rank()));
            outline.setManaged(false);   // το Pane δεν το μετακινεί/αλλάζει μέγεθος μόνο του

            Label badge = createBadge(mark.icon());
            badge.getStyleClass().add(rankClass(mark.rank()));
            badge.setManaged(false);
            groupOverlay.getChildren().addAll(outline, badge);

            outline.applyCss();
            badge.applyCss();   // μόνο αφού μπει στη σκηνή φορτώνει το CSS και ξέρουμε το μέγεθός του
            badge.autosize();
            // ίδια θέση με το badge μιας μεμονωμένης θέσης: πάνω δεξιά, BADGE_OFFSET έξω από τη γωνία της τελευταίας θέσης
            double badgeAngle = seatsSpan.toAngle() + (BADGE_OFFSET - badge.getWidth() / 2) / seatsSpan.inner();
            Point2D badgeCenter = ArcGeometry.pointAt(center, badgeAngle,
                    seatsSpan.inner() - BADGE_OFFSET + badge.getHeight() / 2);
            badge.relocate(badgeCenter.getX() - badge.getWidth() / 2, badgeCenter.getY() - badge.getHeight() / 2);
            badge.setRotate(-Math.toDegrees(badgeAngle));   // να γέρνει όπως και οι θέσεις εκεί
        }
    }

    // Στο FXML οι σειρές είναι ίσιες. Εδώ κάθε θέση (μαζί με το badge της) ανεβαίνει και γέρνει όσο πιο
    // μακριά είναι από τη μέση, για να βγει το αμφιθέατρο. Το translate/rotate δεν χαλάει το layout.
    private void bendRows() {
        for (Node rowNode : seatRows.getChildren()) {
            HBox row = (HBox) rowNode;
            double axis = row.getWidth() / 2;   // η μέση, αφού η σειρά είναι συμμετρική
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

            // το "Ζώνη Χ" να είναι στο ύψος της πρώτης θέσης της σειράς
            for (Node cell : row.getChildren())
                if (cell instanceof VBox) cell.setTranslateY(-outerLift);
        }
    }

    // Μια γραμμή κάτω από κάθε ζώνη, με την ίδια καμπύλη με τις σειρές ώστε να μην πλησιάζει τις θέσεις στις άκρες
    private void drawZoneBands() {
        zoneBands.getChildren().clear();
        List<HBox> rows = seatRows.getChildren().stream().map(HBox.class::cast).toList();
        if (rows.isEmpty()) return;

        double originX = seatRows.getLayoutX() - zoneBands.getLayoutX();
        double originY = seatRows.getLayoutY() - zoneBands.getLayoutY();
        double axis = originX + rows.get(0).getLayoutX() + rows.get(0).getWidth() / 2;

        // πού πέφτει η γραμμή στη μέση: πριν από κάθε σειρά που ξεκινάει νέα ζώνη και κάτω από την τελευταία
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

    // [E5, F2, F3] -> [[E5], [F2, F3]]: οι συνεχόμενες θέσεις της ίδιας σειράς μένουν μαζί
    private static List<List<Seat>> seperateGroupedSeats(List<Seat> seats) {
        List<Seat> sorted = new ArrayList<>(seats);
        sorted.sort(Comparator.comparing(Seat::getRow).thenComparingInt(Seat::getNumber));

        List<List<Seat>> runs = new ArrayList<>();
        List<Seat> currentRun = new ArrayList<>();

        for (Seat seat : sorted) {
            if (!currentRun.isEmpty()) {
                Seat previous = currentRun.get(currentRun.size() - 1);
                boolean continuesRun = previous.getRow().equals(seat.getRow())
                        && seat.getNumber() == previous.getNumber() + 1;

                if (!continuesRun) {
                    runs.add(currentRun);
                    currentRun = new ArrayList<>();
                }
            }
            currentRun.add(seat);
        }
        if (!currentRun.isEmpty()) runs.add(currentRun);

        // [[B4, B5], [C4, C5]] -> [[B4, B5, C4, C5]]: ένα μπλοκ 2 σειρών παίρνει ένα κοινό πλαίσιο
        List<List<Seat>> merged = new ArrayList<>();
        for (List<Seat> run : runs) {
            if (!merged.isEmpty()) {
                List<Seat> previous = merged.get(merged.size() - 1);
                List<Seat> combined = new ArrayList<>(previous);
                combined.addAll(run);
                if (previous.size() == run.size() && SeatSuggester.areSeatsTogether(combined)) {
                    merged.set(merged.size() - 1, combined);
                    continue;
                }
            }
            merged.add(run);
        }
        return merged;
    }

    private Point2D centerInOverlay(ToggleButton seat) {
        Bounds local = seat.getLayoutBounds();
        return groupOverlay.sceneToLocal(seat.localToScene(local.getCenterX(), local.getCenterY()));
    }

    private static Label attachBadge(ToggleButton seat) {
        HBox row = (HBox) seat.getParent();
        StackPane wrapper = new StackPane();
        row.getChildren().set(row.getChildren().indexOf(seat), wrapper);
        wrapper.getChildren().add(seat);

        Label badge = createBadge("fas-star");   // το εικονίδιο αλλάζει ανά πρόταση
        badge.getStyleClass().add("on-seat");
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        Utils.hideNode(badge);
        wrapper.getChildren().add(badge);

        return badge;
    }

    private boolean isBookable(ToggleButton seat) {
        return !seat.getStyleClass().contains("reserved");
    }

    private void showTicketCountError(String message) {
        ticketCountError.setText(message);
        Utils.showTemporaryErrorNode(ticketCountError);
    }

    private static String describeZones(List<Seat> seats) {
        return seats.stream()
                .map(Seat::getZone)
                .distinct()
                .map(zoneId -> Data.getZones().stream()
                        .filter(zone -> zone.getId().equals(zoneId))
                        .map(Zone::getName)
                        .findFirst().orElse(zoneId))
                .collect(Collectors.joining(" + "));
    }

    private static VBox buildScore(String name, double average) {
        Label label = new Label(name);
        label.getStyleClass().add("tiny");

        VBox score = new VBox(label, buildDots(Math.round(average * 2) / 2.0));   // στρογγυλοποίηση στο κοντινότερο 0.5
        score.getStyleClass().add("score");
        return score;
    }

    // 5 κουκκίδες, με τις πρώτες filled γεμάτες (π.χ. 3.5 -> 3 γεμάτες + 1 μισή)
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

    // Custom cursor για τις reserved θέσεις
    private static Cursor loadReservedCursor() {
        var url = SeatMapController.class.getResource("/tech/andreaskapsalis/theasis/images/utils/cursor.png");
        if (url == null) return null;

        Image image = new Image(url.toExternalForm(), 32, 32, true, true);
        return new ImageCursor(image, 16, 16);
    }

    private static double centerX(Node node) {
        return node.getLayoutX() + node.getLayoutBounds().getWidth() / 2;
    }

    //  χρυσό badge με εικονίδιο (για το seatmap και το sidebar δεξιά)
    private static Label createBadge(String iconLiteral) {
        Label badge = new Label();
        badge.setGraphic(new FontIcon(iconLiteral));
        badge.getStyleClass().add("suggestion-badge");
        badge.setMouseTransparent(true);
        return badge;
    }

    private static RuleStyle styleOf(Suggestion suggestion) {
        return RULE_STYLES.get(suggestion.name());
    }

    private static String rankClass(int rank) {
        return "rank-" + rank;
    }
}
