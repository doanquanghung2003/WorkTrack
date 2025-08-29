package views;

import models.MindMapNode;
import javafx.geometry.Bounds;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.CubicCurve;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Scale;
import javafx.geometry.VPos;

import java.util.Optional;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Collections;

public class MindMapView2 extends Pane {
    private MindMapNode root;
    private static final double NODE_RADIUS = 40;  
    private static final double PADDING = 20;
    private static final double FONT_SIZE = 14;
    // Giữ kích thước mặc định; chỉ tăng khi nội dung dài
    private static final double MIN_NODE_WIDTH = 180;
    private static final double MAX_NODE_WIDTH = 250;
    private static final double MIN_DISTANCE = 500;
    private MindMapNode selectedNode = null;
    
    // Zoom properties
    private double currentZoom = 1.0;
    private double minZoom = 0.1;
    private double maxZoom = 5.0;
    
    // Pan properties
    private double lastMouseX = 0;
    private double lastMouseY = 0;
    private boolean isPanning = false;
    public double translateX = 0;
    public double translateY = 0;
    
    // Map để lưu vị trí và thông tin node
    private Map<MindMapNode, NodeInfo> nodeInfos = new HashMap<>();

    // Offset để đảm bảo toàn bộ nội dung có toạ độ dương trong ScrollPane
    private double contentOffsetX = 0;
    private double contentOffsetY = 0;
    private static final double CONTENT_MARGIN = 160; // lề nội dung trong ScrollPane
    // Offset dùng để render, bảo đảm node gốc luôn ở giữa màn hình
    private double renderOffsetX = 0;
    private double renderOffsetY = 0;

    // Class chứa thông tin đầy đủ về node
    private static class NodeInfo {
        double x, y;           
        double width, height;  // Kích thước
        double vx, vy;         // Velocity cho force simulation
        int depth;             // Độ sâu trong cây
        boolean isRoot;        // Có phải node gốc không
        boolean isExpanded;    // Node có được mở rộng không
        
        NodeInfo(double x, double y, double width, double height, int depth, boolean isRoot) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.depth = depth;
            this.isRoot = isRoot;
            this.isExpanded = true;
            this.vx = 0;
            this.vy = 0;
        }
        
        // Lấy bounds của node
        double getLeft() { return x - width / 2; }
        double getRight() { return x + width / 2; }
        double getTop() { return y - height / 2; }
        double getBottom() { return y + height / 2; }
        
        // Kiểm tra va chạm với node khác
        boolean overlaps(NodeInfo other, double buffer) {
            return !(this.getRight() + buffer < other.getLeft() ||
                    other.getRight() + buffer < this.getLeft() ||
                    this.getBottom() + buffer < other.getTop() ||
                    other.getTop() + buffer < this.getBottom());
        }
        
        // Tính khoảng cách đến node khác
        double distanceTo(NodeInfo other) {
            double dx = this.x - other.x;
            double dy = this.y - other.y;
            return Math.sqrt(dx * dx + dy * dy);
        }
        
        // Tính điểm giao với cạnh node dựa trên góc
        double[] getEdgePoint(double angle) {
            double dx = Math.cos(angle);
            double dy = Math.sin(angle);
            
            // Tính thời gian để đạt đến từng cạnh
            double tRight = (width / 2) / Math.abs(dx);
            double tTop = (height / 2) / Math.abs(dy);
            
            double t = Math.min(tRight, tTop);
            
            return new double[] {
                x + dx * t,
                y + dy * t
            };
        }
    }

    // Thêm class phụ để lưu bounding box cho mỗi node
    private static class BoundingBox {
        double height;
        BoundingBox(double height) { this.height = height; }
    }

    // Đệ quy tính bounding box (chiều cao vùng chiếm chỗ) cho mỗi node và subtree
    private BoundingBox computeBoundingBox(MindMapNode node) {
        boolean isRootNode = (node.getParent() == null);
        double nodeWidth = computeDesiredNodeWidth(node.getText());
        Text tempText = new Text(node.getText());
        tempText.setFont(Font.font(FONT_SIZE));
        tempText.setWrappingWidth(nodeWidth - 20);
        double textHeight = tempText.getLayoutBounds().getHeight();
        double nodeHeight = Math.max(isRootNode ? 65 : 32, textHeight + 16);
        List<MindMapNode> children = node.getChildren();
        if (children.isEmpty() || !node.isExpanded()) {
            return new BoundingBox(nodeHeight);
        }
        double spacing = 30;
        double total = 0;
        for (int i = 0; i < children.size(); i++) {
            BoundingBox childBox = computeBoundingBox(children.get(i));
            total += childBox.height;
            if (i > 0) total += spacing;
        }
        return new BoundingBox(Math.max(nodeHeight, total));
    }

    public MindMapView2() {
        this(new MindMapNode("Central Topic"));
    }

    public MindMapView2(MindMapNode root) {
        this.root = root;
        // Load CSS để ẩn/tuỳ chỉnh nền bên trong TextArea và thanh cuộn
        try {
            this.getStylesheets().add(
                getClass().getResource("/application/mindmap.css").toExternalForm()
            );
        } catch (Exception ignore) {
            // Nếu không tìm thấy CSS, tiếp tục chạy với style inline
        }
        setupResizeListeners();
    }
    
    public void setRoot(MindMapNode root) {
        this.root = root;
        resetView();
        drawMindMap();
    }
    
    public void resetView() {
        currentZoom = 1.0;
        translateX = 0;
        translateY = 0;
        applyTransforms();
    }
    
    private void setupResizeListeners() {
        widthProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.doubleValue() > 0) {
                drawMindMap();
            }
        });
        heightProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.doubleValue() > 0) {
                drawMindMap();
            }
        });
        this.layoutBoundsProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.getWidth() > 0 && newVal.getHeight() > 0) {
                drawMindMap();
            }
        });
        
        // Thêm chức năng pan (di chuyển) bằng chuột giữa hoặc chuột trái
        this.setOnMousePressed(event -> {
            // Kiểm tra nếu đang pan
            if (event.isMiddleButtonDown()) {
                isPanning = true;
                lastMouseX = event.getX();
                lastMouseY = event.getY();
                this.requestFocus(); // Đảm bảo focus để nhận sự kiện
                // Panning started with middle mouse
                event.consume();
            } else if (event.isPrimaryButtonDown()) {
                // Chỉ pan bằng chuột trái nếu không click vào node
                boolean clickedOnNode = false;
                
                // Chuyển đổi tọa độ chuột về tọa độ thực của mind map
                double mouseX = (event.getX() - translateX) / currentZoom;
                double mouseY = (event.getY() - translateY) / currentZoom;
                
                for (NodeInfo info : nodeInfos.values()) {
                    if (mouseX >= info.getLeft() && mouseX <= info.getRight() &&
                        mouseY >= info.getTop() && mouseY <= info.getBottom()) {
                        clickedOnNode = true;
                        break;
                    }
                }
                
                if (!clickedOnNode) {
                    isPanning = true;
                    lastMouseX = event.getX();
                    lastMouseY = event.getY();
                    this.requestFocus();
                    // Panning started with left mouse (not on node)
                    event.consume();
                }
            }
        });
        
        this.setOnMouseDragged(event -> {
            if (isPanning) {
                double deltaX = event.getX() - lastMouseX;
                double deltaY = event.getY() - lastMouseY;
                
                // Điều chỉnh delta theo zoom level
                deltaX /= currentZoom;
                deltaY /= currentZoom;
                
                translateX += deltaX;
                translateY += deltaY;
                
                applyTransforms();
                
                lastMouseX = event.getX();
                lastMouseY = event.getY();
                
                // Panning in progress
                event.consume();
            }
        });
        
        this.setOnMouseReleased(event -> {
            if (isPanning && (event.getButton() == MouseButton.MIDDLE || 
                event.getButton() == MouseButton.PRIMARY)) {
                isPanning = false;
                event.consume();
            }
        });
    }
    
    public void zoom(double zoomFactor, double centerX, double centerY) {
        zoom(zoomFactor);
    }
    
    public void zoom(double zoomFactor) {
        double newZoom = currentZoom * zoomFactor;
        
        // Giới hạn zoom
        if (newZoom < minZoom || newZoom > maxZoom) {
            return;
        }
        
        // Chỉ thay đổi zoom level, không thay đổi translate
        currentZoom = newZoom;
        
        // Áp dụng transform
        applyTransforms();
    }
    
    public void applyTransforms() {
        this.getTransforms().clear();
        
        // Tính center point của view
        double centerX = getWidth() / 2;
        double centerY = getHeight() / 2;
        
        // Tạo transform tổng hợp: translate + scale
        Scale scale = new Scale(currentZoom, currentZoom, centerX, centerY);
        
        // Áp dụng translate và scale
        this.setTranslateX(translateX);
        this.setTranslateY(translateY);
        this.getTransforms().add(scale);
    }

    public void drawMindMap() {
        this.getChildren().clear();
        nodeInfos.clear();
        // Reset phát sinh màu cho vòng vẽ mới
        // Không xoá nodeColors để đảm bảo node cũ giữ nguyên màu; chỉ tiếp tục từ vị trí hiện tại trong shuffled list
        
        double centerX = getWidth() / 2;
        double centerY = getHeight() / 2;
        
        if (centerX > 0 && centerY > 0) {
            // Bước 1: Khởi tạo vị trí ban đầu cho tất cả node
            initializeNodePositions(root, centerX, centerY, 0, null);
            
            // Bước 1.5: Xử lý va chạm tổng thể giữa các node
            resolveNodeOverlaps();
            
            // Bước 2: Chạy thuật toán force-directed để tránh va chạm (giảm thiểu)
            runForceSimulation();

            // Bước 2.5: Tính bounding box toàn bộ nội dung và cập nhật kích thước + offset để ScrollPane tự mở rộng
            double minLeft = Double.POSITIVE_INFINITY;
            double minTop = Double.POSITIVE_INFINITY;
            double maxRight = Double.NEGATIVE_INFINITY;
            double maxBottom = Double.NEGATIVE_INFINITY;
            for (NodeInfo info : nodeInfos.values()) {
                minLeft = Math.min(minLeft, info.getLeft());
                minTop = Math.min(minTop, info.getTop());
                maxRight = Math.max(maxRight, info.getRight());
                maxBottom = Math.max(maxBottom, info.getBottom());
            }
            if (!nodeInfos.isEmpty()) {
                // Đặt offset để mép trên/trái có lề CONTENT_MARGIN, tránh toạ độ âm
                contentOffsetX = (minLeft < CONTENT_MARGIN) ? (CONTENT_MARGIN - minLeft) : 0;
                contentOffsetY = (minTop < CONTENT_MARGIN) ? (CONTENT_MARGIN - minTop) : 0;

                double extraRight = 320; // thêm không gian bên phải để tránh clip khi tạo node xa
                double contentWidth = (maxRight - minLeft) + CONTENT_MARGIN + extraRight;
                double contentHeight = (maxBottom - minTop) + CONTENT_MARGIN * 2;
                // Mở rộng vùng nội dung; không thu nhỏ dưới kích thước hiện tại để tránh nhấp nháy
                double newPrefW = Math.max(getWidth(), contentWidth);
                double newPrefH = Math.max(getHeight(), contentHeight);
                setPrefSize(newPrefW, newPrefH);
                setMinSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);
                setMaxSize(javafx.scene.layout.Region.USE_COMPUTED_SIZE, javafx.scene.layout.Region.USE_COMPUTED_SIZE);

                // Tính offset render để gắn node gốc vào giữa nội dung hiện tại
                NodeInfo rootInfo = nodeInfos.get(root);
                if (rootInfo != null) {
                    double desiredCenterX = getWidth() / 2.0;
                    double desiredCenterY = getHeight() / 2.0;
                    // Giữ nguyên contentOffset để ScrollPane cuộn đủ, nhưng cộng thêm dịch chuyển
                    renderOffsetX = contentOffsetX + (desiredCenterX - (rootInfo.x + contentOffsetX));
                    renderOffsetY = contentOffsetY + (desiredCenterY - (rootInfo.y + contentOffsetY));
                } else {
                    renderOffsetX = contentOffsetX;
                    renderOffsetY = contentOffsetY;
                }
            }
            
            // Bước 3: Vẽ đường nối
            drawAllConnections();
            
            // Bước 4: Vẽ node
            drawAllNodes();
            
            // Bước 5: Áp dụng transform hiện tại
            applyTransforms();
        }
    }

    private double getTextWidth(String text) {
        Text tempText = new Text(text);
        tempText.setFont(Font.font(FONT_SIZE));
        return tempText.getLayoutBounds().getWidth();
    }

    // Tính chiều rộng mong muốn dựa trên độ dài nội dung, chỉ tăng khi cần, giới hạn trong [MIN_NODE_WIDTH, MAX_NODE_WIDTH]
    private double computeDesiredNodeWidth(String text) {
        Text measurer = new Text(text == null ? "" : text);
        measurer.setFont(Font.font(FONT_SIZE));
        double rawWidth = measurer.getLayoutBounds().getWidth();
        // cộng thêm padding trái/phải ~20 để tránh dính biên
        double desired = rawWidth + 20;
        if (desired < MIN_NODE_WIDTH) return MIN_NODE_WIDTH;
        if (desired > MAX_NODE_WIDTH) return MAX_NODE_WIDTH;
        return desired;
    }

    // Map để lưu trữ màu đã được gán cho từng node
    private Map<MindMapNode, Color> nodeColors = new HashMap<>();
    
    // Mảng màu sắc cơ bản cho các node con cấp 1
    private Color[] baseColors = {
        Color.BLUE, Color.GREEN, Color.ORANGE, Color.PURPLE, 
        Color.CYAN, Color.MAGENTA, Color.YELLOW, Color.PINK,
        Color.DARKGREEN, Color.DARKBLUE, Color.DARKORANGE, Color.TEAL,
        Color.INDIGO, Color.CORAL, Color.LIME, Color.VIOLET
    };
    // Danh sách màu đã xáo trộn và con trỏ để đảm bảo dùng hết bảng màu rồi mới lặp lại
    private List<Color> shuffledBaseColors = new ArrayList<>();
    private int shuffledColorIndex = 0;

    private Color nextBaseColor() {
        if (shuffledBaseColors.isEmpty() || shuffledColorIndex >= shuffledBaseColors.size()) {
            shuffledBaseColors.clear();
            shuffledBaseColors.addAll(Arrays.asList(baseColors));
            Collections.shuffle(shuffledBaseColors);
            shuffledColorIndex = 0;
        }
        return shuffledBaseColors.get(shuffledColorIndex++);
    }
    
    private Color getNodeColor(MindMapNode node, int depth) {
        if (depth == 0) {
            return Color.BLACK; // Node gốc luôn màu đen
        }
        
        // Kiểm tra xem node đã có màu chưa
        if (nodeColors.containsKey(node)) {
            return nodeColors.get(node);
        }
        
        Color nodeColor;
        if (depth == 1) {
            // Node con cấp 1: lấy màu theo thứ tự ngẫu nhiên, dùng hết bảng màu rồi mới lặp lại
            nodeColor = nextBaseColor();
        } else {
            // Node con cấp 2 trở lên: kế thừa màu từ node cha và làm nhạt đi
            MindMapNode parent = node.getParent();
            Color parentColor = getNodeColor(parent, depth - 1);
            nodeColor = makeColorLighter(parentColor, depth);
        }
        
        nodeColors.put(node, nodeColor);
        return nodeColor;
    }
    
    // Làm màu nhạt đi theo cấp bậc
    private Color makeColorLighter(Color originalColor, int depth) {

        double factor = Math.max(0.3, 1.0 - (depth - 1) * 0.2);
        
        double red = originalColor.getRed() * factor + (1 - factor) * 0.9;
        double green = originalColor.getGreen() * factor + (1 - factor) * 0.9;
        double blue = originalColor.getBlue() * factor + (1 - factor) * 0.9;
        
        return Color.color(red, green, blue);
    }

    // Sửa lại initializeNodePositions để phân bổ các box con liên tiếp theo chiều dọc, không bị đè
    private void initializeNodePositions(MindMapNode node, double x, double y, int depth, Boolean isRightSide) {
        boolean isRootNode = (node.getParent() == null);
        double nodeWidth = computeDesiredNodeWidth(node.getText());
        Text tempText = new Text(node.getText());
        tempText.setFont(Font.font(FONT_SIZE));
        tempText.setWrappingWidth(nodeWidth - 20);
        double textHeight = tempText.getLayoutBounds().getHeight();
        double nodeHeight = Math.max(isRootNode ? 65 : 32, textHeight + 16);
        NodeInfo nodeInfo = new NodeInfo(x, y, nodeWidth, nodeHeight, depth, depth == 0);
        nodeInfos.put(node, nodeInfo);
        List<MindMapNode> children = node.getChildren();
        if (children.isEmpty()) return;
        NodeInfo currentInfo = nodeInfos.get(node);
        if (currentInfo != null && !currentInfo.isExpanded) return;
        if (!node.isExpanded()) return;
        int childCount = children.size();
        List<BoundingBox> childBoxes = new ArrayList<>();
        for (MindMapNode child : children) {
            childBoxes.add(computeBoundingBox(child));
        }
        double spacing = 30;
        double hGap = 70; // khoảng cách ngang giữa mép node cha và mép node con (phải đồng bộ với listener nhập liệu)
        if (depth == 0) {
            int leftCount = childCount / 2;
            int rightCount = childCount - leftCount;
            double totalLeftHeight = 0;
            for (int i = 0; i < leftCount; i++) {
                totalLeftHeight += childBoxes.get(i).height;
                if (i > 0) totalLeftHeight += spacing;
            }
            double totalRightHeight = 0;
            for (int i = 0; i < rightCount; i++) {
                totalRightHeight += childBoxes.get(leftCount + i).height;
                if (i > 0) totalRightHeight += spacing;
            }
            double leftStartY = y - totalLeftHeight / 2;
            double rightStartY = y - totalRightHeight / 2;
            for (int i = 0; i < leftCount; i++) {
                double childY = leftStartY + childBoxes.get(i).height / 2;
                double childWidth = computeDesiredNodeWidth(children.get(i).getText());
                double childX = x - (nodeWidth / 2 + hGap + childWidth / 2);
                initializeNodePositions(children.get(i), childX, childY, depth + 1, false);
                leftStartY += childBoxes.get(i).height + spacing;
            }
            for (int i = 0; i < rightCount; i++) {
                double childY = rightStartY + childBoxes.get(leftCount + i).height / 2;
                double childWidth = computeDesiredNodeWidth(children.get(leftCount + i).getText());
                double childX = x + (nodeWidth / 2 + hGap + childWidth / 2);
                initializeNodePositions(children.get(leftCount + i), childX, childY, depth + 1, true);
                rightStartY += childBoxes.get(leftCount + i).height + spacing;
            }
        } else {
            // Các node con cấp 2 trở đi: cũng offset ngang lớn như node cấp 1
            boolean right = Boolean.TRUE.equals(isRightSide);
            double totalHeight = 0;
            for (int i = 0; i < childCount; i++) {
                totalHeight += childBoxes.get(i).height;
                if (i > 0) totalHeight += spacing;
            }
            double startY = y - totalHeight / 2;
            for (int i = 0; i < childCount; i++) {
                double childY = startY + childBoxes.get(i).height / 2;
                double childWidth = computeDesiredNodeWidth(children.get(i).getText());
                double childXEach = right ? x + (nodeWidth / 2 + hGap + childWidth / 2)
                                          : x - (nodeWidth / 2 + hGap + childWidth / 2);
                initializeNodePositions(children.get(i), childXEach, childY, depth + 1, right);
                startY += childBoxes.get(i).height + spacing;
            }
        }
    }

    // Thuật toán Force-Directed Layout để tránh va chạm - GIỮ LAYOUT CỐ ĐỊNH
    private void runForceSimulation() {
        // TẮT HOÀN TOÀN force simulation để giữ layout cố định
        // Chỉ giữ lại việc kiểm tra và điều chỉnh nếu node ra ngoài canvas
        
        for (NodeInfo info : nodeInfos.values()) {
            if (!info.isRoot) { // Node gốc không di chuyển
                // Giới hạn trong canvas với margin
                double margin = 150;
                info.x = Math.max(margin, Math.min(getWidth() - margin, info.x));
                info.y = Math.max(margin, Math.min(getHeight() - margin, info.y));
            }
        }
    }

    // Vẽ tất cả các đường nối cho mọi node cha-con, không phân biệt cấp
    private void drawAllConnections() {
        for (Map.Entry<MindMapNode, NodeInfo> entry : nodeInfos.entrySet()) {
            MindMapNode node = entry.getKey();
            if (node.getParent() != null) {
                NodeInfo childInfo = entry.getValue();
                NodeInfo parentInfo = nodeInfos.get(node.getParent());
                if (parentInfo != null) {
                    drawConnection(parentInfo, childInfo, node);
                }
            }
        }
    }

    // Vẽ tất cả các node
    private void drawAllNodes() {
        for (Map.Entry<MindMapNode, NodeInfo> entry : nodeInfos.entrySet()) {
            MindMapNode node = entry.getKey();
            NodeInfo info = entry.getValue();
            
            drawSingleNode(node, info);
        }
    }

    private void drawSingleNode(MindMapNode node, NodeInfo info) {
        javafx.scene.control.TextArea textArea = new javafx.scene.control.TextArea(node.getText());
        textArea.setFont(Font.font(FONT_SIZE));
        textArea.setPrefWidth(info.width - 8);
        textArea.setPrefHeight(info.height - 8);
        textArea.setLayoutX(info.getLeft() + 4 + renderOffsetX);
        textArea.setLayoutY(info.getTop() + 4 + renderOffsetY);
        textArea.setWrapText(true);
        textArea.setEditable(false);
        textArea.setFocusTraversable(true);

        // Áp dụng màu nền cho ô node giống với màu của đường nối
        Color nodeColorForStyle = getNodeColor(node, info.depth);
        int r = (int) Math.round(nodeColorForStyle.getRed() * 255);
        int g = (int) Math.round(nodeColorForStyle.getGreen() * 255);
        int b = (int) Math.round(nodeColorForStyle.getBlue() * 255);
        double bgAlpha = 0.25; // đậm hơn một chút nhưng vẫn dễ đọc chữ
        String style = String.format(
            "-fx-control-inner-background: transparent;" +
            "-fx-background-color: rgba(%d,%d,%d,%.3f);" +
            "-fx-background-insets: 0;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: rgb(%d,%d,%d);" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 8;" +
            "-fx-text-fill: black;",
            r, g, b, bgAlpha,
            r, g, b
        );
        textArea.setStyle(style);
        // Ẩn thanh cuộn bằng CSS class (đã khai báo trong mindmap.css)
        textArea.getStyleClass().add("no-scrollbar");
        final boolean[] justDoubleClicked = {false};
        textArea.setOnMouseEntered(e -> {
            textArea.requestFocus();
            if (!justDoubleClicked[0]) {
                textArea.deselect();
            }
            justDoubleClicked[0] = false;
        });
        textArea.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                textArea.setEditable(true);
                textArea.requestFocus();
                textArea.selectAll();
                justDoubleClicked[0] = true;
            }
        });
        // Chặn nhập liệu khi chưa cho sửa, nhưng vẫn cho TAB/DELETE/BACKSPACE
        textArea.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, event -> {
            if (!textArea.isEditable()) event.consume();
        });
        textArea.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.TAB) {
                node.addChild(new MindMapNode("Node mới"));
                drawMindMap();
                event.consume();
            } else if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                // Lưu nội dung và thoát khỏi chế độ chỉnh sửa
                if (textArea.isEditable()) {
                    node.setText(textArea.getText());
                    textArea.setEditable(false);
                    // Vẽ lại để cập nhật bố cục
                    javafx.application.Platform.runLater(() -> {
                        drawMindMap();
                    });
                    event.consume();
                }
            } else if (event.getCode() == javafx.scene.input.KeyCode.DELETE || event.getCode() == javafx.scene.input.KeyCode.BACK_SPACE) {
                // Cho phép xóa khi:
                // - Không ở chế độ chỉnh sửa (editable=false), hoặc
                // - Nội dung đang rỗng
                boolean canDelete = node.getParent() != null && (!textArea.isEditable() || textArea.getText().isEmpty());
                if (canDelete) {
                    node.getParent().removeChild(node);
                    drawMindMap();
                    event.consume();
                }
            }
            // Các phím khác: nếu chưa editable thì không làm gì (chặn nhập liệu đã ở KEY_TYPED)
        });
        // Khi mất focus hoặc Enter, lại khóa lại
        textArea.focusedProperty().addListener((obs, oldV, newV) -> {
            if (!newV) {
                node.setText(textArea.getText());
                textArea.setEditable(false);
                // Delay nhỏ để đảm bảo cập nhật kích thước hoàn tất trước khi vẽ lại
                javafx.application.Platform.runLater(() -> {
                    drawMindMap();
                });
            }
        });
        // Thêm nút expand/collapse nếu cần
        if (!info.isRoot && !node.getChildren().isEmpty()) {
            // Xác định hướng của node con để đặt nút ở cạnh phù hợp
            boolean hasLeftChild = false, hasRightChild = false;
            for (MindMapNode child : node.getChildren()) {
                NodeInfo childInfo = nodeInfos.get(child);
                if (childInfo != null) {
                    if (childInfo.x < info.x) hasLeftChild = true;
                    else hasRightChild = true;
                }
            }

            // Tính toạ độ cạnh trong của TextArea (đã gồm renderOffset)
            double innerLeftX = info.getLeft() + 4 + renderOffsetX;
            double innerRightX = info.getRight() - 4 + renderOffsetX;
            double innerTopY = info.getTop() + 4 + renderOffsetY;
            double centerX = info.x + renderOffsetX;
            double centerY = info.y + renderOffsetY;

            // Tính toán vị trí nút (center) dựa trên hướng của node con, và ĐẶT BÊN TRONG node
            double buttonCenterX, buttonCenterY;
            if (hasLeftChild && hasRightChild) {
                // Có cả con trái và phải → đặt ở giữa cạnh trên, bên trong
                buttonCenterX = centerX;
                buttonCenterY = innerTopY + 8;
            } else if (hasLeftChild) {
                // Chỉ có con bên trái → đặt giữa cạnh trái, bên trong
                buttonCenterX = innerLeftX + 8;
                buttonCenterY = centerY;
            } else {
                // Chỉ có con bên phải → đặt giữa cạnh phải, bên trong
                buttonCenterX = innerRightX - 8;
                buttonCenterY = centerY;
            }

            Rectangle buttonBg = new Rectangle(
                buttonCenterX - 8,
                buttonCenterY - 8,
                16, 16
            );
            buttonBg.setFill(Color.LIGHTBLUE);
            buttonBg.setStroke(Color.DARKBLUE);
            buttonBg.setArcWidth(3);
            buttonBg.setArcHeight(3);
            buttonBg.setStrokeWidth(1);
            
            javafx.scene.text.Text expandButton = new javafx.scene.text.Text(
                buttonCenterX - 4,
                buttonCenterY + 4,
                info.isExpanded ? "−" : "+"
            );
            expandButton.setFont(Font.font(14));
            expandButton.setFill(Color.DARKBLUE);
            expandButton.setStyle("-fx-font-weight: bold; -fx-cursor: hand;");
            expandButton.setOnMouseClicked(e -> {
                node.setExpanded(!node.isExpanded());
                drawMindMap();
                e.consume();
            });
            buttonBg.setOnMouseClicked(expandButton.getOnMouseClicked());
            buttonBg.setOnMouseEntered(e -> buttonBg.setFill(Color.LIGHTGRAY));
            buttonBg.setOnMouseExited(e -> buttonBg.setFill(Color.LIGHTBLUE));
            this.getChildren().addAll(textArea, buttonBg, expandButton);
        } else {
            this.getChildren().addAll(textArea);
        }
        // Không còn Rectangle nền nữa
        textArea.textProperty().addListener((obs, oldText, newText) -> {
            node.setText(newText);
            updateNodeSize(node, info); // Cập nhật lại chiều cao node
            // Tính lại chiều cao thực tế của text và cập nhật cho TextArea
            Text helper = new Text(newText);
            helper.setFont(textArea.getFont());
            // Đồng bộ với cách đo ở nơi khác: trừ 20 cho padding trái/phải
            helper.setWrappingWidth(info.width - 20);
            double textHeight = helper.getLayoutBounds().getHeight();
            double minHeight = 32;
            // Đồng bộ padding trên/dưới 16px để không dư dòng ở đáy
            textArea.setPrefHeight(Math.max(minHeight, textHeight + 16));
            // Cập nhật chiều rộng khi có nhiều chữ (giữ tối thiểu, tăng dần tới tối đa)
            textArea.setPrefWidth(info.width - 8);

            // Cố định mép trong (gần node cha), chỉ nới rộng ra phía ngoài khi width tăng
            MindMapNode parent = node.getParent();
            if (parent != null) {
                NodeInfo parentInfo = nodeInfos.get(parent);
                if (parentInfo != null) {
                    boolean isRightChild = info.x > parentInfo.x;
                    double hGap = 70; // phải khớp với khoảng cách trong initializeNodePositions
                    if (isRightChild) {
                        double anchorLeft = parentInfo.x + parentInfo.width / 2 + hGap;
                        info.x = anchorLeft + info.width / 2;
                    } else {
                        double anchorRight = parentInfo.x - parentInfo.width / 2 - hGap;
                        info.x = anchorRight - info.width / 2;
                    }
                }
            }
            // Cập nhật vị trí để giữ tâm node cố định khi thay đổi width
            textArea.setLayoutX(info.getLeft() + 4 + renderOffsetX);
            textArea.setLayoutY(info.getTop() + 4 + renderOffsetY);
        });
    }

    // Vẽ đường nối từ trung tâm cạnh trái/phải của node cha đến trung tâm cạnh của node con
    private void drawConnection(NodeInfo parentInfo, NodeInfo childInfo, MindMapNode childNode) {
        boolean isLeftChild = childInfo.x < parentInfo.x;
        // Trung tâm theo toạ độ thật của node (khớp tâm TextArea)
        double parentYCenter = parentInfo.y;
        double childYCenter = childInfo.y;
        // Inset của TextArea so với NodeInfo (layout + padding)
        double inset = 4;
        // Nối vào trung tâm cạnh trong của TextArea
        double startX = (isLeftChild ? parentInfo.getLeft() + inset : parentInfo.getRight() - inset) + renderOffsetX;
        double startY = parentYCenter + renderOffsetY;
        double endX = (isLeftChild ? childInfo.getRight() - inset : childInfo.getLeft() + inset) + renderOffsetX;
        double endY = childYCenter + renderOffsetY;

        // Nếu node cha chỉ có đúng 1 node con → vẽ đường thẳng
        MindMapNode parentNode = childNode.getParent();
        if (parentNode != null && parentNode.getChildren().size() == 1) {
            javafx.scene.shape.Line straight = new javafx.scene.shape.Line(startX, startY, endX, endY);
            Color nodeColorSingle = getNodeColor(childNode, childInfo.depth);
            straight.setStroke(nodeColorSingle);
            straight.setStrokeWidth(3.0);
            this.getChildren().add(straight);
            return;
        }

        double arcRadius = 18;
        double offsetX = isLeftChild ? -48 : 48; // kéo điểm gấp ra xa để tránh đè mép node
        double elbowX = startX + offsetX;
        double elbowY = endY;
        double elbowX2 = isLeftChild ? endX + arcRadius : endX - arcRadius;

        javafx.scene.shape.Path path = new javafx.scene.shape.Path();
        path.getElements().add(new javafx.scene.shape.MoveTo(startX, startY));
        // Đoạn ngang ra ngoài
        path.getElements().add(new javafx.scene.shape.LineTo(elbowX, startY));
        // Đoạn dọc (góc vuông, không bo)
        path.getElements().add(new javafx.scene.shape.LineTo(elbowX, elbowY - (endY > startY ? arcRadius : -arcRadius)));
        // Bo tròn cuối cùng
        javafx.scene.shape.ArcTo arc2 = new javafx.scene.shape.ArcTo();
        arc2.setX(elbowX2);
        arc2.setY(endY);
        arc2.setRadiusX(arcRadius);
        arc2.setRadiusY(arcRadius);
        arc2.setSweepFlag(isLeftChild ? endY > startY : endY < startY); // Bo ra ngoài
        path.getElements().add(arc2);
        // Đoạn ngang ngắn vào node con
        path.getElements().add(new javafx.scene.shape.LineTo(endX, endY));

        Color nodeColor = getNodeColor(childNode, childInfo.depth);
        path.setStroke(nodeColor);
        path.setStrokeWidth(3.0);
        path.setFill(null);
        this.getChildren().add(path);
    }

    private void setupNodeInteraction(MindMapNode node, Rectangle rect, Text text) {
        ContextMenu menu = new ContextMenu();
        MenuItem add = new MenuItem("Thêm node con");
        MenuItem edit = new MenuItem("Sửa node");
        MenuItem delete = new MenuItem("Xóa node");

        add.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog("Node mới");
            dialog.setHeaderText("Nhập tên node con:");
            Optional<String> result = dialog.showAndWait();
            result.ifPresent(name -> {
                node.addChild(new MindMapNode(name));
                drawMindMap();
            });
        });

        edit.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog(node.getText());
            dialog.setHeaderText("Sửa tên node:");
            Optional<String> result = dialog.showAndWait();
            result.ifPresent(name -> {
                node.setText(name);
                drawMindMap();
            });
        });

        delete.setOnAction(e -> {
            if (node.getParent() != null) {
                node.getParent().removeChild(node);
                drawMindMap();
            }
        });

        if (node.getParent() == null) {
            delete.setDisable(true);
        }

        rect.setOnMouseEntered(e -> {
            selectedNode = node;
            rect.requestFocus();
        });
        text.setOnMouseEntered(rect.getOnMouseEntered());
        
        // Hàm mở TextField sửa node inline
        Runnable startInlineEdit = () -> {
            double x = rect.getX();
            double y = rect.getY();
            double w = rect.getWidth();
            double h = rect.getHeight();
            javafx.scene.control.TextField textField = new javafx.scene.control.TextField(node.getText());
            textField.setFont(text.getFont());
            textField.setPrefWidth(w - 8); // padding
            textField.setPrefHeight(h - 8);
            textField.setLayoutX(x + 4); // padding
            textField.setLayoutY(y + 4);
            textField.setAlignment(javafx.geometry.Pos.CENTER);
            this.getChildren().add(textField);
            text.setVisible(false);
            textField.requestFocus();
            textField.selectAll();
            // Save on Enter or focus lost
            textField.setOnAction(ev -> {
                node.setText(textField.getText());
                drawMindMap();
            });
            textField.focusedProperty().addListener((obs, oldV, newV) -> {
                if (!newV) {
                    node.setText(textField.getText());
                    drawMindMap();
                }
            });
        };

        rect.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                menu.show(rect, e.getScreenX(), e.getScreenY());
                e.consume();
            } else if (e.getClickCount() == 2) {
                startInlineEdit.run();
                e.consume();
            }
        });
        text.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                menu.show(rect, e.getScreenX(), e.getScreenY());
                e.consume();
            } else if (e.getClickCount() == 2) {
                startInlineEdit.run();
                e.consume();
            }
        });

        rect.setFocusTraversable(true);
        // Xóa toàn bộ đoạn sau trong setupNodeInteraction hoặc các nơi khác:
        // rect.setOnKeyPressed(event -> { ... });
    }

    private double[] getExpandButtonPosition(NodeInfo parentInfo) {
        // Tìm node cha tương ứng với parentInfo
        MindMapNode parentNode = null;
        for (Map.Entry<MindMapNode, NodeInfo> entry : nodeInfos.entrySet()) {
            if (entry.getValue() == parentInfo) {
                parentNode = entry.getKey();
                break;
            }
        }

        if (parentNode == null) {
            // Fallback: đặt trong mép phải-trên của node
            double innerRightX = parentInfo.getRight() - 4 + renderOffsetX;
            double innerTopY = parentInfo.getTop() + 4 + renderOffsetY;
            return new double[] { innerRightX - 8, innerTopY + 8 };
        }

        // Xác định hướng của node con để đặt nút ở cạnh phù hợp (bên trong node)
        boolean hasLeftChild = false, hasRightChild = false;
        for (MindMapNode child : parentNode.getChildren()) {
            NodeInfo childInfo = nodeInfos.get(child);
            if (childInfo != null) {
                if (childInfo.x < parentInfo.x) hasLeftChild = true;
                else hasRightChild = true;
            }
        }

        double innerLeftX = parentInfo.getLeft() + 4 + renderOffsetX;
        double innerRightX = parentInfo.getRight() - 4 + renderOffsetX;
        double innerTopY = parentInfo.getTop() + 4 + renderOffsetY;
        double centerX = parentInfo.x + renderOffsetX;
        double centerY = parentInfo.y + renderOffsetY;

        double buttonX, buttonY;
        if (hasLeftChild && hasRightChild) {
            buttonX = centerX;
            buttonY = innerTopY + 8;
        } else if (hasLeftChild) {
            buttonX = innerLeftX + 8;
            buttonY = centerY;
        } else {
            buttonX = innerRightX - 8;
            buttonY = centerY;
        }

        return new double[] { buttonX, buttonY };
    }

    /**
     * Dịch chuyển các node bị đè lên nhau ra xa nhau cho đến khi không còn node nào bị đè.
     * Node phía dưới sẽ được dịch xuống hẳn dưới node phía trên (cộng buffer).
     */
    private void resolveNodeOverlaps() {
        boolean changed;
        int maxIterations = 50;
        double buffer = 10; // Khoảng cách tối thiểu giữa các node
        int iteration = 0;
        do {
            changed = false;
            List<NodeInfo> nodes = new ArrayList<>(nodeInfos.values());
            // Sắp xếp theo toạ độ y để xử lý từ trên xuống dưới
            nodes.sort((a, b) -> Double.compare(a.y, b.y));
            for (int i = 0; i < nodes.size(); i++) {
                NodeInfo a = nodes.get(i);
                for (int j = i + 1; j < nodes.size(); j++) {
                    NodeInfo b = nodes.get(j);
                    if (a == b || a.isRoot || b.isRoot) continue;
                    if (a.overlaps(b, buffer)) {
                        // Dịch chuyển node b (phía dưới) xuống hẳn dưới node a
                        double overlap = a.getBottom() + buffer - b.getTop();
                        if (overlap > 0) {
                            b.y += overlap;
                            changed = true;
                        }
                    }
                }
            }
            iteration++;
        } while (changed && iteration < maxIterations);
    }

    private void updateNodeSize(MindMapNode node, NodeInfo info) {
        double nodeWidth = computeDesiredNodeWidth(node.getText());
        Text tempText = new Text(node.getText());
        tempText.setFont(Font.font(FONT_SIZE));
        tempText.setWrappingWidth(nodeWidth - 20);
        double textHeight = tempText.getLayoutBounds().getHeight();
        boolean isRootNode = (node.getParent() == null);
        double nodeHeight = Math.max(isRootNode ? 65 : 32, textHeight + 16);
        info.height = nodeHeight;
        info.width = nodeWidth;
    }
}