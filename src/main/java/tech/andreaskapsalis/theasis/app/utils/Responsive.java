package tech.andreaskapsalis.theasis.app.utils;

import java.util.List;
import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Ό,τι έχει να κάνει με το responsiveness της εφαρμογής.
 * <ul>
 *   <li>Breakpoints: κάτι σαν τα media queries του CSS. Βάζει στο root τα classes "compact", "narrow" (πλάτος)
 *       και "short" (ύψος), και όλες οι αλλαγές στο layout γίνονται στο CSS (πχ {@code .narrow .sidebar { ... }}).</li>
 *   <li>Grid με όσες στήλες χωράνε (αυτό δεν γίνεται μόνο με CSS).</li>
 * </ul>
 * (!) Γράφτηκε εκτεταμένα από το Opus 5.5
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Responsive {
    public static final double COMPACT_WIDTH = 1700; // πχ 1080p με 125% scaling
    public static final double NARROW_WIDTH = 1400; // πχ 1080p με 150% scaling
    public static final double SHORT_HEIGHT = 900; // laptops (το 1440p είναι ~1370)

    public static void install(Scene scene) {
        scene.widthProperty().addListener(o -> updateBreakpoints(scene));
        scene.heightProperty().addListener(o -> updateBreakpoints(scene));
        scene.rootProperty().addListener(o -> updateBreakpoints(scene));
        updateBreakpoints(scene);
    }

    private static void updateBreakpoints(Scene scene) {
        Parent root = scene.getRoot();
        toggleStyleClass(root, "compact", scene.getWidth() < COMPACT_WIDTH);
        toggleStyleClass(root, "narrow", scene.getWidth() < NARROW_WIDTH);
        toggleStyleClass(root, "short", scene.getHeight() < SHORT_HEIGHT);
    }

    private static void toggleStyleClass(Parent root, String styleClass, boolean on) {
        if (root.getStyleClass().contains(styleClass) == on) return;
        if (on) root.getStyleClass().add(styleClass);
        else root.getStyleClass().remove(styleClass);
    }

    /**
     * Το grid παίρνει όσες στήλες χωράνε με κελιά τουλάχιστον minCellWidth (το πολύ maxColumns)
     * και τα children μπαίνουν με τη σειρά, γραμμή-γραμμή. Αρκεί να προσθέτεις children, οι θέσεις τους
     * βγαίνουν μόνες τους.
     */
    public static void autoColumns(GridPane grid, double minCellWidth, int maxColumns) {
        autoColumns(grid, minCellWidth, maxColumns, 1);
    }

    /**
     * Όπως το {@link #autoColumns(GridPane, double, int)}, αλλά το grid έχει πάντα τουλάχιστον minRows γραμμές
     * (οι επιπλέον μένουν άδειες). Έτσι αν πχ μετά από filter μείνει μόνο μία γραμμή, οι κάρτες κρατάνε το ύψος
     * που θα είχαν με minRows γραμμές αντί να τεντώνονται σε όλο το ύψος.
     */
    public static void autoColumns(GridPane grid, double minCellWidth, int maxColumns, int minRows) {
        Runnable layout = () -> {
            int fit = (int) ((grid.getWidth() + grid.getHgap()) / (minCellWidth + grid.getHgap()));
            layoutGrid(grid, Math.max(1, Math.min(maxColumns, fit)), minRows);
        };
        grid.widthProperty().addListener(o -> layout.run());
        grid.getChildren().addListener((ListChangeListener<Node>) c -> layout.run());
    }

    private static void layoutGrid(GridPane grid, int columns, int minRows) {
        List<Node> cells = grid.getChildren();
        if (grid.getColumnConstraints().size() != columns) {
            grid.getColumnConstraints().clear();
            for (int c = 0; c < columns; c++) {
                ColumnConstraints column = new ColumnConstraints();
                column.setPercentWidth(100.0 / columns);
                grid.getColumnConstraints().add(column);
            }
        }

        grid.getRowConstraints().clear();
        for (int i = 0; i < cells.size(); i++) {
            GridPane.setConstraints(cells.get(i), i % columns, i / columns);
        }

        int rows = (cells.size() + columns - 1) / columns;
        if (rows < minRows) {
            // Λίγες γραμμές: κάθε γραμμή (και οι άδειες) παίρνει το ίδιο ποσοστό του ύψους
            for (int r = 0; r < minRows; r++) {
                RowConstraints row = new RowConstraints();
                row.setPercentHeight(100.0 / minRows);
                grid.getRowConstraints().add(row);
            }
        } else {
            for (int r = 0; r < rows; r++) {
                RowConstraints row = new RowConstraints();
                row.setVgrow(Priority.ALWAYS);
                grid.getRowConstraints().add(row);
            }
        }
    }
}
