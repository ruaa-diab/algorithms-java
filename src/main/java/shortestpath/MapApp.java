package shortestpath;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.nio.file.Files;
import java.nio.file.Path;

public class MapApp extends Application {

    private static final Path MAP_FILE = Path.of("usa.txt");

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Shortest path");
        stage.setScene(Files.exists(MAP_FILE)
                ? new Scene(new MapPane(new RoadMap(MAP_FILE)), 1200, 800)
                : new Scene(new StackPane(new Label("Put usa.txt in the project folder first. The README has the link.")), 600, 200));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
