package controllers;

import models.MindMapNode;
import views.MindMapView;
import javafx.fxml.FXML;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import javafx.scene.input.ScrollEvent;
import javafx.scene.input.KeyCode;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

import core.DialogManager;
import core.MyPopup;

public class MindMapController {
    @FXML
    private Pane mindMapContainer;

    private MindMapView mindMapView;
    @FXML
    private ScrollPane mindMapScrollPane;

    @FXML
    public void initialize() {
        mindMapView = new MindMapView();
        MindMapNode root = new MindMapNode("Central Topic");
        mindMapView.setRoot(root);
        // Đặt MindMapView trực tiếp làm content của ScrollPane để ScrollPane điều khiển vùng nhìn
        mindMapScrollPane.setContent(mindMapView);
        mindMapScrollPane.setPannable(true);
        // Thiết lập kích thước nội dung lớn hơn viewport để có thể scroll
        mindMapView.setPrefSize(2000, 1200);
        mindMapView.setMinSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);
        mindMapView.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);
        // Đưa viewport về giữa nội dung
        mindMapScrollPane.setHvalue(0.5);
        mindMapScrollPane.setVvalue(0.5);

        setupZoomFunctionality();
    }

    private void setupZoomFunctionality() {
        mindMapView.setOnScroll((ScrollEvent event) -> {
            if (event.isControlDown()) {
                double zoomFactor = 1.1;
                double deltaY = event.getDeltaY();
                if (deltaY < 0) zoomFactor = 1.0 / zoomFactor;
                mindMapView.zoom(zoomFactor);
                event.consume();
            }
        });

        mindMapView.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.R) {
                mindMapView.resetView();
                event.consume();
            }
        });

        mindMapView.setFocusTraversable(true);

        mindMapView.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.LEFT) {
                mindMapView.translateX += 20;
                mindMapView.applyTransforms();
                event.consume();
            } else if (event.getCode() == KeyCode.RIGHT) {
                mindMapView.translateX -= 20;
                mindMapView.applyTransforms();
                event.consume();
            } else if (event.getCode() == KeyCode.UP) {
                mindMapView.translateY += 20;
                mindMapView.applyTransforms();
                event.consume();
            } else if (event.getCode() == KeyCode.DOWN) {
                mindMapView.translateY -= 20;
                mindMapView.applyTransforms();
                event.consume();
            } else if (event.getCode() == KeyCode.PLUS || event.getCode() == KeyCode.ADD) {
                mindMapView.zoom(1.2);
                event.consume();
            } else if (event.getCode() == KeyCode.MINUS || event.getCode() == KeyCode.SUBTRACT) {
                mindMapView.zoom(1.0 / 1.2);
                event.consume();
            }
        });
    }

    /**
     * Quay lại MainLayout
     * Sử dụng trong: MindMapLayout.fxml -> Button onAction="#backToMain"
     */
    @FXML
    private void backToMain() {
        // Đóng popup MindMap hiện tại
        Stage currentStage = (Stage) mindMapScrollPane.getScene().getWindow();
        if (currentStage != null) {
            currentStage.close();
        }
    }

    /**
     * Thêm node mới vào mind map
     * Sử dụng trong: MindMapLayout.fxml -> Button onAction="#addMindMapNode"
     */
    @FXML
    private void addMindMapNode() {
        // Hiển thị dialog thêm node mind map
        DialogManager.getInstance().showMyPopup(MyPopup.TASK_DETAIL);
    }

    /**
     * Hiển thị dialog lỗi
     */
    private void showErrorDialog(String title, String header, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }


}