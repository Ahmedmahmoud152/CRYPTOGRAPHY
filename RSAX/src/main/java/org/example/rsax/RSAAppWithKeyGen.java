package org.example.rsax;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;

public class RSAAppWithKeyGen extends Application {

    BigInteger[] keys = new BigInteger[3]; // e, d, n
    BigInteger p, q;

    @Override
    public void start(Stage primaryStage) {
        TabPane tabPane = new TabPane();

        // === Tab 1: Manual / Auto Key Generation ===
        Tab keyTab = new Tab("Key Generation");
        VBox keyBox = new VBox(10);
        keyBox.setPadding(new Insets(15));

        Label labelP = new Label("Prime p:");
        TextField tfP = new TextField();

        Label labelQ = new Label("Prime q:");
        TextField tfQ = new TextField();

        Label labelE = new Label("Public exponent e:");
        TextField tfE = new TextField();

        Button autoGenButton = new Button("Auto Generate p, q, e");
        Button generateKeyButton = new Button("Generate Keys");

        TextArea keyOutput = new TextArea();
        keyOutput.setEditable(false);
        keyOutput.setWrapText(true);

        autoGenButton.setOnAction(e -> {
            SecureRandom random = new SecureRandom();
            p = BigInteger.probablePrime(512, random);
            q = BigInteger.probablePrime(512, random);
            BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));

            BigInteger eCandidate;
            do {
                eCandidate = new BigInteger(phi.bitLength(), random);
            } while (eCandidate.compareTo(BigInteger.ONE) <= 0 ||
                    eCandidate.compareTo(phi) >= 0 ||
                    !eCandidate.gcd(phi).equals(BigInteger.ONE));

            tfP.setText(p.toString());
            tfQ.setText(q.toString());
            tfE.setText(eCandidate.toString());
        });

        generateKeyButton.setOnAction(e -> {
            try {
                p = new BigInteger(tfP.getText());
                q = new BigInteger(tfQ.getText());
                BigInteger eValue = new BigInteger(tfE.getText());

                BigInteger n = p.multiply(q);
                BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
                BigInteger d = eValue.modInverse(phi);

                keys[0] = eValue;
                keys[1] = d;
                keys[2] = n;

                keyOutput.setText("Public Key (e, n):\n" + keys[0] + "\n\n" +
                        "Private Key (d, n):\n" + keys[1] + "\n\n" +
                        "Modulus (n):\n" + keys[2]);
            } catch (Exception ex) {
                keyOutput.setText("Invalid input or error in key generation.");
            }
        });

        keyBox.getChildren().addAll(labelP, tfP, labelQ, tfQ, labelE, tfE, autoGenButton, generateKeyButton, keyOutput);
        keyTab.setContent(keyBox);

        // === Tab 2: Encryption/Decryption ===
        Tab encryptTab = new Tab("Encrypt/Decrypt");
        VBox encryptBox = new VBox(10);
        encryptBox.setPadding(new Insets(15));

        TextField inputField = new TextField();
        inputField.setPromptText("Enter text to encrypt");
        TextArea encryptedArea = new TextArea();
        encryptedArea.setPromptText("Encrypted output (letters A-J only)");
        TextArea decryptedArea = new TextArea();
        decryptedArea.setPromptText("Decrypted output");

        Button encryptButton = new Button("Encrypt");
        Button decryptButton = new Button("Decrypt");

        encryptButton.setOnAction(event -> {
            String input = inputField.getText();
            if (keys[0] != null && keys[2] != null) {
                String encrypted = RSA.encryptText(input, keys[0], keys[2]);
                encryptedArea.setText(encrypted);
            } else {
                encryptedArea.setText("Generate keys first.");
            }
        });

        decryptButton.setOnAction(event -> {
            String encrypted = encryptedArea.getText();
            if (keys[1] != null && keys[2] != null) {
                String decrypted = RSA.decryptText(encrypted, keys[1], keys[2]);
                decryptedArea.setText(decrypted);
            } else {
                decryptedArea.setText("Generate keys first.");
            }
        });

        encryptBox.getChildren().addAll(new Label("Input:"), inputField,
                encryptButton,
                new Label("Encrypted:"), encryptedArea,
                decryptButton,
                new Label("Decrypted:"), decryptedArea);
        encryptTab.setContent(encryptBox);

        tabPane.getTabs().addAll(keyTab, encryptTab);

        Scene scene = new Scene(tabPane, 700, 600);
        primaryStage.setTitle("RSA GUI - Key Generation & Encryption");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
