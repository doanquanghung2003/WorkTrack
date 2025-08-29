package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import java.io.IOException;

import core.DialogManager;
import core.MyPopup;

public class HomeController {

    @FXML
    private void initialize() {
        // Khởi tạo controller khi FXML được load
    }

    /**
     * Chuyển đến MindMap Layout
     * Sử dụng trong: Home.fxml -> Button onAction="#openMindMap"
     */
    @FXML
    private void openMindMap() {
        try {
            // Load MindMapLayout FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MindMapLayout.fxml"));
            Parent mindMapRoot = loader.load();
            
            // Lấy controller của MindMap
            MindMapController mindMapController = loader.getController();
            
            // Tạo Scene mới
            Scene mindMapScene = new Scene(mindMapRoot);
            
            // Tạo Stage mới cho MindMap như popup
            Stage mindMapStage = new Stage();
            mindMapStage.setScene(mindMapScene);
            mindMapStage.setTitle("WorkTrack - Mind Map");
            mindMapStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            mindMapStage.setResizable(true);
            mindMapStage.setMinWidth(800);
            mindMapStage.setMinHeight(600);
            mindMapStage.setMaximized(false);
            mindMapStage.centerOnScreen();
            mindMapStage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            showErrorDialog("Lỗi", "Không thể mở Mind Map", e.getMessage());
        }
    }

    /**
     * Mở dialog thêm công việc mới
     * Sử dụng trong: Home.fxml -> Button onAction="#addNewTask"
     */
    @FXML
    private void addNewTask() {
        // Hiển thị dialog thêm công việc
        DialogManager.getInstance().showMyPopup(MyPopup.ADD_TASK);
    }

    /**
     * Tìm kiếm công việc
     * Sử dụng trong: Home.fxml -> TextField onAction="#searchTasks"
     */
    @FXML
    private void searchTasks() {
        // TODO: Implement search functionality
        System.out.println("Searching tasks...");
    }

    /**
     * Lọc công việc
     * Sử dụng trong: Home.fxml -> Button onAction="#filterTasks"
     */
    @FXML
    private void filterTasks() {
        // TODO: Implement filter functionality
        System.out.println("Filtering tasks...");
    }

    /**
     * Xem chi tiết công việc
     * Sử dụng trong: Home.fxml -> Label onMouseClicked="#viewTaskDetail"
     */
    @FXML
    private void viewTaskDetail() {
        // Hiển thị dialog chi tiết công việc
        DialogManager.getInstance().showMyPopup(MyPopup.TASK_DETAIL);
    }

    /**
     * Quay lại MainLayout
     * Sử dụng trong: MindMapLayout -> Button onAction="#backToMain"
     */
    @FXML
    private void backToMain() {
        try {
            // Load MainLayout FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainLayout.fxml"));
            Parent mainRoot = loader.load();
            
            // Tạo Scene mới
            Scene mainScene = new Scene(mainRoot);
            
            // Tạo Stage mới cho MainLayout
            Stage mainStage = new Stage();
            mainStage.setScene(mainScene);
            mainStage.setTitle("WorkTrack - Thông báo");
            mainStage.setMaximized(true);
            mainStage.show();
            
        } catch (IOException e) {
            e.printStackTrace();
            showErrorDialog("Lỗi", "Không thể quay lại trang chính", e.getMessage());
        }
    }

    /**
     * Hiển thị dialog lỗi
     */
    private void showErrorDialog(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }


}
