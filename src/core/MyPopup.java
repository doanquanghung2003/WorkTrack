package core;

public enum MyPopup {
	// Task Management
	ADD_TASK("AddTask", "/fxml/AddTask.fxml"),
	EDIT_TASK("EditTask", "/fxml/EditTask.fxml"),
	TASK_DETAIL("TaskDetail", "/fxml/TaskDetailDialog.fxml"),
	
	// Calendar Management
	ADD_EVENT("AddEvent", "/fxml/AddEvent.fxml"),
	EDIT_EVENT("EditEvent", "/fxml/EditEvent.fxml"),
	
	// Mind Map Management
	ADD_MIND_MAP_NODE("AddMindMapNode", "/fxml/AddMindMapNode.fxml"),
	EDIT_MIND_MAP_NODE("EditMindMapNode", "/fxml/EditMindMapNode.fxml"),
	
	// Settings & Configuration
	SETTINGS("Settings", "/fxml/Settings.fxml"),
	USER_PROFILE("UserProfile", "/fxml/UserProfile.fxml"),
	
	// Legacy (giữ lại cho tương thích)
	ADD_RESERVATION("AddReservation", "/fxml/AddReservation.fxml"), 
	
	;

	private String dialogKey;
	private String fxmlPath;

	private MyPopup(String dialogKey, String fxmlPath) {
		this.dialogKey = dialogKey;
		this.fxmlPath = fxmlPath;
	}

	public String getDialogKey() {
		return dialogKey;
	}

	public String getFxmlPath() {
		return fxmlPath;
	}

	public void setDialogKey(String dialogKey) {
		this.dialogKey = dialogKey;
	}

	public void setFxmlPath(String fxmlPath) {
		this.fxmlPath = fxmlPath;
	}
}
