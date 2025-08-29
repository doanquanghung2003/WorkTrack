package application;
	
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.fxml.FXMLLoader;

public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		try {
			// Load FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            BorderPane root = loader.load();
			
			// Load CSS
			String css = getClass().getResource("./application.css").toExternalForm();
			
			
			Scene scene = new Scene(root, 1000, 700);
			primaryStage.setMaximized(true);
			scene.getStylesheets().add(css);
			
			primaryStage.setScene(scene);
            primaryStage.setTitle("WorkTracker");
			primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}
