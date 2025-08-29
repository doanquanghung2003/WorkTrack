package core;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class DialogManager {
	private static DialogManager instance = null;
	private final Map<String, Stage> dialogMap = new HashMap<>();
	private final Map<String, Object> controllerMap = new HashMap<>();

	public static DialogManager getInstance() {
		if (instance == null) {
			instance = new DialogManager();
		}
		return instance;
	}

	private DialogManager() {
	}

	public void showMyPopup(MyPopup popup) {
		showDialog(popup.getDialogKey(), popup.getFxmlPath(), null);
	}

	// Phương thức chung để hiển thị dialog với cache FXML
	private void showDialog(String dialogKey, String fxmlPath, DialogInitializer initializer) {
		Stage dialog = dialogMap.get(dialogKey);

		try {
			if (dialog == null || !dialog.isShowing()) {
				// Tải FXML mới mỗi lần
				FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
				Parent root = loader.load();
				Object controller = loader.getController();

				// Khởi tạo Scene
				Scene scene = new Scene(root);
				//controller..getStylesheets()
						//.add(Main.getInstance().getClass().getResource("application.css").toExternalForm());

				// Khởi tạo controller nếu cần
				if (initializer != null) {
					initializer.initialize(controller, dialog);
				}

				// Tạo Stage mới
				dialog = new Stage();
				dialog.setResizable(false);
				dialog.setScene(scene);
				dialog.initModality(Modality.APPLICATION_MODAL);
				dialog.initStyle(StageStyle.TRANSPARENT);
				dialog.centerOnScreen();

				// Lưu dialog và controller
				dialogMap.put(dialogKey, dialog);
				controllerMap.put(dialogKey, controller);

				// Xử lý sự kiện đóng
				final Stage finalDialog = dialog;
				dialog.setOnCloseRequest(event -> {
					finalDialog.close();
					freeDialog(dialogKey);
				});
				scene.setOnKeyPressed(event -> {
					if (event.getCode() == KeyCode.ESCAPE) {
						finalDialog.close();
						freeDialog(dialogKey);
					}
				});
			} else if (initializer != null) {
				// Tái sử dụng dialog, cập nhật dữ liệu
				Object controller = controllerMap.get(dialogKey);
				initializer.initialize(controller, dialog);
			}

			dialog.showAndWait();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// Giao diện để khởi tạo controller
	@FunctionalInterface
	private interface DialogInitializer {
		void initialize(Object controller, Stage stage);
	}

	public void closeMyPopup(MyPopup popup) {
		freeDialog(popup.getDialogKey());
	}

	// Giải phóng dialog
	private void freeDialog(String dialogKey) {
		Stage dialog = dialogMap.get(dialogKey);
		Object controller = controllerMap.get(dialogKey);
		if (controller != null && dialog != null) {
		//	MemoryCleanerUtil.freeMemory(controller, dialog); // Tích hợp MemoryCleanerUtil
		}
		if (dialog != null) {
			dialog.close();
		}

		dialogMap.remove(dialogKey);
		controllerMap.remove(dialogKey);
		// Không xóa fxmlCache tại đây để giữ cache cho lần sử dụng sau
	}

	// Đóng tất cả dialog và làm sạch cache
	public void closeAllDialogs() {
		for (Map.Entry<String, Stage> entry : dialogMap.entrySet()) {
			Stage dialog = entry.getValue();
			Object controller = controllerMap.get(entry.getKey());
			if (controller != null && dialog != null) {
				//MemoryCleanerUtil.freeMemory(controller, dialog);
			}
			if (dialog != null) {
				dialog.close();
			}
		}
		dialogMap.clear();
		controllerMap.clear();
	}

}
