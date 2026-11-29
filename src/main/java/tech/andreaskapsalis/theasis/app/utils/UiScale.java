package tech.andreaskapsalis.theasis.app.utils;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.stage.PopupWindow;
import javafx.stage.Window;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Κλιμάκωση όλου του UI ώστε να φαίνεται ίδιο σε κάθε ανάλυση.
 * Τα layouts σχεδιάστηκαν σε 1440p (2560x1440, 100% scaling, maximized), οπότε το περιεχόμενο
 * γίνεται layout σαν να είχε πάντα περίπου αυτό το μέγεθος και μετά μεγαλώνει/μικραίνει ομοιόμορφα.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UiScale {
    // Το εσωτερικό μέγεθος του maximized παραθύρου σε 2560x1440 (χωρίς taskbar και title bar)
    public static final double DESIGN_WIDTH = 2560;
    public static final double DESIGN_HEIGHT = 1369;

    private static final DoubleProperty scale = new SimpleDoubleProperty(1);
    private static final String SCALED_KEY = "uiScale.scaled";

    public static double getScale() {
        return scale.get();
    }

    /** Ένα νέο Scale transform (pivot πάνω αριστερά) που ακολουθεί πάντα την τρέχουσα κλίμακα. */
    public static Scale newTransform() {
        Scale transform = new Scale(1, 1, 0, 0);
        transform.xProperty().bind(scale);
        transform.yProperty().bind(scale);
        return transform;
    }

    /** Βάζει το scale σε ένα node (μία φορά μόνο). */
    public static void apply(Node node) {
        if (node.getProperties().putIfAbsent(SCALED_KEY, Boolean.TRUE) == null) {
            node.getTransforms().add(newTransform());
        }
    }

    /**
     * Τα popups (dropdown του ComboBox, context menu των TextField κλπ.) είναι ξεχωριστά παράθυρα,
     * οπότε δεν κληρονομούν το scale του κυρίως παραθύρου. Εδώ τα πιάνουμε όλα όταν ανοίγουν.
     */
    public static void scalePopups() {
        Window.getWindows().addListener((ListChangeListener<Window>) change -> {
            while (change.next()) {
                for (Window window : change.getAddedSubList()) {
                    if (window instanceof PopupWindow && window.getScene() != null) {
                        scaleChildren(window.getScene().getRoot());
                    }
                }
            }
        });
    }

    private static void scaleChildren(Parent root) {
        root.getChildrenUnmodifiable().forEach(UiScale::apply);
        root.getChildrenUnmodifiable().addListener((ListChangeListener<Node>) change -> {
            while (change.next()) change.getAddedSubList().forEach(UiScale::apply);
        });
    }

    /**
     * Root του Scene. Κρατάει το πραγματικό root του FXML, του δίνει μέγεθος (παράθυρο / κλίμακα)
     * και το κλιμακώνει, οπότε γεμίζει πάντα όλο το παράθυρο με τις αναλογίες του 1440p.
     */
    public static final class ScaledRoot extends Pane {
        private Node content;

        public ScaledRoot() {
            widthProperty().addListener(o -> updateScale());
            heightProperty().addListener(o -> updateScale());
        }

        public void setContent(Node node) {
            content = node;
            // Το JavaFX βάζει το .root class μόνο στο root του Scene (εδώ το ScaledRoot), οπότε
            // το δίνουμε και στο FXML για να πιάνουν οι μεταβλητές/font του .root στο common.css
            if (!node.getStyleClass().contains("root")) node.getStyleClass().add("root");
            apply(node);
            getChildren().setAll(node);
        }

        private void updateScale() {
            if (getWidth() <= 0 || getHeight() <= 0) return;
            scale.set(Math.min(getWidth() / DESIGN_WIDTH, getHeight() / DESIGN_HEIGHT));
        }

        @Override
        protected void layoutChildren() {
            if (content == null) return;
            double s = getScale();
            content.resizeRelocate(0, 0, getWidth() / s, getHeight() / s);
        }

        @Override
        protected double computePrefWidth(double height) {
            return DESIGN_WIDTH / 2;
        }

        @Override
        protected double computePrefHeight(double width) {
            return DESIGN_HEIGHT / 2;
        }
    }
}
