import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.util.List;

public class RainbowCounter extends Application {

    private final IntegerProperty currentNumber = new SimpleIntegerProperty(1);
    private final BooleanProperty countingUp = new SimpleBooleanProperty(true);
    private final IntegerProperty colorIndex = new SimpleIntegerProperty(0);

    // ROYGBIV colors as JavaFX Color objects (avoids string parsing vulnerabilities)
    private static final List<Color> COLORS = List.of(
        Color.web("#FF0000"),  // Red
        Color.web("#FF7F00"),  // Orange
        Color.web("#FFFF00"),  // Yellow
        Color.web("#00FF00"),  // Green
        Color.web("#0000FF"),  // Blue
        Color.web("#4B0082"),  // Indigo
        Color.web("#8F00FF")   // Violet
    );

    @Override
    public void start(Stage primaryStage) {
        // Root layout
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: black;");

        // Main number label
        Label numberLabel = new Label("1");
        numberLabel.setTextFill(Color.RED);
        numberLabel.setFont(Font.font("SansSerif", FontWeight.BOLD, 290));

        // Exit button (top-right)
        Button exitButton = new Button("✕ Exit");
        exitButton.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; -fx-font-size: 18px;");
        exitButton.setOnAction(e -> Platform.exit());

        // Position exit button
        StackPane.setAlignment(exitButton, Pos.TOP_RIGHT);
        StackPane.setAlignment(numberLabel, Pos.CENTER);

        root.getChildren().addAll(numberLabel, exitButton);

        // Bind label text and color reactively
        numberLabel.textProperty().bind(currentNumber.asString());
        numberLabel.textFillProperty().bind(
            colorIndex.map(idx -> COLORS.get(idx.intValue() % COLORS.size()))
        );

        Scene scene = new Scene(root);

        // Keyboard handler (Q to quit)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.Q) {
                Platform.exit();
            }
        });

        primaryStage.setTitle("Rainbow Counting 1 ↔ 20");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint(""); // Hide the default hint
        primaryStage.show();

        // Use JavaFX Timeline for smooth, thread-safe animation
        // This eliminates manual threading, atomics, mutexes, and associated performance/synchronization issues
        Timeline timeline = new Timeline(
            new KeyFrame(Duration.millis(500), e -> {
                // Update number and direction
                int num = currentNumber.get();
                boolean up = countingUp.get();

                if (up) {
                    if (num < 20) {
                        currentNumber.set(num + 1);
                    } else {
                        countingUp.set(false);
                    }
                } else {
                    if (num > 1) {
                        currentNumber.set(num - 1);
                    } else {
                        countingUp.set(true);
                    }
                }

                // Cycle color
                colorIndex.set(colorIndex.get() + 1);
            })
        );

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
