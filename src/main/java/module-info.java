module org.example.aescipher {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.aescipher to javafx.fxml;
    exports org.example.aescipher;
}