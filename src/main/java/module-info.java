module org.example.uno {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.compiler;
    requires java.desktop;


    opens org.example.uno to javafx.fxml;
    opens org.example.uno.View to javafx.fxml;
    exports org.example.uno;
}