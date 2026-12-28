package shortestpath;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.List;

/** Draws the map. Click two cities to see the shortest route, scroll to zoom, drag to move. */
public class MapPane extends BorderPane {

    private static final double MARGIN = 20;

    private final RoadMap map;
    private final Canvas canvas = new Canvas();
    private final TextField fromField = new TextField();
    private final TextField toField = new TextField();
    private final Label info = new Label("Click two cities, or type their numbers.");

    private int source = -1;
    private int target = -1;
    private Route route;

    private int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
    private int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
    private double zoom = 1, shiftX, shiftY;
    private double dragX, dragY;

    public MapPane(RoadMap map) {
        this.map = map;
        for (City city : map.cities()) {
            minX = Math.min(minX, city.x());
            maxX = Math.max(maxX, city.x());
            minY = Math.min(minY, city.y());
            maxY = Math.max(maxY, city.y());
        }

        Pane holder = new Pane(canvas);
        canvas.widthProperty().bind(holder.widthProperty());
        canvas.heightProperty().bind(holder.heightProperty());
        canvas.widthProperty().addListener(o -> draw());
        canvas.heightProperty().addListener(o -> draw());
        addMouseControls();

        setStyle("-fx-background-color: #2c3e50;");
        setCenter(holder);
        setBottom(controls());
    }

    private HBox controls() {
        fromField.setPromptText("From");
        toField.setPromptText("To");
        fromField.setPrefWidth(90);
        toField.setPrefWidth(90);

        Button find = new Button("Find path");
        find.setOnAction(e -> readFields());
        Button reset = new Button("Reset");
        reset.setOnAction(e -> reset());

        info.setTextFill(Color.WHITE);
        HBox box = new HBox(12, fromField, toField, find, reset, info);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(12));
        return box;
    }

    private void addMouseControls() {
        canvas.setOnMousePressed(e -> {
            dragX = e.getX();
            dragY = e.getY();
        });
        canvas.setOnMouseDragged(e -> {
            shiftX += e.getX() - dragX;
            shiftY += e.getY() - dragY;
            dragX = e.getX();
            dragY = e.getY();
            draw();
        });
        canvas.setOnMouseClicked(e -> {
            if (e.isStillSincePress())
                select(closestCity(e.getX(), e.getY()));
        });
        canvas.setOnScroll(e -> {
            if (e.getDeltaY() == 0)
                return;
            double factor = e.getDeltaY() > 0 ? 1.2 : 1 / 1.2;
            // keep the point under the mouse where it is
            shiftX = e.getX() - (e.getX() - shiftX) * factor;
            shiftY = e.getY() - (e.getY() - shiftY) * factor;
            zoom *= factor;
            draw();
        });
    }

    private void readFields() {
        try {
            int from = Integer.parseInt(fromField.getText().trim());
            int to = Integer.parseInt(toField.getText().trim());
            int last = map.cities().length - 1;
            if (from < 0 || to < 0 || from > last || to > last) {
                info.setText("City numbers go from 0 to " + last + ".");
                return;
            }
            showRoute(from, to);
        } catch (NumberFormatException e) {
            info.setText("Type a city number in both boxes.");
        }
    }

    private void select(int city) {
        if (source == -1 || target != -1) {
            reset();
            source = city;
            fromField.setText(String.valueOf(city));
            info.setText("From city " + city + ". Now click where to go.");
            draw();
        } else {
            toField.setText(String.valueOf(city));
            showRoute(source, city);
        }
    }

    void showRoute(int from, int to) {
        source = from;
        target = to;
        long start = System.nanoTime();
        route = map.shortestPath(from, to);
        double ms = (System.nanoTime() - start) / 1e6;
        info.setText(route == null
                ? "There's no road between these two cities."
                : String.format("%d cities, distance %.1f, found in %.1f ms", route.cities().size(), route.distance(), ms));
        draw();
    }

    private void reset() {
        source = target = -1;
        route = null;
        fromField.clear();
        toField.clear();
        info.setText("Click two cities, or type their numbers.");
        draw();
    }

    private int closestCity(double x, double y) {
        int closest = 0;
        double best = Double.MAX_VALUE;
        for (City city : map.cities()) {
            double d = Math.hypot(screenX(city) - x, screenY(city) - y);
            if (d < best) {
                best = d;
                closest = city.id();
            }
        }
        return closest;
    }

    private double fit() {
        double width = Math.max(1, maxX - minX), height = Math.max(1, maxY - minY);
        return Math.min((canvas.getWidth() - 2 * MARGIN) / width, (canvas.getHeight() - 2 * MARGIN) / height);
    }

    private double screenX(City city) {
        double left = (canvas.getWidth() - (maxX - minX) * fit()) / 2;
        return (left + (city.x() - minX) * fit()) * zoom + shiftX;
    }

    // y grows upwards on the map and downwards on the screen
    private double screenY(City city) {
        double top = (canvas.getHeight() - (maxY - minY) * fit()) / 2;
        return (top + (maxY - city.y()) * fit()) * zoom + shiftY;
    }

    private void draw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        City[] cities = map.cities();

        g.setStroke(Color.web("#7f9bb3"));
        g.setLineWidth(0.5);
        for (City city : cities)
            for (Edge road : map.graph()[city.id()])
                if (road.to() > city.id())
                    line(g, city, cities[road.to()]);

        if (route != null) {
            g.setStroke(Color.web("#ff6b57"));
            g.setLineWidth(3);
            List<Integer> path = route.cities();
            for (int i = 0; i + 1 < path.size(); i++)
                line(g, cities[path.get(i)], cities[path.get(i + 1)]);
        }
        marker(g, source, Color.web("#4ecdc4"));
        marker(g, target, Color.web("#f9ca24"));
    }

    private void line(GraphicsContext g, City a, City b) {
        g.strokeLine(screenX(a), screenY(a), screenX(b), screenY(b));
    }

    private void marker(GraphicsContext g, int id, Color color) {
        if (id == -1)
            return;
        City city = map.cities()[id];
        g.setFill(color);
        g.fillOval(screenX(city) - 6, screenY(city) - 6, 12, 12);
    }
}
