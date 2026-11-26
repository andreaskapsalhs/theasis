package tech.andreaskapsalis.theasis.app.utils;

import javafx.geometry.Point2D;
import javafx.scene.shape.ArcTo;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.QuadCurveTo;

import java.util.List;

/**
 * Τα μαθηματικά για το seatmap.
 * (!) Υπήρξε εκτεταμένη χρήση του Claude Opus 5.5.
 */
public final class ArcGeometry {
    /**
     * Η ακτίνα του κύκλου. Όσο πιο μεγάλη τόσο πιο ίσιες οι σειρές, με 1800 οι ακριανές θέσεις
     * γέρνουν περίπου 10° (όπως στο mockup).
     */
    public static final double RADIUS = 1800;

    private static final double OUTLINE_CORNER = 16;

    private ArcGeometry() {
    }

    /**
     * Πόσο πρέπει να ανέβει κάτι που απέχει dx από τη μέση της αίθουσας για να "κάτσει" πάνω στο τόξο.
     * Στη μέση είναι 0 και μεγαλώνει όσο πάμε προς τις άκρες.
     */
    public static double lift(double dx) {
        return RADIUS - Math.sqrt(RADIUS * RADIUS - dx * dx);
    }

    public static double tilt(double dx) {
        return -Math.toDegrees(Math.asin(dx / RADIUS));
    }

    public static Point2D centerFor(Point2D seatCenter, double axis) {
        double straightY = seatCenter.getY() + lift(seatCenter.getX() - axis);   // εκεί που θα ήταν σε ίσια σειρά
        return new Point2D(axis, straightY - RADIUS);
    }

    public static Point2D pointAt(Point2D center, double angle, double radius) {
        return new Point2D(center.getX() + radius * Math.sin(angle), center.getY() + radius * Math.cos(angle));
    }

    public static Path rowCurve(double axis, double y, double halfWidth) {
        Path path = new Path(new MoveTo(axis - halfWidth, y - lift(halfWidth)));

        int steps = (int) Math.ceil(2 * halfWidth / 10);
        for (int i = 1; i <= steps; i++) {
            double dx = -halfWidth + 2 * halfWidth * i / steps;
            path.getElements().add(new LineTo(axis + dx, y - lift(dx)));
        }
        return path;
    }

    public record Span(double fromAngle, double toAngle, double inner, double outer) {
        public Span grow(double padding) {
            double angle = padding / ((inner + outer) / 2);   // τα px σε γωνία
            return new Span(fromAngle - angle, toAngle + angle, inner - padding, outer + padding);
        }
    }

    public static Span spanOf(Point2D center, List<Point2D> points) {
        double fromAngle = Double.MAX_VALUE, toAngle = -Double.MAX_VALUE;
        double inner = Double.MAX_VALUE, outer = -Double.MAX_VALUE;

        for (Point2D point : points) {
            double dx = point.getX() - center.getX();
            double dy = point.getY() - center.getY();
            fromAngle = Math.min(fromAngle, Math.atan2(dx, dy));
            toAngle = Math.max(toAngle, Math.atan2(dx, dy));
            inner = Math.min(inner, Math.hypot(dx, dy));
            outer = Math.max(outer, Math.hypot(dx, dy));
        }
        return new Span(fromAngle, toAngle, inner, outer);
    }

    public static Path outline(Point2D center, Span span) {
        double from = span.fromAngle(), to = span.toAngle();
        double inner = span.inner(), outer = span.outer();
        double corner = OUTLINE_CORNER;
        double outerCorner = corner / outer, innerCorner = corner / inner;   // η στρογγυλάδα σε γωνία

        Point2D start = pointAt(center, from + outerCorner, outer);
        Path path = new Path(new MoveTo(start.getX(), start.getY()));

        path.getElements().add(arcTo(pointAt(center, to - outerCorner, outer), outer, false));
        path.getElements().add(quadTo(pointAt(center, to, outer), pointAt(center, to, outer - corner)));

        path.getElements().add(lineTo(pointAt(center, to, inner + corner)));
        path.getElements().add(quadTo(pointAt(center, to, inner), pointAt(center, to - innerCorner, inner)));

        path.getElements().add(arcTo(pointAt(center, from + innerCorner, inner), inner, true));
        path.getElements().add(quadTo(pointAt(center, from, inner), pointAt(center, from, inner + corner)));

        path.getElements().add(lineTo(pointAt(center, from, outer - corner)));
        path.getElements().add(quadTo(pointAt(center, from, outer), start));
        path.getElements().add(new ClosePath());
        return path;
    }

    private static ArcTo arcTo(Point2D to, double radius, boolean clockwise) {
        return new ArcTo(radius, radius, 0, to.getX(), to.getY(), false, clockwise);
    }

    private static QuadCurveTo quadTo(Point2D control, Point2D to) {
        return new QuadCurveTo(control.getX(), control.getY(), to.getX(), to.getY());
    }

    private static LineTo lineTo(Point2D to) {
        return new LineTo(to.getX(), to.getY());
    }
}
