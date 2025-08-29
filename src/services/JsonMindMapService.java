package services;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class JsonMindMapService {
    private JSONObject rootNode;
    
    public JsonMindMapService() {
        // Tạo node gốc mặc định
        rootNode = new JSONObject();
        rootNode.put("text", "Công việc của tôi");
        rootNode.put("children", new JSONArray());
    }
    
    public void addNode(String text, boolean isRoot) {
        if (text == null || text.trim().isEmpty()) return;
        
        JSONObject newNode = new JSONObject();
        newNode.put("text", text);
        newNode.put("children", new JSONArray());
        
        if (isRoot) {
            rootNode = newNode;
        } else {
            JSONArray children = rootNode.getJSONArray("children");
            children.put(newNode);
        }
    }
    
    public boolean saveToFile(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }
        
        try {
            File file = new File(filePath.endsWith(".json") ? filePath : filePath + ".json");
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(rootNode.toString(4)); // Thụt đầu dòng 4 khoảng trắng
            }
            return true;
        } catch (IOException e) {
            System.err.println("Lỗi khi lưu file: " + e.getMessage());
            return false;
        }
    }
    
    public boolean loadFromFile(String filePath) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            rootNode = new JSONObject(content);
            return true;
        } catch (IOException e) {
            System.err.println("Lỗi khi đọc file: " + e.getMessage());
            return false;
        }
    }
}
