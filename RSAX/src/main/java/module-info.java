module org.example.rsax {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.rsax to javafx.fxml;
    exports org.example.rsax;
}