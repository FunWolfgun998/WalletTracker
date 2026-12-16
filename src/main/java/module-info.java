module dev.fwgs.wallttracker {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires java.sql;

    opens dev.fwgs.wallttracker to javafx.fxml;
    exports dev.fwgs.wallttracker;
}