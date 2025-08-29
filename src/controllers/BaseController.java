package controllers;

/**
 * Interface chuẩn cho các Controller trong hệ thống quản lý tiến độ công việc.
 * Định nghĩa các phương thức chung cần triển khai cho các controller con.
 */
public interface BaseController {

	/** 
	 * Khởi tạo view ban đầu 
	 * Sử dụng trong: MainController.initialize(), MindMapController.initialize(), 
	 * CalendarController.initialize(), CalendarControllerV1.initialize(), CalendarControllerV15.initialize()
	 */
	void initialize();

	/** 
	 * Nạp dữ liệu vào các thành phần giao diện (TableView, ComboBox...) 
	 * Sử dụng trong: Các controller khi cần load dữ liệu từ database
	 */
	void loadData();

	/** 
	 * Làm mới lại dữ liệu và giao diện về trạng thái ban đầu 
	 * Sử dụng trong: MindMapView.resetView(), MindMapView2.resetView(), các controller khi cần refresh
	 */
	void refresh();

	/** 
	 * Xử lý sự kiện khi nhấn nút thêm công việc 
	 * Sử dụng trong: TasksController.editTask(), CalendarController.addEvent()
	 */
	void handleAddTask();

	/** 
	 * Xử lý sự kiện khi nhấn nút sửa công việc 
	 * Sử dụng trong: TasksController.editTask()
	 */
	void handleEditTask();

	/** 
	 * Xử lý sự kiện khi nhấn nút xóa công việc 
	 * Sử dụng trong: TasksController.deleteTask()
	 */
	void handleDeleteTask();

	/** 
	 * Xử lý sự kiện khi nhấn nút xem chi tiết công việc 
	 * Sử dụng trong: TasksController.viewTask()
	 */
	void handleViewTask();

	/** 
	 * Xử lý sự kiện khi nhấn nút đóng dialog 
	 * Sử dụng trong: TasksController.closeDialog()
	 */
	void handleCloseDialog();

	/** 
	 * Xử lý sự kiện khi nhấn nút thêm sự kiện lịch 
	 * Sử dụng trong: CalendarController.addEvent(), CalendarControllerV1.addEvent(), CalendarControllerV15.addEvent()
	 */
	void handleAddEvent();

	/** 
	 * Xử lý sự kiện khi nhấn nút chuyển tháng trước 
	 * Sử dụng trong: CalendarController.previousMonth(), CalendarControllerV1.previousMonth(), CalendarControllerV15.previousMonth()
	 */
	void handlePreviousMonth();

	/** 
	 * Xử lý sự kiện khi nhấn nút chuyển tháng sau 
	 * Sử dụng trong: CalendarController.nextMonth(), CalendarControllerV1.nextMonth(), CalendarControllerV15.nextMonth()
	 */
	void handleNextMonth();

	/** 
	 * Xử lý sự kiện khi nhấn nút về ngày hôm nay 
	 * Sử dụng trong: CalendarController.goToToday(), CalendarControllerV1.goToToday(), CalendarControllerV15.goToToday()
	 */
	void handleGoToToday();

	/** 
	 * Xử lý sự kiện khi nhấn nút điều hướng trang chủ 
	 * Sử dụng trong: MainController.loadHome()
	 */
	void handleLoadHome();

	/** 
	 * Xử lý sự kiện khi nhấn nút điều hướng công việc 
	 * Sử dụng trong: MainController.loadTasks()
	 */
	void handleLoadTasks();

	/** 
	 * Xử lý sự kiện khi nhấn nút điều hướng thông báo 
	 * Sử dụng trong: MainController.loadNotifications()
	 */
	void handleLoadNotifications();

	/** 
	 * Xử lý sự kiện khi nhấn nút điều hướng lịch 
	 * Sử dụng trong: MainController.loadCalendar()
	 */
	void handleLoadCalendar();

	/** 
	 * Xử lý sự kiện khi nhấn nút điều hướng báo cáo 
	 * Sử dụng trong: MainController.loadReports()
	 */
	void handleLoadReports();

	/** 
	 * Xử lý sự kiện khi nhấn nút điều hướng nhóm 
	 * Sử dụng trong: MainController.loadTeam()
	 */
	void handleLoadTeam();

	/** 
	 * Xử lý sự kiện khi nhấn nút điều hướng cài đặt 
	 * Sử dụng trong: MainController.loadSettings()
	 */
	void handleLoadSettings();

	/** 
	 * Xử lý sự kiện khi nhấn nút hiển thị chi tiết 
	 * Sử dụng trong: TasksController.showDetails()
	 */
	void handleShowDetails();

	/** 
	 * Xử lý sự kiện khi nhấn nút hiển thị bình luận 
	 * Sử dụng trong: TasksController.showComments()
	 */
	void handleShowComments();

	// ========== MIND MAP VIEW METHODS ==========
	
	/** 
	 * Thiết lập node gốc cho mind map 
	 * Sử dụng trong: MindMapController.initialize() -> mindMapView.setRoot(root)
	 * Định nghĩa trong: MindMapView.setRoot(), MindMapView2.setRoot()
	 */
	void setMindMapRoot(Object root);

	/** 
	 * Reset view về trạng thái ban đầu (zoom = 1.0, translate = 0) 
	 * Sử dụng trong: MindMapController.setOnKeyPressed() -> mindMapView.resetView()
	 * Định nghĩa trong: MindMapView.resetView(), MindMapView2.resetView()
	 */
	void resetMindMapView();

	/** 
	 * Zoom mind map với hệ số zoom và tọa độ trung tâm 
	 * Sử dụng trong: MindMapController.setOnScroll() -> mindMapView.zoom(zoomFactor)
	 * Định nghĩa trong: MindMapView.zoom(double, double, double), MindMapView2.zoom(double, double, double)
	 */
	void zoomMindMap(double zoomFactor, double centerX, double centerY);

	/** 
	 * Zoom mind map với hệ số zoom 
	 * Sử dụng trong: MindMapController.setOnKeyPressed() -> mindMapView.zoom(1.2), mindMapView.zoom(1.0/1.2)
	 * Định nghĩa trong: MindMapView.zoom(double), MindMapView2.zoom(double)
	 */
	void zoomMindMap(double zoomFactor);

	/** 
	 * Áp dụng các transform (translate, scale) cho mind map 
	 * Sử dụng trong: MindMapController.setOnKeyPressed() -> mindMapView.applyTransforms()
	 * Định nghĩa trong: MindMapView.applyTransforms(), MindMapView2.applyTransforms()
	 */
	void applyMindMapTransforms();

	/** 
	 * Vẽ lại mind map 
	 * Sử dụng trong: MindMapController.initialize() -> mindMapView.setRoot() -> drawMindMap()
	 * Định nghĩa trong: MindMapView.drawMindMap(), MindMapView2.drawMindMap()
	 */
	void drawMindMap();

	// ========== DIALOG MANAGEMENT METHODS ==========
	
	/** 
	 * Hiển thị dialog thêm công việc 
	 * Sử dụng trong: TasksController.handleAddTask() -> DialogManager.getInstance().showMyPopup(MyPopup.ADD_TASK)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showAddTaskDialog();

	/** 
	 * Hiển thị dialog sửa công việc 
	 * Sử dụng trong: TasksController.handleEditTask() -> DialogManager.getInstance().showMyPopup(MyPopup.EDIT_TASK)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showEditTaskDialog();

	/** 
	 * Hiển thị dialog chi tiết công việc 
	 * Sử dụng trong: TasksController.handleViewTask() -> DialogManager.getInstance().showMyPopup(MyPopup.TASK_DETAIL)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showTaskDetailDialog();

	/** 
	 * Hiển thị dialog thêm sự kiện lịch 
	 * Sử dụng trong: CalendarController.handleAddEvent() -> DialogManager.getInstance().showMyPopup(MyPopup.ADD_EVENT)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showAddEventDialog();

	/** 
	 * Hiển thị dialog sửa sự kiện lịch 
	 * Sử dụng trong: CalendarController.handleEditEvent() -> DialogManager.getInstance().showMyPopup(MyPopup.EDIT_EVENT)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showEditEventDialog();

	/** 
	 * Hiển thị dialog thêm node mind map 
	 * Sử dụng trong: MindMapController.handleAddNode() -> DialogManager.getInstance().showMyPopup(MyPopup.ADD_MIND_MAP_NODE)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showAddMindMapNodeDialog();

	/** 
	 * Hiển thị dialog sửa node mind map 
	 * Sử dụng trong: MindMapController.handleEditNode() -> DialogManager.getInstance().showMyPopup(MyPopup.EDIT_MIND_MAP_NODE)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showEditMindMapNodeDialog();

	/** 
	 * Hiển thị dialog cài đặt 
	 * Sử dụng trong: MainController.handleLoadSettings() -> DialogManager.getInstance().showMyPopup(MyPopup.SETTINGS)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showSettingsDialog();

	/** 
	 * Hiển thị dialog thông tin người dùng 
	 * Sử dụng trong: MainController.handleUserProfile() -> DialogManager.getInstance().showMyPopup(MyPopup.USER_PROFILE)
	 * Định nghĩa trong: DialogManager.showMyPopup()
	 */
	void showUserProfileDialog();

	/** 
	 * Đóng dialog hiện tại 
	 * Sử dụng trong: Các controller khi cần đóng dialog -> DialogManager.getInstance().closeMyPopup(popup)
	 * Định nghĩa trong: DialogManager.closeMyPopup()
	 */
	void closeCurrentDialog();

	/** 
	 * Đóng tất cả dialog 
	 * Sử dụng trong: MainController.handleLogout() -> DialogManager.getInstance().closeAllDialogs()
	 * Định nghĩa trong: DialogManager.closeAllDialogs()
	 */
	void closeAllDialogs();
}
