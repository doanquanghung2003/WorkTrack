package application;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.animation.RotateTransition;
import javafx.animation.Interpolator;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

public class RotationDemo extends Application {
    
    private RotateTransition rotateTransition;
    private ImageView rotatingImage;
    
    @Override
    public void start(Stage primaryStage) {
        // Tạo ImageView với hình ảnh
        rotatingImage = new ImageView(new Image(getClass().getResourceAsStream("login.png")));
        rotatingImage.setFitHeight(400);
        rotatingImage.setFitWidth(400);
        rotatingImage.setPreserveRatio(true);
        
        // Tạo animation
        setupRotation();
        
        // Tạo controls
        Button startBtn = new Button("Bắt đầu quay");
        Button stopBtn = new Button("Dừng quay");
        Button resetBtn = new Button("Reset");
        
        Slider speedSlider = new Slider(5, 60, 30);
        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setMajorTickUnit(10);
        speedSlider.setMinorTickCount(5);
        
        // Xử lý sự kiện
        startBtn.setOnAction(e -> startRotation());
        stopBtn.setOnAction(e -> stopRotation());
        resetBtn.setOnAction(e -> resetRotation());
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            setRotationSpeed(newVal.doubleValue());
        });
        
        // Layout
        VBox controls = new VBox(10);
        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(20));
        controls.getChildren().addAll(
            new HBox(10, startBtn, stopBtn, resetBtn),
            speedSlider
        );
        
        StackPane imageContainer = new StackPane(rotatingImage);
        imageContainer.setPadding(new Insets(20));
        
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(imageContainer, controls);
        
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Demo Quay 360 Độ");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private void setupRotation() {
        rotateTransition = new RotateTransition();
        rotateTransition.setNode(rotatingImage);
        rotateTransition.setDuration(Duration.seconds(30));
        rotateTransition.setByAngle(360);
        rotateTransition.setCycleCount(RotateTransition.INDEFINITE);
        rotateTransition.setAutoReverse(false);
        rotateTransition.setInterpolator(Interpolator.LINEAR);
        rotateTransition.setAxis(Rotate.Z_AXIS);
    }
    
    private void startRotation() {
        if (rotateTransition != null) {
            rotateTransition.play();
        }
    }
    
    private void stopRotation() {
        if (rotateTransition != null) {
            rotateTransition.stop();
        }
    }
    
    private void resetRotation() {
        if (rotateTransition != null) {
            rotateTransition.stop();
            rotatingImage.setRotate(0);
        }
    }
    
    private void setRotationSpeed(double seconds) {
        if (rotateTransition != null) {
            rotateTransition.setDuration(Duration.seconds(seconds));
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
