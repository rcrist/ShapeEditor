package tutorial.rac.shapeeditor;

import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;
import tutorial.rac.shapeeditor.library.io.DrawingJson;
import tutorial.rac.shapeeditor.library.shapes.*;
import tutorial.rac.shapeeditor.library.ui.DrawingCanvas;
import tutorial.rac.shapeeditor.library.ui.MainMenuBar;
import tutorial.rac.shapeeditor.library.ui.ShapeMenu;
import tutorial.rac.shapeeditor.themes.Theme;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ShapeEditorApp extends Application {
    private static final int WINDOW_WIDTH = 1280;
    private static final int WINDOW_HEIGHT = 720;

    private final DrawingCanvas editor = new DrawingCanvas();
    private final BorderPane layout = new BorderPane(editor);
    private final List<Shape> shapeList = new ArrayList<>();
    Scene scene = new Scene(layout, WINDOW_WIDTH, WINDOW_HEIGHT, Color.BLACK);

    // main() is the program entry point
    public static void main() { launch(); }

    // Create the Shape Editor window
    @Override
    public void start(Stage window) {
        layout.setTop(new MainMenuBar(window, this::clearDrawing, this::loadDrawing, this::saveDrawing));
        layout.setLeft(new ShapeMenu(this::addRectangle,
                this::addCircle,
                this::addTriangle,
                this::addText,
                this::addLine,
                this::addImage,
                this::addSVG,
                Theme.GITHUB_DARK_TRITANOPIA));
        window.setTitle("Shape Editor");

        window.setScene(scene);
        window.show();

        window.setOnCloseRequest(event -> {
            System.out.println(shapeList);
        });
    }

    private void clearDrawing() {
        replaceDrawing(List.of());
    }

    private void loadDrawing(Path source) throws IOException {
        replaceDrawing(DrawingJson.load(source));
    }

    private void replaceDrawing(List<Node> items) {
        editor.replaceItems(items);
        shapeList.clear();
        for (var item : items) {
            if (item instanceof Shape shape) {
                shapeList.add(shape);
            }
        }
    }

    private void saveDrawing(Path destination) throws IOException {
        DrawingJson.save(destination, editor.getWidth(), editor.getHeight(), editor.getDrawingItems());
    }

    private void addRectangle() {
        MyRectangle rectangle = new MyRectangle();
        shapeList.add(rectangle);
        editor.addItem(rectangle);
    }

    private void addCircle() {
        MyCircle circle = new MyCircle();
        shapeList.add(circle);
        editor.addItem(circle);
    }

    private void addTriangle() {
        MyTriangle triangle = new MyTriangle();
        shapeList.add(triangle);
        editor.addItem(triangle);
    }

    private void addText() {
        var center = editor.sceneToLocal(scene.getWidth() / 2, scene.getHeight() / 2);
        MyText text = new MyText(center.getX(), center.getY());
        shapeList.add(text);
        editor.addItem(text);
    }

    private void addLine() {
        MyLine line = new MyLine();
        shapeList.add(line);
        editor.addItem(line);
    }

    private void addImage() {
        var imageView = new MyImage().getImageView();
        var center = editor.sceneToLocal(scene.getWidth() / 2, scene.getHeight() / 2);
        var bounds = imageView.getLayoutBounds();
        imageView.relocate(center.getX() - bounds.getWidth() / 2, center.getY() - bounds.getHeight() / 2);
        editor.addItem(imageView);
    }

    private void addSVG() {
        var center = editor.sceneToLocal(scene.getWidth() / 2, scene.getHeight() / 2);
        MySVG image = new MySVG(center.getX(), center.getY());
        shapeList.add(image);
        editor.addItem(image);
    }
}
