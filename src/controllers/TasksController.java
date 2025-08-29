package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import java.io.IOException;

import core.DialogManager;
import core.MyPopup;

public class TasksController {
    
    @FXML
    private VBox detailsTab;
    
    @FXML
    private VBox commentsTab;
    
    @FXML
    public void viewTask() {
        // Sử dụng DialogManager thay vì tạo dialog thủ công
        DialogManager.getInstance().showMyPopup(MyPopup.TASK_DETAIL);
    }
    
    @FXML
    public void editTask() {
        DialogManager.getInstance().showMyPopup(MyPopup.EDIT_TASK);
    }
    
    @FXML
    public void deleteTask() {
        // Hiển thị dialog xác nhận xóa
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xác nhận xóa");
        alert.setHeaderText("Bạn có chắc chắn muốn xóa công việc này?");
        alert.setContentText("Hành động này không thể hoàn tác.");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // TODO: Implement delete task functionality
                System.out.println("Delete task confirmed");
            }
        });
    }
    
    @FXML
    public void showDetails() {
        detailsTab.setVisible(true);
        commentsTab.setVisible(false);
        updateTabStyles(true, false);
    }
    
    @FXML
    public void showComments() {
        detailsTab.setVisible(false);
        commentsTab.setVisible(true);
        updateTabStyles(false, true);
    }
    
    @FXML
    public void closeDialog() {
        // Đóng dialog hiện tại
        Stage stage = null;
        
        // Tìm Stage từ các node khác nhau
        if (detailsTab != null && detailsTab.getScene() != null) {
            stage = (Stage) detailsTab.getScene().getWindow();
        } else {
            // Fallback: tạo Stage mới nếu không tìm thấy
            stage = new Stage();
        }
        
        if (stage != null) {
            stage.close();
        }
    }
    
    private void updateTabStyles(boolean detailsActive, boolean commentsActive) {
        // Update tab button styles based on active state
        // This would be implemented with proper CSS class management
    }
    
    // Phương thức để thêm công việc mới
    @FXML
    public void addTask() {
        DialogManager.getInstance().showMyPopup(MyPopup.ADD_TASK);
    }
    
    /**
     * Lưu task mới
     * Sử dụng trong: AddTask.fxml -> Button onAction="#saveTask"
     */
    @FXML
    public void saveTask() {
        // TODO: Implement save task functionality
        System.out.println("Saving new task...");
        
        // Hiển thị thông báo thành công
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thành công");
        alert.setHeaderText("Công việc đã được thêm thành công!");
        alert.setContentText("Công việc mới đã được lưu vào hệ thống.");
        
        alert.showAndWait().ifPresent(response -> {
            closeDialog();
        });
    }
    
    private void showTaskDetailDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TaskDetailDialog.fxml"));
            Scene scene = new Scene(loader.load());
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Chi tiết công việc");
            dialogStage.setScene(scene);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setResizable(false);
            dialogStage.setMinWidth(600);
            dialogStage.setMinHeight(500);
            
            // Set controller for the dialog
            TasksController dialogController = loader.getController();
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
} 