package tech.andreaskapsalis.theasis.controllers;

import javafx.event.ActionEvent;
import javafx.geometry.Rectangle2D;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import tech.andreaskapsalis.theasis.app.SceneManager;
import tech.andreaskapsalis.theasis.app.SessionState;
import tech.andreaskapsalis.theasis.app.Config;
import tech.andreaskapsalis.theasis.app.utils.Utils;
import tech.andreaskapsalis.theasis.data.Data;
import tech.andreaskapsalis.theasis.data.User;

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
        String inputMail = emailField.getText().trim();
        String inputPassword = passwordField.getText();

        boolean isEmailValid = Utils.validateEmail(inputMail);
        boolean isPasswordValid = Utils.validatePassword(inputPassword);

        emailError.setText("Μη έγκυρο email!");
        if(!isEmailValid) Utils.showNode(emailError);
        else Utils.hideNode(emailError);

        passwordError.setText("Ο κωδικός θέλει 8+ χαρακτήρες, πεζό, κεφαλαίο και αριθμό!");
        if(!isPasswordValid) Utils.showNode(passwordError);
        else Utils.hideNode(passwordError);

        Utils.hideNode(formError);

        if (!isEmailValid || !isPasswordValid) {
            formErrorLabel.setText("Συμπλήρωσε σωστά όλα τα πεδία.");
            Utils.showNode(formError);
            return;
        }

        User user = Data.getUsers().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(inputMail))
                .findFirst()
                .orElse(null);

        if (user == null) {
            formErrorLabel.setText("Δεν βρέθηκε λογαριασμός με αυτό το email.");
            Utils.showNode(formError);
        } else if (!user.getPassword().equals(inputPassword)) {
            formErrorLabel.setText("Λάθος κωδικός.");
            Utils.showNode(formError);
        } else {
            Config.setLastUserEmail(inputMail);
            SessionState.login(user);
            SceneManager.showScene("homepage");
        }
    }

    @FXML
    private void onDemoAccountClick(ActionEvent event) {
        String email = (String) ((Node) event.getSource()).getUserData();

        Data.getUsers().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .ifPresent(u -> {
                    emailField.setText(u.getEmail());
                    passwordField.setText(u.getPassword());
                });

        Utils.hideNode(formError);
        Utils.hideNode(emailError);
        Utils.hideNode(passwordError);
    }
}
