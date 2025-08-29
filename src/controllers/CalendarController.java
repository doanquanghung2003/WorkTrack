package controllers;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;

import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.input.MouseButton;
import javafx.scene.Cursor;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;

import core.DialogManager;
import core.MyPopup;
import core.TooltipUltil;

 

public class CalendarController {
    @FXML private Label monthYearLabel;
    @FXML private VBox timelineContent;
    @FXML private VBox todayTasksContainer;
    @FXML private Label todayDateLabel;
    @FXML private VBox timelineBlock;
    @FXML private VBox monthBlock;
    @FXML private GridPane monthGrid;
    @FXML private Button toggleViewButton;
    @FXML private DatePicker datePicker;
    private List<Integer> monthTaskDays = new ArrayList<>();
    @FXML private StackPane contentWrapper;
    @FXML private ScrollPane timelineScroll;
    @FXML private Pane overlayPane;
    @FXML private Pane backgroundPane;
    
    private YearMonth currentYearMonth;
    private final DateTimeFormatter monthYearFormatter = DateTimeFormatter.ofPattern("MMMM, yyyy", new Locale("vi", "VN"));
    private final Map<LocalDate, List<Task>> tasksByDate = new HashMap<>();

    @FXML
    public void initialize() {
        currentYearMonth = YearMonth.now();
        // Đảm bảo contentWrapper luôn ít nhất cao bằng viewport để các đường kẻ kéo hết
        if (timelineScroll != null && contentWrapper != null) {
            timelineScroll.viewportBoundsProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    double viewportHeight = newVal.getHeight();
                    contentWrapper.setMinHeight(viewportHeight);
                    if (overlayPane != null) overlayPane.setMinHeight(viewportHeight);
                    if (backgroundPane != null) backgroundPane.setMinHeight(viewportHeight);
                }
            });
        }
        updateView();
    }
    
    private void updateView() {
        if (monthYearLabel != null) {
            monthYearLabel.setText("");
        }
        if (datePicker != null) {
            datePicker.setValue(currentYearMonth.atDay(1));
        }
        updateTimelineHeader();
        updateTimelineContent();
        updateTodayTasks();
        updateMonthGrid();
    }
    
    private void updateTimelineHeader() {
        // This method is no longer needed as timelineDaysHeader is removed.
        // The header is now part of the timelineContent.
    }
    
    private VBox createDayHeader(LocalDate date) {
        VBox dayHeader = new VBox(4);
        dayHeader.getStyleClass().add("day-header");
        dayHeader.setAlignment(Pos.CENTER);
        // Đặt nền trong suốt để màu giống nền phía sau
        dayHeader.setStyle("-fx-background-color: transparent;");

        // Hiển thị thứ (viết tắt)
        Label dayName = new Label(date.format(DateTimeFormatter.ofPattern("EEE", new Locale("vi"))));
        dayName.getStyleClass().add("day-name");

        // Hiển thị ngày/tháng
        Label dayNumber = new Label(date.format(DateTimeFormatter.ofPattern("d/M")));
        dayNumber.getStyleClass().add("day-number");

        if (date.equals(LocalDate.now())) {
            dayNumber.setStyle("-fx-text-fill: #1a73e8; -fx-font-weight: bold;");
            dayHeader.getStyleClass().add("odd-day");
        }
        // Gắn class odd/even để tăng độ tương phản qua CSS
        dayHeader.getStyleClass().add((date.getDayOfMonth() % 2 == 1) ? "odd-day" : "even-day");

        dayHeader.getChildren().addAll(dayName, dayNumber);
        return dayHeader;
    }
    
    private static final double DAY_CELL_WIDTH = 100.0;

    private void updateTimelineContent() {
        timelineContent.getChildren().clear();

        // Dòng đầu tiên: header ngày
        HBox headerRow = new HBox();
        headerRow.getStyleClass().add("timeline-header"); 

        LocalDate date = currentYearMonth.atDay(1);
        while (date.getMonth() == currentYearMonth.getMonth()) {
            VBox dayHeader = createDayHeader(date);
            headerRow.getChildren().add(dayHeader);
            date = date.plusDays(1);
        }
        timelineContent.getChildren().add(headerRow);

        // Các dòng công việc với thanh liên tục (5 dòng tương ứng 5 trạng thái)
        for (int i = 0; i < 5; i++) {
            String taskName = "Cong vise " + (char)('A' + i);
            StackPane taskRow = createTaskRowWithContinuousBar(taskName);
            timelineContent.getChildren().add(taskRow);
        }

        int daysInMonth = currentYearMonth.lengthOfMonth();
        double contentWidth = daysInMonth * DAY_CELL_WIDTH;
        timelineContent.setMinWidth(contentWidth);
        timelineContent.setPrefWidth(contentWidth);
        timelineContent.setMaxWidth(Region.USE_COMPUTED_SIZE);

        if (overlayPane != null) {
            overlayPane.getChildren().clear();
            overlayPane.setMinWidth(contentWidth);
            overlayPane.setPrefWidth(contentWidth);
            overlayPane.setMaxWidth(Region.USE_COMPUTED_SIZE);
        }
        if (backgroundPane != null) {
            backgroundPane.getChildren().clear();
            backgroundPane.setMinWidth(contentWidth);
            backgroundPane.setPrefWidth(contentWidth);
            backgroundPane.setMaxWidth(Region.USE_COMPUTED_SIZE);
        }

        Platform.runLater(this::updateOverlayLayers);
    }

    private void updateMonthGrid() {
        if (monthGrid == null) return;
        monthGrid.getChildren().clear();
        monthGrid.getColumnConstraints().clear();
        monthGrid.getRowConstraints().clear();

        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        int firstDayIdx = firstOfMonth.getDayOfWeek().getValue() % 7; // Sunday=0
        int daysInMonth = currentYearMonth.lengthOfMonth();

        // Chọn 5 ngày để hiển thị công việc demo cho toàn tháng (mỗi ngày đại diện 1 trạng thái)
        monthTaskDays.clear();
        int[] candidates = new int[] {3, 10, 15, 22, 28};
        for (int d : candidates) if (d <= daysInMonth) monthTaskDays.add(d);

        // 7 cột đều nhau
        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 7.0);
            monthGrid.getColumnConstraints().add(cc);
        }

        int totalCells = firstDayIdx + daysInMonth;
        int rows = (int) Math.ceil(totalCells / 7.0);

        // Hàng tiêu đề thứ trong tuần
        RowConstraints headerRc = new RowConstraints();
        headerRc.setMinHeight(32);
        headerRc.setPrefHeight(32);
        monthGrid.getRowConstraints().add(headerRc);

        // Các hàng ngày
        for (int r = 0; r < rows; r++) {
            RowConstraints rc = new RowConstraints();
            rc.setMinHeight(140);
            rc.setPrefHeight(140);
            monthGrid.getRowConstraints().add(rc);
        }

        // Thêm nhãn thứ (CN..T7)
        String[] weekdays = {"CN", "T2", "T3", "T4", "T5", "T6", "T7"};
        for (int c = 0; c < 7; c++) {
            Label w = new Label(weekdays[c]);
            w.getStyleClass().add("month-header-label");
            w.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(w, Priority.ALWAYS);
            w.setAlignment(Pos.CENTER);
            monthGrid.add(w, c, 0);
        }

        int row = 1, col = 0; // bắt đầu từ hàng sau tiêu đề

        // Ô của tháng trước để lấp đầy đầu dòng
        YearMonth prevMonthYM = currentYearMonth.minusMonths(1);
        int prevMonthDays = prevMonthYM.lengthOfMonth();
        for (int i = 0; i < firstDayIdx; i++) {
            int dayNum = prevMonthDays - firstDayIdx + 1 + i;
            VBox cell = createMonthCell(dayNum, true);
            monthGrid.add(cell, col++, row);
        }

        // Ô của tháng hiện tại
        for (int day = 1; day <= daysInMonth; day++) {
            if (col == 7) { col = 0; row++; }
            VBox cell = createMonthCell(day, false);
            monthGrid.add(cell, col++, row);
        }

        // Ô của tháng sau để lấp đầy cuối dòng
        int nextDay = 1;
        while (col != 0) {
            VBox cell = createMonthCell(nextDay++, true);
            monthGrid.add(cell, col++, row);
            if (col == 7) break;
        }
    }

    private VBox createMonthCell(int dayNumber, boolean isOtherMonth) {
        VBox cell = new VBox(6);
        cell.getStyleClass().add("calendar-day");
        if (isOtherMonth) {
            cell.getStyleClass().add("other-month");
        }
        cell.setPrefSize(180, 120);
        cell.setPadding(new Insets(8));

        Label dayLabel = new Label(String.valueOf(dayNumber));
        dayLabel.getStyleClass().add("day-number");
        cell.getChildren().add(dayLabel);

        // Hiển thị tối đa 5 công việc cho CẢ THÁNG: chỉ render ở các ngày được chọn
        if (!isOtherMonth && monthTaskDays.contains(dayNumber)) {
            VBox tasksBox = new VBox(4);
            tasksBox.getStyleClass().add("month-tasks");
            tasksBox.setCursor(Cursor.HAND);

            // Chip nhóm
            HBox groupChip = createChip("Công việc", "chip-group");
            tasksBox.getChildren().add(groupChip);

            // Chip trạng thái: map theo thứ tự 5 trạng thái
            String[] statusTexts = {"Quá hạn", "Hoàn thành", "Đang làm", "Chưa bắt đầu", "Chờ"};
            String[] statusClasses = {"chip-overdue", "chip-done", "chip-inprogress", "chip-notstarted", "chip-waiting"};
            int idx = monthTaskDays.indexOf(dayNumber);
            if (idx >= 0 && idx < statusTexts.length) {
                HBox statusChip = createChip(statusTexts[idx], statusClasses[idx]);
                tasksBox.getChildren().add(statusChip);
            }

            // Tooltip + Click mở popup chi tiết công việc theo ngày
            Tooltip tooltip = new Tooltip("Công việc ngày " + dayNumber);
            TooltipUltil.setTooltipTiming(tooltip, 50, 3000);
            Tooltip.install(tasksBox, tooltip);
            attachTooltip(tasksBox, tooltip, 50, 3000);

            tasksBox.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    DialogManager.getInstance().showMyPopup(MyPopup.TASK_DETAIL);
                    event.consume();
                }
            });

            cell.getChildren().add(tasksBox);
        }
        return cell;
    }

    private HBox createChip(String text, String styleClass) {
        HBox chip = new HBox(6);
        chip.getStyleClass().addAll("chip", styleClass);
        Region dot = new Region();
        dot.getStyleClass().add("chip-dot");
        Label label = new Label(text);
        chip.getChildren().addAll(dot, label);
        return chip;
    }

    @FXML
    private void toggleViewMode() {
        if (timelineBlock == null || monthBlock == null || toggleViewButton == null) return;
        boolean showTimeline = timelineBlock.isVisible();
        timelineBlock.setVisible(!showTimeline);
        timelineBlock.setManaged(!showTimeline);
        monthBlock.setVisible(showTimeline);
        monthBlock.setManaged(showTimeline);
        toggleViewButton.setText(showTimeline ? "Dạng timeline" : "Dạng tháng");
    }
    
    private StackPane createTaskRowWithContinuousBar(String taskName) {
        StackPane row = new StackPane();
        row.setPrefHeight(30);
        row.setAlignment(Pos.TOP_LEFT);  // Thêm dòng này để căn chỉnh nội dung
    
        // Layer 1: HBox các cell ngày
        HBox days = new HBox();
        for (int i = 1; i <= currentYearMonth.lengthOfMonth(); i++) {
            Region cell = new Region();
            cell.setPrefSize(100, 30);
            cell.getStyleClass().add("timeline-day-cell");
            cell.getStyleClass().add((i % 2 == 1) ? "odd-day" : "even-day");
            // Màu nền cột ngày lẻ giống màu nền (trong suốt)
            cell.setStyle("-fx-background-color: transparent;");
            days.getChildren().add(cell);
        }
        row.getChildren().add(days);
    
        // Xác định phạm vi ngày cho từng công việc
        int startDay = 1, endDay = 31;
        String color = "";
    
        // Gán màu theo 5 trạng thái trong legend
        // A: Quá hạn (Đỏ), B: Hoàn thành (Xanh lá), C: Đang làm (Xanh dương),
        // D: Chưa bắt đầu (Xám), E: Chờ (Vàng nhạt)
        switch (taskName) {
            case "Cong vise A":
                startDay = 1; endDay = 3; color = "#d93025"; break;      // Quá hạn
            case "Cong vise B":
                startDay = 4; endDay = 8; color = "#188038"; break;      // Hoàn thành
            case "Cong vise C":
                startDay = 6; endDay = 10; color = "#1a73e8"; break;     // Đang làm
            case "Cong vise D":
                startDay = 12; endDay = 18; color = "#5f6368"; break;    // Chưa bắt đầu
            case "Cong vise E":
                startDay = 15; endDay = 22; color = "#b58105"; break;    // Chờ
        }
        endDay = Math.min(endDay, currentYearMonth.lengthOfMonth());
    
        // Layer 2: taskBar
        HBox taskBar = new HBox();
        taskBar.getStyleClass().add("timeline-task-bar");
        taskBar.setStyle("-fx-background-color: " + color + "; " +
                         "-fx-padding: 2px 6px; " +
                         "-fx-min-height: 14px; " +
                         "-fx-alignment: center-left;");
        double barWidth = (endDay - startDay + 1) * 100;
        taskBar.setPrefWidth(barWidth);
        taskBar.setMinWidth(barWidth);
        taskBar.setMaxWidth(barWidth);
        taskBar.setCursor(Cursor.HAND);
    
        Label label = new Label(taskName);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");
        taskBar.getChildren().add(label);
    
        // Đặt vị trí tuyệt đối cho taskBar
        taskBar.setTranslateX((startDay - 1) * 100.0); 
        
        // Đảm bảo StackPane không cắt bớt nội dung
        row.setMinWidth((currentYearMonth.lengthOfMonth()) * 100.0);
        
        // Tooltip + Click mở popup chi tiết công việc
        Tooltip tooltip = new Tooltip("Chi tiết: " + taskName + " (" + startDay + "→" + endDay + ")");
        TooltipUltil.setTooltipTiming(tooltip, 50, 3000);
        Tooltip.install(taskBar, tooltip);
        attachTooltip(taskBar, tooltip, 50, 3000);

        taskBar.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                DialogManager.getInstance().showMyPopup(MyPopup.TASK_DETAIL);
                event.consume();
            }
        });

        row.getChildren().add(taskBar);
        return row;
    }

    private void attachTooltip(Node targetNode, Tooltip tooltip, int delayMs, int showMs) {
        PauseTransition showDelay = new PauseTransition(Duration.millis(delayMs));
        PauseTransition autoHide = new PauseTransition(Duration.millis(showMs));

        targetNode.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            showDelay.stop();
            autoHide.stop();
            showDelay.setOnFinished(ev -> {
                Bounds screenBounds = targetNode.localToScreen(targetNode.getBoundsInLocal());
                double x = (screenBounds != null) ? screenBounds.getMinX() + 10 : e.getScreenX() + 10;
                double y = (screenBounds != null) ? screenBounds.getMaxY() + 10 : e.getScreenY() + 10;
                tooltip.show(targetNode, x, y);
                autoHide.playFromStart();
            });
            showDelay.playFromStart();
        });

        targetNode.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            showDelay.stop();
            autoHide.stop();
            tooltip.hide();
        });

        targetNode.addEventHandler(MouseEvent.MOUSE_MOVED, e -> {
            if (tooltip.isShowing()) {
                tooltip.setAnchorX(e.getScreenX() + 10);
                tooltip.setAnchorY(e.getScreenY() + 10);
            }
        });

        autoHide.setOnFinished(e -> tooltip.hide());
    }

    private void updateOverlayLayers() {
        if (contentWrapper == null) return;
        if (backgroundPane != null) backgroundPane.getChildren().clear();
        if (overlayPane != null) overlayPane.getChildren().clear();

        drawBackgroundStripes();
        drawDayDividers();
        drawTodayLine();
    }

    private void drawBackgroundStripes() {
        if (backgroundPane == null || contentWrapper == null) return;
        int days = currentYearMonth.lengthOfMonth();
        // Vẽ nền xen kẽ cho cột ngày (lẻ/chẵn)
        for (int day = 1; day <= days; day++) {
            double x = (day - 1) * DAY_CELL_WIDTH;
            Rectangle stripe = new Rectangle(x, 0, DAY_CELL_WIDTH, 0);
            stripe.heightProperty().bind(contentWrapper.heightProperty());
            // Ngày lẻ có nền rất nhạt, ngày chẵn trong suốt
            stripe.setFill((day % 2 == 1) ? Color.web("#f7f9fc") : Color.TRANSPARENT);
            stripe.setMouseTransparent(true);
            backgroundPane.getChildren().add(stripe);
        }
    }

    private void drawDayDividers() {
        if (overlayPane == null || contentWrapper == null) return;
        int days = currentYearMonth.lengthOfMonth();
        // Vẽ các đường kẻ dọc ở ranh giới từng ngày, kéo dài hết chiều cao nội dung
        for (int i = 0; i <= days; i++) {
            double x = i * DAY_CELL_WIDTH;
            Line divider = new Line(x, 0, x, 0);
            divider.endYProperty().bind(contentWrapper.heightProperty());
            divider.setStroke(Color.web("#e0e0e0"));
            divider.setStrokeWidth(1);
            divider.setMouseTransparent(true);
            overlayPane.getChildren().add(divider);
        }
    }

    private void drawTodayLine() {
        LocalDate today = LocalDate.now();
        if (!YearMonth.from(today).equals(currentYearMonth)) return;

        double x = (today.getDayOfMonth() - 0.5) * DAY_CELL_WIDTH;
        Line line = new Line(x, 0, x, 0);
        line.endYProperty().bind(contentWrapper.heightProperty());
        line.setStroke(Color.web("#d93025"));
        line.setStrokeWidth(2);
        line.setMouseTransparent(true);
        if (overlayPane != null) overlayPane.getChildren().add(line);
    }
    
    private VBox createEmptyCell(LocalDate date) {
        VBox cell = new VBox();
        cell.setMinWidth(100);
        cell.setPrefHeight(60);
        
        // Highlight today's cell
        if (date.equals(LocalDate.now())) {
            cell.setStyle("-fx-background-color: #f8f9ff;");
        }
        
        return cell;
    }
    
    private void updateTodayTasks() {
        if (todayTasksContainer == null || todayDateLabel == null) {
            return;
        }
        todayTasksContainer.getChildren().clear();
        LocalDate today = LocalDate.now();
        todayDateLabel.setText(today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", new Locale("vi", "VN"))));

        VBox noTasks = new VBox(10);
        noTasks.setAlignment(Pos.CENTER);
        noTasks.setPadding(new Insets(20));
        noTasks.getChildren().addAll(
            new Label("📅"),
            new Label("Không có công việc nào hôm nay")
        );
        todayTasksContainer.getChildren().add(noTasks);
    }
    
    @FXML private void previousMonth() { currentYearMonth = currentYearMonth.minusMonths(1); updateView(); }
    @FXML private void nextMonth() { currentYearMonth = currentYearMonth.plusMonths(1); updateView(); }
    @FXML private void goToToday() { currentYearMonth = YearMonth.now(); updateView(); }
    @FXML private void addEvent() { System.out.println("Add event clicked"); }
    @FXML private void onDatePicked() {
        if (datePicker == null || datePicker.getValue() == null) return;
        LocalDate picked = datePicker.getValue();
        currentYearMonth = YearMonth.from(picked);
        updateView();
    }
    private enum TaskType {
        HIGH("event-high"), MEDIUM("event-medium"), LOW("event-low"),
        MEETING("event-meeting"), REPORT("event-report"), 
        TRAINING("event-training"), INTERVIEW("event-interview");
        
        private final String styleClass;
        TaskType(String styleClass) { this.styleClass = styleClass; }
        public String getStyleClass() { return styleClass; }
    }
    
    private static class Task {
        private final String title, time;
        private final LocalDate date;
        private final int duration;
        private final TaskType type;
        
        public Task(String title, String time, LocalDate date, int duration, String type) {
            this.title = title;
            this.time = time;
            this.date = date;
            this.duration = duration;
            this.type = TaskType.valueOf(type);
        }
        
        public String getTitle() { return title; }
        public String getTime() { return time; }
        public LocalDate getDate() { return date; }
        public int getDuration() { return duration; }
        public TaskType getType() { return type; }
    }
}