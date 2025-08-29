package controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.application.Platform;

public class MainController {
    
    @FXML
    private VBox contentArea;
    @FXML private Button btnHome;
    @FXML private Button btnTasks;
    @FXML private Button btnNotifications;
    @FXML private Button btnReports;
    @FXML private Button btnTeam;
    @FXML private Button btnCalendar;
    @FXML private Button btnSettings;
    
    // Phương thức để tải nội dung vào vùng giữa
    private void loadContent(String fxmlFile) {
        try {
            // Xóa nội dung cũ
            contentArea.getChildren().clear();
            
            // Tải nội dung mới
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
            Node content = loader.load();
            
            // Thêm nội dung mới vào vùng giữa
            contentArea.getChildren().add(content);
            
        } catch (IOException e) {
            e.printStackTrace();
            // Xử lý lỗi nếu cần
        }
    }
    
    // Các phương thức xử lý sự kiện khi nhấn các nút menu
    @FXML
    private void loadHome() {
        loadContent("Home.fxml");
        updateActiveButton("home");
    }
    
    @FXML
    private void loadNotifications() {
        loadContent("Notifications.fxml");
        updateActiveButton("notifications");
    }
    
    @FXML
    private void loadTasks() {
        loadContent("Tasks.fxml");
        updateActiveButton("tasks");
    }
    
    @FXML
    private void loadReports() {
        loadContent("ReportsContent.fxml");
        updateActiveButton("reports");
    }
    
    @FXML
    private void loadTeam() {
        loadContent("TeamContent.fxml");
        updateActiveButton("team");
    }
    
    @FXML
    private void loadCalendar() {
        loadContent("Calendar.fxml");
        updateActiveButton("calendar");
    }
    
    @FXML
    private void loadSettings() {
        loadContent("SettingsContent.fxml");
        updateActiveButton("settings");
    }
    
    // Phương thức cập nhật trạng thái active của các nút
    private void updateActiveButton(String activeButton) {
        List<Button> buttons = new ArrayList<>();
        buttons.add(btnHome);
        buttons.add(btnTasks);
        buttons.add(btnReports);
        buttons.add(btnTeam);
        buttons.add(btnNotifications);
        buttons.add(btnCalendar);
        buttons.add(btnSettings);

        for (Node node : buttons) {
            if (node != null) node.getStyleClass().remove("nav-active");
        }

        Button target = null;
        switch (activeButton) {
            case "home": target = btnHome; break;
            case "tasks": target = btnTasks; break;
            case "reports": target = btnReports; break;
            case "team": target = btnTeam; break;
            case "notifications": target = btnNotifications; break;
            case "calendar": target = btnCalendar; break;
            case "settings": target = btnSettings; break;
        }

        if (target != null) {
            target.getStyleClass().add("nav-active");
        }
    }
    
    // Phương thức khởi tạo controller
    @FXML
    public void initialize() {
        // Tải trang chủ mặc định khi khởi động
        Platform.runLater(() -> {
            loadHome();
        });
    }
}
