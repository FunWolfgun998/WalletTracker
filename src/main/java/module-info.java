module dev.fwgs.wallettracker {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires java.sql;

    opens dev.fwgs.wallettracker to javafx.fxml;
    exports dev.fwgs.wallettracker;
    opens dev.fwgs.wallettracker.controllers to javafx.fxml;
}