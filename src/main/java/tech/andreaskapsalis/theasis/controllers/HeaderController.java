package tech.andreaskapsalis.theasis.controllers;

import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import tech.andreaskapsalis.theasis.app.utils.Config;
import tech.andreaskapsalis.theasis.app.utils.SessionState;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.User;

public class HeaderController {
    private static final String IMAGES_DIR = "/tech/andreaskapsalis/theasis/images/users/";

    @FXML
    private TextField searchField;

    @FXML
    private Label avatarLabel;

    @FXML
    private ImageView avatarImage;

    @FXML
    private Label userNameLabel;

    @FXML
    private void initialize() {
        User user = SessionState.getCurrentUser();
        userNameLabel.setText(user.getName());

        // Κυκλικό clip στο εικονίδιο (ίδιο μέγεθος με το fit του ImageView)
        double r = avatarImage.getFitWidth() / 2;
        avatarImage.setClip(new Circle(r, r, r));

        // Είναι στημένο να μην είναι null οπότε δεν χρειαζόμαστε null safety για το demo
        avatarImage.setImage(loadLogo(user.getLogoFileName()));
        Utils.showNode(avatarImage);
        Utils.hideNode(avatarLabel);
    }

    public String getSearchText() {
        return searchField.getText();
    }

    // Μας δίνει το textProperty (δες docs:
    // https://docs.oracle.com/javafx/2/api/javafx/scene/control/TextInputControl.TextProperty.html)
    public StringProperty searchTextProperty() {
        return searchField.textProperty();
    }

    private static Image loadLogo(String fileName) {
        String url = HeaderController.class.getResource(IMAGES_DIR + fileName).toExternalForm();
        return new Image(url, 64, 64, true, true);
    }

    @FXML
    private void onLogout() {
        Config.setLastUserEmail(null);
        Config.setLastUserPhone(null);
        SessionState.logout();
    }
}
