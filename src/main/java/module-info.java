module fr.ece.hoteldesk {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens fr.ece.hoteldesk to javafx.fxml;
    opens fr.ece.hoteldesk.model to javafx.base;
    opens fr.ece.hoteldesk.controller to javafx.fxml;

    exports fr.ece.hoteldesk;
    exports fr.ece.hoteldesk.controller;
    exports fr.ece.hoteldesk.util;
}