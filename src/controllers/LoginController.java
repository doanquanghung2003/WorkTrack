package controllers;

import javafx.animation.RotateTransition;
import javafx.animation.Interpolator;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.ImageView;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {
    
    @FXML
    private ImageView rotatingImage;
    
    private RotateTransition rotateTransition;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupRotatingAnimation();
    }
    
    private void setupRotatingAnimation() {
        if (rotatingImage != null) {
            // Thiết lập điểm trục quay ở giữa hình ảnh
            rotatingImage.setRotate(0);
            
            // Tạo animation quay 360 độ
            rotateTransition = new RotateTransition();
            rotateTransition.setNode(rotatingImage);
            rotateTransition.setDuration(Duration.seconds(10)); // Thời gian quay 30 giây
            rotateTransition.setByAngle(360); // Quay 90 độ``
            rotateTransition.setCycleCount(RotateTransition.INDEFINITE); // Lặp vô hạn
            rotateTransition.setAutoReverse(false); // Không đảo chiều
            rotateTransition.setInterpolator(Interpolator.LINEAR); // Quay đều
            
            // Thiết lập trục quay ở giữa
            rotateTransition.setAxis(Rotate.Z_AXIS);
            
            // Bắt đầu animation
            rotateTransition.play();
        }
    }
    
    // Phương thức để dừng animation (có thể gọi từ bên ngoài)
    public void stopRotation() {
        if (rotateTransition != null) {
            rotateTransition.stop();
        }
    }
    
    // Phương thức để bắt đầu lại animation
    public void startRotation() {
        if (rotateTransition != null) {
            rotateTransition.play();
        }
    }
    
    // Phương thức để thay đổi tốc độ quay
    public void setRotationSpeed(double seconds) {
        if (rotateTransition != null) {
            rotateTransition.setDuration(Duration.seconds(seconds));
        }
    }
}
