package tech.andreaskapsalis.theasis.controllers;

import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.utils.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Seat;
import tech.andreaskapsalis.theasis.data.Showing;

public class ConfirmationController {
    private static final int TICKET_COLUMNS = 2;

    @FXML
    private Label emailLabel;

    @FXML
    private StackPane thumbBox;

    @FXML
    private ImageView thumbImage;

    @FXML
    private Label titleLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label timeLabel;

    @FXML
    private Label venueLabel;

    @FXML
    private Label hallLabel;

    @FXML
    private Label ticketCountLabel;

    @FXML
    private GridPane ticketGrid;

    @FXML
    private Label totalLabel;

    @FXML
    private void initialize() {
        Performance performance = SessionState.getSelectedPerformance();
        Showing showing = SessionState.getSelectedShowing();
        List<Seat> seats = SessionState.getSelectedSeatsBasket();

        emailLabel.setText(
                "Τα εισιτήρια στάλθηκαν στο " + SessionState.getCurrentUser().getEmail() + "!");

        titleLabel.setText(performance.getTitle());
        dateLabel.setText(showing.getDate());
        timeLabel.setText(showing.getTime());
        venueLabel.setText(performance.getVenue());
        hallLabel.setText(performance.getHall());

        Utils.fitCover(thumbBox, thumbImage, Utils.loadThumbnail(performance.getId()), 4);

        ticketCountLabel.setText(seats.size() == 1 ? "1 εισιτήριο" : seats.size() + " εισιτήρια");
        totalLabel.setText("€" + performance.getTotalTicketsPrice(seats));
        renderTicketGrid();
    }

    private void renderTicketGrid() {
        List<Seat> seats = SessionState.getSelectedSeatsBasket();

        ticketGrid.getChildren().clear();
        for (int i = 0; i < seats.size(); i++) {
            ticketGrid.add(buildTicket(seats.get(i)), i % TICKET_COLUMNS, i / TICKET_COLUMNS);
        }

        // αν είναι μονός ο αριθμός, το τελευταίο το κεντράρουμε
        if (seats.size() % TICKET_COLUMNS != 0)
            centerInRow(ticketGrid.getChildren().get(seats.size() - 1));
    }

    private void centerInRow(Node node) {
        HBox ticket = (HBox) node;
        GridPane.setColumnSpan(ticket, TICKET_COLUMNS);
        GridPane.setHalignment(ticket, HPos.CENTER);
        ticketGrid
                .widthProperty()
                .addListener((obs, oldW, newW) ->
                        ticket.setMaxWidth((newW.doubleValue() - ticketGrid.getHgap()) / TICKET_COLUMNS));
    }

    private static HBox buildTicket(Seat seat) {
        Performance performance = SessionState.getSelectedPerformance();

        Label glyph = buildLabel(seat.getRow() + seat.getNumber(), "seat-glyph");

        VBox body = new VBox(
                buildLabel("Σειρά " + seat.getRow() + ", Θέση " + seat.getNumber(), "title"),
                buildLabel(Data.getZoneName(seat.getZone()), "meta"));
        body.getStyleClass().add("ticket-body");
        HBox.setHgrow(body, Priority.ALWAYS);

        Label price = buildLabel("€" + performance.getPrices().get(seat.getZone()), "ticket-price");

        HBox ticket = new HBox(glyph, body, price);
        ticket.getStyleClass().add("ticket");
        return ticket;
    }

    private static Label buildLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    @FXML
    private void onHome() {
        SceneManager.showScene("homepage");
    }
}
