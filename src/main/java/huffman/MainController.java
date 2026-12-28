package huffman;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.function.Function;

public class MainController {

    private final MainView view;
    private final Stage stage;
    private final HuffmanCompressor compressor = new HuffmanCompressor();
    private final HuffmanDecompressor decompressor = new HuffmanDecompressor();
    private File file;
    private long compressionTime;

    public MainController(MainView view, Stage stage) {
        this.view = view;
        this.stage = stage;
        addEventHandlers();
    }

    private void addEventHandlers() {
        view.browseBtn.setOnAction(e -> {
            file = browseFile();
            updateFileSelectionUI();
        });

        view.compressBtn.setOnAction(e -> {
            if (file == null) {
                view.messageL.setText("Please select a file.");
                return;
            }
            try {
                compressor.setOriginalFile(file);
                compressionTime = System.currentTimeMillis();
                compressor.compress();
                compressionTime = System.currentTimeMillis() - compressionTime;
                view.messageL.setText("Compressed.");
                view.processedFilePathL.setText(compressor.getCompressedFile().getAbsolutePath());
                showButtons(true);
            } catch (IOException | IllegalArgumentException ex) {
                view.messageL.setText("Error: " + ex.getMessage());
                view.processedFilePathL.setText("");
                showButtons(false);
            }
        });

        view.decompressBtn.setOnAction(e -> {
            if (file == null) {
                view.messageL.setText("Please select a file.");
                return;
            }
            try {
                decompressor.setCompressedFile(file);
                decompressor.decompress();
                view.messageL.setText("Decompressed.");
                view.processedFilePathL.setText(decompressor.getDecompressedFile().getAbsolutePath());
            } catch (IOException | IllegalArgumentException ex) {
                view.messageL.setText("Error: " + ex.getMessage());
                view.processedFilePathL.setText("");
            }
        });

        view.statBtn.setOnAction(e -> showStatistics());
        view.tableBtn.setOnAction(e -> {
            view.tableView.setItems(FXCollections.observableArrayList(compressor.getCodeTable()));
            stage.getScene().setRoot(view.tableLayout);
        });
        view.headerBtn.setOnAction(e -> {
            view.headerTA.setText(compressor.describeHeader());
            stage.getScene().setRoot(view.headerLayout);
        });
    }

    private File browseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("All Files", "*.*"));
        return fileChooser.showOpenDialog(stage);
    }

    private void updateFileSelectionUI() {
        if (file == null) {
            view.originalFilePathL.setText("No File Selected.");
            return;
        }

        view.originalFilePathL.setText(file.getName());
        String ext = file.getName().substring(file.getName().lastIndexOf('.') + 1);

        view.compressBtn.setDisable("huf".equals(ext));
        view.decompressBtn.setDisable(!"huf".equals(ext));

        view.messageL.setText("");
        view.processedFilePathL.setText("");
        showButtons(false);
    }

    private void showButtons(boolean show) {
        view.statBtn.setVisible(show);
        view.tableBtn.setVisible(show);
        view.headerBtn.setVisible(show);
    }

    public void initStatisticsLayout() {
        Label l1 = new Label("Original File Size (bytes):");
        Label l2 = new Label("Compressed File Size (bytes):");
        Label l3 = new Label("Compression Percentage:");
        Label l4 = new Label("Compression Time (ms):");
        Label l5 = new Label("Space Saved (bytes):");

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(16);
        grid.setAlignment(Pos.CENTER);
        grid.addRow(0, l1, view.originalFileSizeL);
        grid.addRow(1, l2, view.compressedFileSizeL);
        grid.addRow(2, l3, view.compressionPercentageL);
        grid.addRow(3, l4, view.compressionTimeL);
        grid.addRow(4, l5, view.spaceSavedL);

        Button back = new Button("Back");
        back.setOnAction(e -> stage.getScene().setRoot(view.getMainLayout()));

        view.statLayout.getChildren().addAll(grid, back);
        view.statLayout.setAlignment(Pos.CENTER);
        view.statLayout.setPadding(new Insets(15));
    }

    private void showStatistics() {
        File original = compressor.getOriginalFile();
        File compressed = compressor.getCompressedFile();
        long origSize = original.length();
        long compSize = compressed.length();
        double percent = origSize == 0 ? 0 : (1 - (double) compSize / origSize) * 100;

        view.originalFileSizeL.setText(origSize + "");
        view.compressedFileSizeL.setText(compSize + "");
        view.compressionPercentageL.setText(String.format("%.2f%%", percent));
        view.compressionTimeL.setText(compressionTime + "");
        view.spaceSavedL.setText((origSize - compSize) + "");

        stage.getScene().setRoot(view.statLayout);
    }

    public void initTableLayout() {
        view.tableView.getColumns().add(column("Byte", row -> row.value() & 0xFF));
        view.tableView.getColumns().add(column("Character", HuffmanData::character));
        view.tableView.getColumns().add(column("Frequency", HuffmanData::frequency));
        view.tableView.getColumns().add(column("Code", HuffmanData::code));
        view.tableView.getColumns().add(column("Code length", row -> row.code().length()));
        view.tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button back = new Button("Back");
        back.setOnAction(e -> stage.getScene().setRoot(view.getMainLayout()));
        view.tableLayout.getChildren().addAll(view.tableView, back);
        view.tableLayout.setAlignment(Pos.CENTER);
        view.tableLayout.setPadding(new Insets(15));
    }

    private <T> TableColumn<HuffmanData, T> column(String title, Function<HuffmanData, T> value) {
        TableColumn<HuffmanData, T> column = new TableColumn<>(title);
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(value.apply(row.getValue())));
        return column;
    }

    public void initHeaderLayout() {
        view.headerTA.setEditable(false);
        view.headerTA.setWrapText(true);
        Button back = new Button("Back");
        back.setOnAction(e -> stage.getScene().setRoot(view.getMainLayout()));
        view.headerLayout.getChildren().addAll(view.headerTA, back);
        view.headerLayout.setAlignment(Pos.CENTER);
        view.headerLayout.setPadding(new Insets(15));
    }
}
