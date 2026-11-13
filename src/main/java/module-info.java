module tech.andreaskapsalis.theasis {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.ikonli.javafx;

    opens tech.andreaskapsalis.theasis to javafx.fxml;
    exports tech.andreaskapsalis.theasis;
}