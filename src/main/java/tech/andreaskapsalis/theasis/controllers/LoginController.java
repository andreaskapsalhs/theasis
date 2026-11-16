package tech.andreaskapsalis.theasis.controllers;

import javafx.event.ActionEvent;
import javafx.geometry.Rectangle2D;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

public class LoginController {
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label emailError;
    @FXML private Label passwordError;
    @FXML private HBox formError;
    @FXML private Label formErrorLabel;

    @FXML private StackPane heroFrame;
    @FXML private ImageView heroImage;

    @FXML
    private void initialize() {
        heroImage.fitWidthProperty().bind(heroFrame.widthProperty());
        heroImage.fitHeightProperty().bind(heroFrame.heightProperty());
        heroFrame.widthProperty().addListener((o, a, b) -> updateHeroViewport());
        heroFrame.heightProperty().addListener((o, a, b) -> updateHeroViewport());
        updateHeroViewport();

        Rectangle clip = new Rectangle();
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        clip.widthProperty().bind(heroFrame.widthProperty());
        clip.heightProperty().bind(heroFrame.heightProperty());
        heroFrame.setClip(clip);
    }

    private void updateHeroViewport() {
        Image image = heroImage.getImage();
        double w = heroFrame.getWidth();
        double h = heroFrame.getHeight();
        if (w <= 0 || h <= 0) return;
        double iw = image.getWidth();
        double ih = image.getHeight();
        double frameRatio = w / h;
        double vw;
        double vh;
        if (iw / ih > frameRatio) {      // image is wider than the frame: crop left/right
            vh = ih;
            vw = ih * frameRatio;
        } else {                          // image is taller than the frame: crop top/bottom
            vw = iw;
            vh = iw / frameRatio;
        }
        heroImage.setViewport(new Rectangle2D((iw - vw) / 2, (ih - vh) / 2, vw, vh));
    }

    @FXML
    private void onLogin() {
    }

    @FXML
    private void onDemoAccount(ActionEvent event) {
    }
}
