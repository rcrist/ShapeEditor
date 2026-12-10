package tutorial.rac.shapeeditor.library.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class MainMenuBar extends MenuBar {
    private final Window owner;

    public MainMenuBar(Window owner, Runnable newDrawing, DrawingFileAction openDrawing, DrawingFileAction saveDrawing) {
        this.owner = owner;

        MenuItem newFile = new MenuItem("New");
        newFile.setOnAction(event -> newDrawing.run());
        MenuItem open = new MenuItem("Open");
        open.setOnAction(event -> openFile(openDrawing));
        MenuItem save = new MenuItem("Save");
        save.setOnAction(event -> saveFile(saveDrawing));
        MenuItem exit = new MenuItem("Exit");
        exit.setOnAction(event -> owner.fireEvent(new WindowEvent(owner, WindowEvent.WINDOW_CLOSE_REQUEST)));

        Menu fileMenu = new Menu("File");
        fileMenu.getItems().addAll(newFile, open, save, exit);
        getMenus().addAll(fileMenu, new Menu("Edit"), new Menu("Help"));
    }

    private void openFile(DrawingFileAction action) {
        var selected = drawingChooser("Open Drawing").showOpenDialog(owner);
        if (selected != null) {
            runFileAction(action, selected.toPath(), "Could not open drawing");
        }
    }

    private void saveFile(DrawingFileAction action) {
        FileChooser chooser = drawingChooser("Save Drawing");
        chooser.setInitialFileName("drawing.json");
        var selected = chooser.showSaveDialog(owner);
        if (selected == null) {
            return;
        }

        Path destination = selected.toPath();
        String filename = destination.getFileName().toString();
        if (!filename.toLowerCase(Locale.ROOT).endsWith(".json")) {
            destination = destination.resolveSibling(filename + ".json");
            if (Files.exists(destination) && !confirmReplacement(destination)) {
                return;
            }
        }
        runFileAction(action, destination, "Could not save drawing");
    }

    private FileChooser drawingChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON drawing (*.json)", "*.json"));
        return chooser;
    }

    private boolean confirmReplacement(Path destination) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Replace " + destination.getFileName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.initOwner(owner);
        return confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void runFileAction(DrawingFileAction action, Path file, String errorHeader) {
        try {
            action.run(file);
        } catch (IOException | IllegalArgumentException exception) {
            Alert error = new Alert(Alert.AlertType.ERROR, exception.getMessage());
            error.initOwner(owner);
            error.setHeaderText(errorHeader);
            error.showAndWait();
        }
    }

    @FunctionalInterface
    public interface DrawingFileAction {
        void run(Path file) throws IOException;
    }
}
