package tech.andreaskapsalis.theasis.app.utils;

import java.util.List;
import javafx.collections.ListChangeListener;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.transform.Scale;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Ό,τι έχει να κάνει με το responsiveness της εφαρμογής.
 * <ul>
 *   <li>Breakpoints: κάτι σαν τα media queries του CSS, βάζει στο root τα classes "compact" και "narrow"
 *       ώστε να αλλάζουμε το layout από το CSS (πχ {@code .narrow .sidebar { ... }}).</li>
 *   <li>Grid με όσες στήλες χωράνε.</li>
 *   <li>Ελάχιστο ύψος ανάλογα με το πλάτος (για να κρατάνε αναλογία πχ οι αφίσες).</li>
 *   <li>Περιεχόμενο με σταθερό μέγεθος (πχ ο χάρτης θέσεων) που μικραίνει για να χωράει.</li>
 * </ul>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Responsive {
    public static final double COMPACT_WIDTH = 1700; // πχ 1080p με 125% scaling
    public static final double NARROW_WIDTH = 1400; // πχ 1080p με 150% scaling

    /* ---------- Breakpoints ---------- */

    public static void install(Scene scene) {
        scene.widthProperty().addListener(o -> updateBreakpoints(scene));
        scene.rootProperty().addListener(o -> updateBreakpoints(scene));
        updateBreakpoints(scene);
    }

    private static void updateBreakpoints(Scene scene) {
        Parent root = scene.getRoot();
        double width = scene.getWidth();
        toggleStyleClass(root, "compact", width < COMPACT_WIDTH);
        toggleStyleClass(root, "narrow", width < NARROW_WIDTH);
    }

    private static void toggleStyleClass(Parent root, String styleClass, boolean on) {
        if (on && !root.getStyleClass().contains(styleClass))
            root.getStyleClass().add(styleClass);
        else if (!on) root.getStyleClass().remove(styleClass);
    }

    /* ---------- Grid ---------- */

    /**
     * Το grid παίρνει όσες στήλες χωράνε με κελιά τουλάχιστον minCellWidth (από minColumns έως maxColumns)
     * και τα children μπαίνουν με τη σειρά, γραμμή-γραμμή. Αρκεί να προσθέτεις children, οι θέσεις τους
     * βγαίνουν μόνες τους.
     */
    public static void autoColumns(GridPane grid, double minCellWidth, int minColumns, int maxColumns) {
        Runnable layout = () -> {
            double gap = grid.getHgap();
            int fit = (int) ((grid.getWidth() + gap) / (minCellWidth + gap));
            layoutGrid(grid, Math.max(minColumns, Math.min(maxColumns, fit)));
        };
        grid.widthProperty().addListener(o -> layout.run());
        grid.getChildren().addListener((ListChangeListener<Node>) c -> layout.run());
        layout.run();
    }

    private static void layoutGrid(GridPane grid, int columns) {
        List<Node> cells = grid.getChildren();
        int rows = (cells.size() + columns - 1) / columns;

        if (grid.getColumnConstraints().size() != columns) {
            grid.getColumnConstraints().clear();
            for (int c = 0; c < columns; c++) {
                ColumnConstraints column = new ColumnConstraints();
                column.setPercentWidth(100.0 / columns);
                grid.getColumnConstraints().add(column);
            }
        }

        for (int i = 0; i < cells.size(); i++) {
            GridPane.setConstraints(cells.get(i), i % columns, i / columns); // στήλη, γραμμή
        }

        if (grid.getRowConstraints().size() != rows) {
            grid.getRowConstraints().clear();
            for (int r = 0; r < rows; r++) {
                RowConstraints row = new RowConstraints();
                row.setVgrow(Priority.ALWAYS);
                grid.getRowConstraints().add(row);
            }
        }
    }

    /* ---------- Αναλογίες ---------- */

    /** Το target δεν γίνεται πιο κοντό από ratio * (πλάτος του widthSource). */
    public static void minHeightFromWidth(Region widthSource, Region target, double ratio) {
        widthSource.widthProperty().addListener((obs, oldW, newW) -> target.setMinHeight(newW.doubleValue() * ratio));
    }

    /* ---------- Fit ---------- */

    /**
     * Μικραίνει ολόκληρο το content (που έχει σταθερό μέγεθος) ώστε να χωράει πάντα σε πλάτος μέσα στο scroll pane.
     * Σε ύψος μικραίνει μέχρι το minHeightScale και από εκεί και πέρα απλά κάνει scroll.
     * Δεν μεγαλώνει ποτέ πάνω από το κανονικό του.
     * (!) Το content πρέπει να είναι μέσα σε Group για να πιάνει χώρο ανάλογα με το scale.
     *
     * @param container ο κόμβος μέσα στο scroll pane, για να αφαιρεθεί το padding του
     */
    public static void fitToViewport(Region content, ScrollPane scroll, Region container, double minHeightScale) {
        Scale scale = new Scale(1, 1, 0, 0);
        content.getTransforms().add(scale);

        Runnable fit = () -> {
            Bounds viewport = scroll.getViewportBounds();
            Insets padding = container.getPadding();
            double availableWidth = viewport.getWidth() - padding.getLeft() - padding.getRight();
            double availableHeight = viewport.getHeight() - padding.getTop() - padding.getBottom();
            double width = content.prefWidth(-1);
            double height = content.prefHeight(-1);
            if (availableWidth <= 0 || availableHeight <= 0 || width <= 0 || height <= 0) return;

            double heightFit = Math.max(availableHeight / height, minHeightScale);
            double factor = Math.min(1, Math.min(availableWidth / width, heightFit));
            scale.setX(factor);
            scale.setY(factor);
        };
        scroll.viewportBoundsProperty().addListener(o -> fit.run());
        content.layoutBoundsProperty().addListener(o -> fit.run());
    }
}
