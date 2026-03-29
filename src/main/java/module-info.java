module com.studyflow.studyflow {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;
    requires com.google.gson;

    opens com.studyflow.studyflow to javafx.fxml;
    opens model to com.google.gson;

    exports com.studyflow.studyflow;
    exports model;
    exports service;
    exports util;
}