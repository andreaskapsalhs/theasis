module tech.andreaskapsalis.theasis {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;
    requires org.yaml.snakeyaml;
    requires static lombok;

    exports tech.andreaskapsalis.theasis.app;

    opens tech.andreaskapsalis.theasis.app to
            javafx.fxml;

    exports tech.andreaskapsalis.theasis.controllers;

    opens tech.andreaskapsalis.theasis.controllers to
            javafx.fxml;

    exports tech.andreaskapsalis.theasis.data;

    opens tech.andreaskapsalis.theasis.data to
            org.yaml.snakeyaml;

    exports tech.andreaskapsalis.theasis.app.utils;

    opens tech.andreaskapsalis.theasis.app.utils to
            javafx.fxml;

    exports tech.andreaskapsalis.theasis.app.seatmap;

    opens tech.andreaskapsalis.theasis.app.seatmap to
            javafx.fxml;
}
