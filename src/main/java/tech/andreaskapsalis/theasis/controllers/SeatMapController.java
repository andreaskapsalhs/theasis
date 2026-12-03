package tech.andreaskapsalis.theasis.controllers;

import static tech.andreaskapsalis.theasis.app.seatmap.SeatMapRenderer.buildMetric;
import static tech.andreaskapsalis.theasis.app.seatmap.SeatMapRenderer.buildSuggestionCard;
import static tech.andreaskapsalis.theasis.app.seatmap.SeatMapRenderer.iconOf;
import static tech.andreaskapsalis.theasis.app.seatmap.SeatSuggester.distanceScore;
import static tech.andreaskapsalis.theasis.app.seatmap.SeatSuggester.separateGroupedSeats;

import java.net.URL;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.seatmap.SeatMapRenderer;
import tech.andreaskapsalis.theasis.app.seatmap.SeatMapRenderer.SeatMark;
import tech.andreaskapsalis.theasis.app.seatmap.SeatSuggester;
import tech.andreaskapsalis.theasis.app.seatmap.SeatSuggester.Suggestion;
import tech.andreaskapsalis.theasis.app.utils.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Seat;
import tech.andreaskapsalis.theasis.data.Showing;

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
    private ScrollPane mapScroll;

    @FXML
    private VBox seatMap;

    @FXML
    private VBox mapColumn;

    @FXML
    private VBox seatRows;

    @FXML
    private Pane groupOverlay;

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

    @FXML
    private Button clearBtn;

    // Κάτω από αυτό τα νούμερα των θέσεων δεν διαβάζονται (16px * 0.65 ≈ 10px), οπότε ο χάρτης κάνει scroll
    private static final double MIN_MAP_SCALE = 0.65;

    private static final int MIN_TICKETS = 1;
    private static final int MAX_TICKETS = 4;
    private int ticketCount = 1;

    private final Map<String, ToggleButton> seatButtons = new LinkedHashMap<>();
    private final Set<String> selectedSeatIds = new LinkedHashSet<>();
    private SeatMapRenderer renderer;

    @FXML
    private void initialize() {
        Showing showing = SessionState.getSelectedShowing();
        fillPerformanceSection(SessionState.getSelectedPerformance(), showing);
        collectSeats(showing);

        // ώστε να μην αλλάζει το ύψος τους στο hover
        showSeatInfo(seatButtons.values().iterator().next());
        seatInfo.setOpacity(0);

        renderer = new SeatMapRenderer(seatRows, zoneBands, groupOverlay, seatButtons);
        renderer.watchLayout();

        // Το scale δεν αλλάζει τα boundsInLocal του mapColumn, οπότε δεν υπάρχει loop με τους listeners
        mapScroll.viewportBoundsProperty().addListener(o -> fitMapToViewport());
        mapColumn.boundsInLocalProperty().addListener(o -> fitMapToViewport());

        List<Seat> previousSeats = SessionState.getSelectedSeats();
        if (previousSeats.isEmpty()) {
            setTicketCount(1);
        } else {
            // κράτα τα selected seats και ας κάνει back ο user
            setTicketCount(previousSeats.size());
            chooseSuggestion(previousSeats);
        }
    }

    /**
     * Μικραίνει τον χάρτη (μαζί με τις λεπτομέρειες θέσης) ώστε να χωράει ολόκληρος στο ορατό μέρος,
     * χωρίς να τον μεγαλώνει πάνω από το φυσικό του μέγεθος ή να τον μικραίνει κάτω από το MIN_MAP_SCALE.
     */
    private void fitMapToViewport() {
        Bounds viewport = mapScroll.getViewportBounds();
        // boundsInLocal και όχι layoutBounds: περιλαμβάνει και τη σκιά της κάρτας, που πιάνει χώρο στο Group
        Bounds natural = mapColumn.getBoundsInLocal();
        if (natural.getWidth() <= 0 || natural.getHeight() <= 0) return;

        Insets padding = seatMap.getPadding();
        double availableWidth = viewport.getWidth() - padding.getLeft() - padding.getRight();
        double availableHeight = viewport.getHeight() - padding.getTop() - padding.getBottom();

        double fit = Math.min(availableWidth / natural.getWidth(), availableHeight / natural.getHeight());
        double scale = Math.max(MIN_MAP_SCALE, Math.min(1, fit));
        mapColumn.setScaleX(scale);
        mapColumn.setScaleY(scale);
    }

    private void setTicketCount(int count) {
        ticketCount = count;
        countLabel.setText(String.valueOf(ticketCount));
        Utils.hideNode(ticketCountError);
        renderSuggestions();
        updateSummary();
    }

    // καλείται κάθε φορά που αλλάζουν οι θέσεις ή τα εισιτήρια
    private void updateSummary() {
        List<Seat> seats = getSelectedSeats();
        SessionState.setSelectedSeats(seats);

        // το μήνυμα "δεν έχεις επιλέξει θέσεις" φαίνεται μόνο όσο η επιλογή είναι άδεια
        boolean noSeats = selectedSeatIds.isEmpty();
        chipPane.setVisible(noSeats);
        chipPane.setManaged(noSeats);
        clearBtn.setDisable(noSeats);

        continueBtn.setDisable(selectedSeatIds.size() != ticketCount);
        totalLabel.setText("€" + SessionState.getSelectedPerformance().getTotalTicketsPrice(seats));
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
            // όταν έχουμε 1 ticket να αποεπιλέγει το παλιό και να το αντικαθιστά με το νέο
            if (selectedSeatIds.size() == 1 && ticketCount == 1) {
                clearSelection();
                selectedSeatIds.add(seatId);
            } else if (selectedSeatIds.size() >= ticketCount) {
                seat.setSelected(false);
                Utils.showError(
                        seat.getScene().getWindow(),
                        "Δεν γίνεται να επιλέξεις αυτή τη θέση!",
                        "Έχεις ήδη επιλέξει " + ticketCount
                                + " θέση/εις. Αφαίρεσε μία ή αύξησε τον αριθμό εισιτηρίων.");

                return;
            }
            selectedSeatIds.add(seatId);
        } else {
            selectedSeatIds.remove(seatId);
        }

        Utils.hideNode(ticketCountError);
        updateSummary();
    }

    @FXML
    private void onIncrease() {
        if (ticketCount < MAX_TICKETS) setTicketCount(ticketCount + 1);
        else showTicketCountError("Μέγιστος αριθμός εισιτηρίων: " + MAX_TICKETS + ".");
    }

    @FXML
    private void onDecrease() {
        if (ticketCount > MIN_TICKETS) {
            setTicketCount(ticketCount - 1);
            // αν περισσεύουν θέσεις, φεύγει μόνο η τελευταία που επιλέχθηκε (γι'αυτό και η μετατροπή του
            // selectedSeatIds σε LinkedHashSet)
            if (selectedSeatIds.size() > ticketCount) {
                String lastSeatId = null;
                for (String seatId : selectedSeatIds) lastSeatId = seatId;
                seatButtons.get(lastSeatId).setSelected(false);
                selectedSeatIds.remove(lastSeatId);
                updateSummary();
            }
        } else showTicketCountError("Επίλεξε τουλάχιστον " + MIN_TICKETS + " εισιτήριο.");
    }

    @FXML
    private void onClearSelection() {
        Utils.hideNode(ticketCountError);
        clearSelection();
    }

    @FXML
    private void onBack() {
        SceneManager.showScene("details");
    }

    @FXML
    private void onContinue() {
        SceneManager.showScene("checkout");
    }

    private List<Seat> getSelectedSeats() {
        return Data.getSeats().stream()
                .filter(seat -> selectedSeatIds.contains(seat.getId()))
                .toList();
    }

    private void clearSelection() {
        for (String seatId : selectedSeatIds) {
            seatButtons.get(seatId).setSelected(false);
        }

        selectedSeatIds.clear();
        updateSummary();
    }

    private void renderSuggestions() {
        Performance performance = SessionState.getSelectedPerformance();
        String persona = SessionState.getCurrentUser().getPersona();
        criteriaLabel.setText(
                persona.equals("premium") ? "Ορατότητα > Άνεση > Χαμηλή τιμή" : "Χαμηλή τιμή > Ορατότητα > Άνεση");

        List<Suggestion> suggestions =
                SeatSuggester.suggest(persona, ticketCount, Data.getSeats(), performance.getPrices()).stream()
                        .filter(suggestion -> !suggestion.seatsList().isEmpty())
                        .toList();

        suggestionList.getChildren().clear();
        for (int i = 0; i < suggestions.size(); i++)
            suggestionList
                    .getChildren()
                    .add(buildSuggestionCard(i + 1, suggestions.get(i), performance.getPrices(), this));

        if (suggestions.isEmpty()) {
            Label empty = new Label("Δεν βρέθηκαν διαθέσιμες θέσεις για " + ticketCount + " εισιτήρια.");
            empty.getStyleClass().addAll("meta", "subtle");
            empty.setWrapText(true);
            suggestionList.getChildren().add(empty);
        }

        highlightSuggestedSeats(suggestions);
    }

    // Κάθε πρόταση σπάει σε groups διπλανών θέσεων και το κάθε group παίρνει πλαίσιο + badge
    private void highlightSuggestedSeats(List<Suggestion> suggestions) {
        List<SeatMark> marks = new ArrayList<>();
        for (int i = 0; i < suggestions.size(); i++) {
            String icon = iconOf(suggestions.get(i));
            for (List<Seat> group : separateGroupedSeats(suggestions.get(i).seatsList())) {
                marks.add(new SeatMark(group, icon, i + 1));
            }
        }
        renderer.showGroupOutlines(marks);
    }

    public void chooseSuggestion(List<Seat> seats) {
        // η πρόταση αντικαθιστά την τρέχουσα επιλογή
        clearSelection();

        for (Seat suggestedSeat : seats) {
            String seatId = suggestedSeat.getId();
            ToggleButton seat = seatButtons.get(seatId);
            if (!isBookable(seat)) continue;
            seat.setSelected(true);
            selectedSeatIds.add(seatId);
        }

        Utils.hideNode(ticketCountError);
        updateSummary();
    }

    private void collectSeats(Showing showing) {
        Cursor reservedCursor = loadReservedCursor();
        Set<String> reservedIds = new HashSet<>(showing.getReserved());

        for (Node node : new ArrayList<>(seatRows.lookupAll(".seat"))) {
            ToggleButton seat = (ToggleButton) node;
            String seatId = (String) seat.getUserData();
            seatButtons.put(seatId, seat);

            if (reservedIds.contains(seatId)) {
                seat.getStyleClass().add("reserved");
                seat.setGraphic(new FontIcon("fas-times"));
            }

            seat.hoverProperty().addListener((obs, wasHovered, hovered) -> {
                if (hovered) showSeatInfo(seat);
                // για να μην ξεπηδάει το seatmap container κάθε φορά που εμφανίζεται/κρύβεται το seat info container
                else seatInfo.setOpacity(0);
            });

            // custom cursor στο hover πάνω από κρατημένες θέσεις και hand στις ελεύθερες
            if (isBookable(seat)) seat.setCursor(Cursor.HAND);
            else seat.setCursor(reservedCursor);
        }
    }

    private void showSeatInfo(ToggleButton button) {
        String seatId = (String) button.getUserData();
        // Είναι στημένο να μην είναι null οπότε δεν χρειαζόμαστε null safety για το demo
        Seat seat = Data.getSeats().stream()
                .filter(s -> s.getId().equals(seatId))
                .findFirst()
                .orElse(null);

        int price = SessionState.getSelectedPerformance().getPrices().get(seat.getZone());
        String zoneText = Data.getZoneName(seat.getZone()) + " | €" + price;
        if (!isBookable(button)) zoneText += " | Κρατημένη";

        seatInfoTitle.setText("Θέση " + seatId);
        seatInfoZone.setText(zoneText);
        seatInfoMetrics
                .getChildren()
                .setAll(
                        buildMetric("far-eye", "Ορατότητα", seat.getVisibility()),
                        buildMetric("fas-chair", "Άνεση", seat.getComfort()),
                        buildMetric("fas-chalkboard-teacher", "Απόσταση από σκηνή", distanceScore(seat)),
                        buildMetric("fas-walking", "Πρόσβαση", seat.getAccess()));
        seatInfo.setOpacity(1);
    }

    private void fillPerformanceSection(Performance performance, Showing showing) {
        titleLabel.setText(performance.getTitle());
        genreChip.setText(performance.getGenre());
        venueLabel.setText(performance.getVenue());
        hallLabel.setText(performance.getHall());
        durationLabel.setText(performance.getDuration());

        for (Node node : seatRows.lookupAll(".zone-price")) {
            Label priceLabel = (Label) node;
            priceLabel.setText("€" + performance.getPrices().get((String) priceLabel.getUserData()) + " / θέση");
        }

        dateLabel.setText(showing.getDate());
        timeLabel.setText(showing.getTime());

        Utils.fitCover(thumbBox, thumbImage, Utils.loadThumbnail(performance.getId()), 4);
    }

    private boolean isBookable(ToggleButton seat) {
        return !seat.getStyleClass().contains("reserved");
    }

    private void showTicketCountError(String message) {
        ticketCountError.setText(message);
        Utils.showTemporaryErrorNode(ticketCountError);
    }

    // Custom cursor για τις reserved θέσεις
    private static Cursor loadReservedCursor() {
        URL url = SeatMapController.class.getResource("/tech/andreaskapsalis/theasis/images/utils/cursor.png");
        Image image = new Image(url.toExternalForm(), 32, 32, true, true);
        return new ImageCursor(image, 16, 16);
    }
}
