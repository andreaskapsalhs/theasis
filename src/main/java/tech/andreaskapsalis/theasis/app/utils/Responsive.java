package tech.andreaskapsalis.theasis.app.utils;

import java.util.List;
import java.util.function.Consumer;
import javafx.beans.InvalidationListener;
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
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Ό,τι έχει να κάνει με το responsiveness της εφαρμογής.
 * <ul>
 *   <li>Breakpoints: κάτι σαν τα media queries του CSS, βάζει στο root τα classes "compact" και "narrow"
 *       (πλάτος) και "short" (ύψος) ώστε να αλλάζουμε το layout από το CSS (πχ {@code .narrow .sidebar { ... }}).
 *       Στο common.css μικραίνουν και τα γράμματα, και επειδή όλα τα font sizes είναι σε em ακολουθούν όλα.</li>
 *   <li>Μεγέθη ως ποσοστό του παραθύρου (πχ η αφίσα στα details).</li>
 *   <li>Grid με όσες στήλες χωράνε.</li>
 *   <li>Ελάχιστο ύψος ανάλογα με το πλάτος (για να κρατάνε αναλογία πχ οι αφίσες).</li>
 *   <li>Περιεχόμενο με σταθερό μέγεθος (πχ ο χάρτης θέσεων) που μικραίνει για να χωράει.</li>
 * </ul>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Responsive {
    public static final double COMPACT_WIDTH = 1700; // πχ 1080p με 125% scaling
    public static final double NARROW_WIDTH = 1400; // πχ 1080p με 150% scaling
    public static final double SHORT_HEIGHT = 900; // laptops (το 1440p είναι ~1370)

    /* ---------- Breakpoints ---------- */

    public static void install(Scene scene) {
        scene.widthProperty().addListener(o -> updateBreakpoints(scene));
        scene.heightProperty().addListener(o -> updateBreakpoints(scene));
        scene.rootProperty().addListener(o -> updateBreakpoints(scene));
        updateBreakpoints(scene);
    }

    private static void updateBreakpoints(Scene scene) {
        Parent root = scene.getRoot();
        double width = scene.getWidth();
        toggleStyleClass(root, "compact", width < COMPACT_WIDTH);
        toggleStyleClass(root, "narrow", width < NARROW_WIDTH);
        toggleStyleClass(root, "short", scene.getHeight() < SHORT_HEIGHT);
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

    /* ---------- Ποσοστά του παραθύρου ---------- */

    /** Το ύψος του node είναι fraction * (ύψος παραθύρου), από min έως max. */
    public static void heightFromWindow(Region node, double fraction, double min, double max) {
        onSceneSize(node, scene -> {
            double height = Math.max(min, Math.min(max, scene.getHeight() * fraction));
            node.setMinHeight(height);
            node.setPrefHeight(height);
            node.setMaxHeight(height);
        });
    }

    /** Το node δεν γίνεται πιο φαρδύ από fraction * (πλάτος παραθύρου), ούτε από max. */
    public static void maxWidthFromWindow(Region node, double fraction, double max) {
        onSceneSize(node, scene -> node.setMaxWidth(Math.min(max, scene.getWidth() * fraction)));
    }

    // Τρέχει το update όταν μπει το node σε scene και κάθε φορά που αλλάζει το μέγεθος του παραθύρου
    private static void onSceneSize(Node node, Consumer<Scene> update) {
        InvalidationListener listener = o -> {
            if (node.getScene() != null) update.accept(node.getScene());
        };
        node.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.widthProperty().removeListener(listener);
                oldScene.heightProperty().removeListener(listener);
            }
            if (newScene != null) {
                newScene.widthProperty().addListener(listener);
                newScene.heightProperty().addListener(listener);
                update.accept(newScene);
            }
        });
        if (node.getScene() != null) update.accept(node.getScene());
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
     * Δεν μεγαλώνει ποτέ πάνω από το κανονικό του, και σε χαμηλά παράθυρα (laptops) πάνω από το shortMaxScale.
     * (!) Το content πρέπει να είναι μέσα σε Group για να πιάνει χώρο ανάλογα με το scale.
     *
     * @param container ο VBox μέσα στο scroll pane, για να αφαιρεθεί το padding και το spacing του
     * @param reserved  άλλα children του container (πχ ένα panel από κάτω) που πρέπει να χωράνε μαζί με το content
     */
    public static void fitToViewport(
            Region content,
            ScrollPane scroll,
            VBox container,
            double minHeightScale,
            double shortMaxScale,
            Region... reserved) {
        Scale scale = new Scale(1, 1, 0, 0);
        content.getTransforms().add(scale);

        Runnable fit = () -> {
            Bounds viewport = scroll.getViewportBounds();
            Insets padding = container.getPadding();
            double availableWidth = viewport.getWidth() - padding.getLeft() - padding.getRight();
            double availableHeight = viewport.getHeight() - padding.getTop() - padding.getBottom();
            for (Region region : reserved) {
                availableHeight -= region.prefHeight(-1) + container.getSpacing();
            }
            double width = content.prefWidth(-1);
            double height = content.prefHeight(-1);
            if (availableWidth <= 0 || availableHeight <= 0 || width <= 0 || height <= 0) return;

            boolean shortWindow = scroll.getScene() != null && scroll.getScene().getHeight() < SHORT_HEIGHT;
            double maxScale = shortWindow ? shortMaxScale : 1;
            double heightFit = Math.max(availableHeight / height, minHeightScale);
            double factor = Math.min(maxScale, Math.min(availableWidth / width, heightFit));
            scale.setX(factor);
            scale.setY(factor);
        };
        scroll.viewportBoundsProperty().addListener(o -> fit.run());
        content.layoutBoundsProperty().addListener(o -> fit.run());
        for (Region region : reserved) region.heightProperty().addListener(o -> fit.run());
    }

    /**
     * Το target έχει το πλάτος που πιάνει τώρα το source (μαζί με το scale του), αλλά όχι λιγότερο από minWidth
     * (ή όσο χωράει στο container) για να μη στριμώχνεται το περιεχόμενό του.
     */
    public static void matchWidth(Region target, Region source, Region container, double minWidth) {
        Runnable update = () -> {
            Insets padding = container.getPadding();
            double available = container.getWidth() - padding.getLeft() - padding.getRight();
            // layoutBounds (χωρίς σκιές) * scale
            double width = source.getLayoutBounds().getWidth()
                    * source.getLocalToParentTransform().getMxx();
            if (available > 0) width = Math.min(available, Math.max(width, minWidth));
            target.setPrefWidth(width);
            target.setMaxWidth(width);
        };
        source.layoutBoundsProperty().addListener(o -> update.run());
        source.localToParentTransformProperty().addListener(o -> update.run());
        container.widthProperty().addListener(o -> update.run());
    }
}
