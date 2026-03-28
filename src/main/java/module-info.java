module com.studyflow.studyflow {
    requires javafx.controls;
    requires javafx.fxml;
    requires kotlin.stdlib;


    opens com.studyflow.studyflow to javafx.fxml;
    exports com.studyflow.studyflow;
}