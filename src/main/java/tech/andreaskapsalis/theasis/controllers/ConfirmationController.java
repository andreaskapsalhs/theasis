package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.Performance;
import tech.andreaskapsalis.theasis.data.Seat;
import tech.andreaskapsalis.theasis.data.Showing;

import java.util.List;

public class ConfirmationController {
    private static final int TICKET_COLUMNS = 2;   // ίδιο με τα columnConstraints του FXML

    @FXML private Label emailLabel;
    @FXML private StackPane thumbBox;
    @FXML private ImageView thumbImage;
    @FXML private Label titleLabel;
    @FXML private Label dateLabel;
    @FXML private Label timeLabel;
    @FXML private Label venueLabel;
    @FXML private Label hallLabel;
    @FXML private Label ticketCountLabel;
    @FXML private GridPane ticketGrid;
    @FXML private Label totalLabel;

    @FXML
    private void initialize() {
        Performance performance = SessionState.getSelectedPerformance();
        Showing showing = SessionState.getSelectedShowing();
        List<Seat> seats = SessionState.getSelectedSeatsBasket();

        emailLabel.setText("Τα εισιτήρια στάλθηκαν στο " + SessionState.getCurrentUser().getEmail() + "!");

        // η παράσταση εμφανίζεται μία φορά, στην κορυφή της κάρτας (όχι σε κάθε εισιτήριο)
        titleLabel.setText(performance.getTitle());
        dateLabel.setText(showing.getDate());
        timeLabel.setText(showing.getTime());
        venueLabel.setText(performance.getVenue());
        hallLabel.setText(performance.getHall());

        Image thumbnail = Utils.loadThumbnail(performance.getId());
        if (thumbnail != null) Utils.fitCover(thumbBox, thumbImage, thumbnail, 4);   // ίδιο radius με το .rounded (4)

        ticketCountLabel.setText(seats.size() == 1 ? "1 εισιτήριο" : seats.size() + " εισιτήρια");
        totalLabel.setText("€" + performance.getTotalTicketsPrice(seats));
        renderTicketGrid();
    }

    private void renderTicketGrid() {
        List<Seat> seats = SessionState.getSelectedSeatsBasket();

        ticketGrid.getChildren().clear();   // φεύγουν τα placeholder εισιτήρια του FXML
        for (int i = 0; i < seats.size(); i++) {
            ticketGrid.add(buildTicket(seats.get(i)), i % TICKET_COLUMNS, i / TICKET_COLUMNS);
        }

        // σε μονό αριθμό το τελευταίο μένει μόνο του στη γραμμή
        if (seats.size() % TICKET_COLUMNS != 0) centerInRow(ticketGrid.getChildren().get(seats.size() - 1));
    }

    private void centerInRow(Node node) {
        HBox ticket = (HBox) node;
        GridPane.setColumnSpan(ticket, TICKET_COLUMNS);
        GridPane.setHalignment(ticket, HPos.CENTER);
        ticket.maxWidthProperty().bind(ticketGrid.widthProperty().subtract(ticketGrid.getHgap()).divide(TICKET_COLUMNS));
    }

    // [E2]  Σειρά E · Θέση 2     €9
    //       Ζώνη Γ
    private static HBox buildTicket(Seat seat) {
        Performance performance = SessionState.getSelectedPerformance();

        Label glyph = buildLabel(seat.getRow() + seat.getNumber(), "seat-glyph");   // η θέση όπως στον χάρτη

        VBox body = new VBox(
                buildLabel("Σειρά " + seat.getRow() + " · Θέση " + seat.getNumber(), "title"),
                buildLabel(Data.getZoneName(seat.getZone()), "meta")
        );
        body.getStyleClass().add("ticket-body");
        HBox.setHgrow(body, Priority.ALWAYS);

        Label price = buildLabel("€" + performance.getPrices().get(seat.getZone()), "ticket-price");

        HBox ticket = new HBox(glyph, body, price);
        ticket.getStyleClass().add("ticket");
        return ticket;
    }

    private static Label buildLabel(String text, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    @FXML
    private void onHome() {
        SceneManager.showScene("homepage");
    }
}
