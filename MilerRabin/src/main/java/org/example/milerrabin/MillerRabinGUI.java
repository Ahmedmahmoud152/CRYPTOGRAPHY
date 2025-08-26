package org.example.milerrabin;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.math.BigInteger;

public class MillerRabinGUI extends Application {

    private TextField numberField;
    private TextField iterationsField;
    private TextField bitLengthField;
    private TextArea resultArea;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Miller-Rabin Primality Test");

        // Create UI components
        Label numberLabel = new Label("Number to test:");
        numberField = new TextField();
        numberField.setPromptText("Enter a number to test for primality");

        Label iterationsLabel = new Label("Iterations (accuracy):");
        iterationsField = new TextField("20");
        iterationsField.setPromptText("Number of test iterations");

        Label bitLengthLabel = new Label("Bit length for prime generation:");
        bitLengthField = new TextField("64");
        bitLengthField.setPromptText("Bit length for generated prime");

        Button testButton = new Button("Test Primality");
        Button generateButton = new Button("Generate Prime");
        Button clearButton = new Button("Clear");

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefHeight(150);

        // Layout
        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(10);
        inputGrid.setVgap(10);
        inputGrid.setPadding(new Insets(10));

        inputGrid.add(numberLabel, 0, 0);
        inputGrid.add(numberField, 1, 0);
        inputGrid.add(iterationsLabel, 0, 1);
        inputGrid.add(iterationsField, 1, 1);
        inputGrid.add(bitLengthLabel, 0, 2);
        inputGrid.add(bitLengthField, 1, 2);

        testButton.setOnAction(e->handleTestPrimality());
        generateButton.setOnAction(e->handleGeneratePrime());
        clearButton.setOnAction(e->clearFields());

        // Make text fields grow with window
        GridPane.setHgrow(numberField, Priority.ALWAYS);
        GridPane.setHgrow(iterationsField, Priority.ALWAYS);
        GridPane.setHgrow(bitLengthField, Priority.ALWAYS);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(testButton, generateButton, clearButton);

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(15));
        mainLayout.getChildren().addAll(inputGrid, buttonBox, resultArea);
        VBox.setVgrow(resultArea, Priority.ALWAYS); // Allow resultArea to expand

        // Set the scene
        Scene scene = new Scene(mainLayout, 600, 400); // Wider default window
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void handleTestPrimality() {
        try {
            BigInteger number = new BigInteger(numberField.getText());
            int iterations = Integer.parseInt(iterationsField.getText());

            if (number.compareTo(BigInteger.ZERO) <= 0) {
                resultArea.setText("Number must be positive.");
                return;
            }

            boolean isPrime = MillerRabinAlgorithm.isPrime(number, iterations);
            String result = number + " is " + (isPrime ? "probably prime" : "composite") +
                    " (after " + iterations + " iterations)";
            resultArea.setText(result);
        } catch (NumberFormatException e) {
            resultArea.setText("Invalid input. Please enter valid numbers.");
        }
    }

    private void handleGeneratePrime() {
        try {
            int bitLength = Integer.parseInt(bitLengthField.getText());
            int iterations = Integer.parseInt(iterationsField.getText());

            if (bitLength < 2) {
                resultArea.setText("Bit length must be at least 2.");
                return;
            }

            resultArea.setText("Generating a " + bitLength + "-bit prime...");

            // Run generation in a separate thread to keep UI responsive
            new Thread(() -> {
                long startTime = System.currentTimeMillis();
                BigInteger prime = MillerRabinAlgorithm.generatePrime(bitLength, iterations);
                long duration = System.currentTimeMillis() - startTime;

                javafx.application.Platform.runLater(() -> {
                    resultArea.setText(prime.toString() + "\n\n" +
                            "Generated in " + duration + " ms\n" +
                            "Bit length: " + prime.bitLength() + "\n" +
                            "Hex: " + prime.toString(16));
                });
            }).start();

        } catch (NumberFormatException e) {
            resultArea.setText("Invalid input. Please enter valid numbers.");
        }
    }

    private void clearFields() {
        numberField.clear();
        iterationsField.setText("20");
        bitLengthField.setText("64");
        resultArea.clear();
    }
}