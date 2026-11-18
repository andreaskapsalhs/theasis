package tech.andreaskapsalis.theasis.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import tech.andreaskapsalis.theasis.app.Config;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.Session;
import tech.andreaskapsalis.theasis.data.User;

import java.io.InputStream;

public class HeaderController {
    private static final String IMAGES_DIR = "/tech/andreaskapsalis/theasis/images/";

    @FXML private TextField searchField;
    @FXML private Label avatarLabel;
    @FXML private ImageView avatarImage;
    @FXML private Label userNameLabel;

    @FXML
    private void initialize() {
        User user = Session.getCurrentUser();
        userNameLabel.setText(user.getName());

        // Κυκλικό clip στο εικονίδιο (ίδιο μέγεθος με το fit του ImageView)
        double r = avatarImage.getFitWidth() / 2;
        avatarImage.setClip(new Circle(r, r, r));

        Image logo = loadLogo(user.getLogoFileName());
        boolean hasLogo = logo != null;
        avatarImage.setImage(logo);
        avatarImage.setVisible(hasLogo);
        avatarImage.setManaged(hasLogo);
        avatarLabel.setVisible(!hasLogo);
        avatarLabel.setManaged(!hasLogo);
    }

    private static Image loadLogo(String fileName) {
        if (fileName == null || fileName.isBlank()) return null;
        try (InputStream in = HeaderController.class.getResourceAsStream(IMAGES_DIR + fileName)) {
            if (in == null) return null;
            // Φορτώνεται σε διπλάσιο μέγεθος ώστε να φαίνεται καθαρά και σε HiDPI
            Image image = new Image(in, 64, 64, true, true);
            return image.isError() ? null : image;
        } catch (Exception e) {
            return null;
        }
    }

    @FXML
    private void onLogo() {
        // TODO: ΕΔΩ ΘΑ ΕΧΕΙ ΕΜΦΑΝΙΖΕΤΑΙ SUB-MENU ΓΙΑ DARK THEME, ΜΠΟΡΕΙ ΝΑ ΜΠΕΙ ΚΑΙ ΤΟ LOG-OUT (!).
    }

    @FXML
    private void onLogout() {
        Config.setLastUserEmail(null);
        Session.logout();
    }
}
