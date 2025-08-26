module org.example.milerrabin {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.milerrabin to javafx.fxml;
    exports org.example.milerrabin;
}