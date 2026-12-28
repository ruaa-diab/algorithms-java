package huffman;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainView {
    private final VBox mainLayout = new VBox(50);
    public Button browseBtn = new Button("Browse File");
    public Button compressBtn = new Button("Compress");
    public Button decompressBtn = new Button("Decompress");
    public Button statBtn = new Button("Show Statistics");
    public Button tableBtn = new Button("Show Table");
    public Button headerBtn = new Button("Show Header");

    public Label originalFilePathL = new Label("No File Selected");
    public Label processedFilePathL = new Label();
    public Label messageL = new Label();

    public VBox statLayout = new VBox(20);
    public VBox tableLayout = new VBox(20);
    public VBox headerLayout = new VBox(20);
    public TableView<HuffmanData> tableView = new TableView<>();
    public TextArea headerTA = new TextArea();
    public Label originalFileSizeL = new Label();
    public Label compressedFileSizeL = new Label();
    public Label compressionPercentageL = new Label();
    public Label compressionTimeL = new Label();
    public Label spaceSavedL = new Label();

    public MainView(Stage stage) {
        MainController controller = new MainController(this, stage);

        compressBtn.setPadding(new Insets(15, 30, 15, 30));
        decompressBtn.setPadding(new Insets(15, 20, 15, 20));

        statBtn.setVisible(false);
        tableBtn.setVisible(false);
        headerBtn.setVisible(false);

        HBox upperPane = new HBox(20, browseBtn, originalFilePathL);
        upperPane.setAlignment(Pos.CENTER);

        HBox midPane = new HBox(60, compressBtn, decompressBtn);
        midPane.setAlignment(Pos.CENTER);

        HBox lowerPane = new HBox(20, statBtn, tableBtn, headerBtn);
        lowerPane.setAlignment(Pos.CENTER);

        VBox labelsVB = new VBox(10, messageL, processedFilePathL);
        labelsVB.setAlignment(Pos.CENTER);

        mainLayout.getChildren().addAll(upperPane, midPane, lowerPane, labelsVB);
        mainLayout.setAlignment(Pos.CENTER);

        controller.initTableLayout();
        controller.initStatisticsLayout();
        controller.initHeaderLayout();
    }

    public VBox getMainLayout() {
        return mainLayout;
    }
}
