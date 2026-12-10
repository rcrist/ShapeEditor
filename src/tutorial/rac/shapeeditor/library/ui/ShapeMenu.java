package tutorial.rac.shapeeditor.library.ui;

import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;
import tutorial.rac.shapeeditor.themes.Theme;

public final class ShapeMenu extends Accordion {
    public ShapeMenu(Runnable addRectangle,
                     Runnable addCircle,
                     Runnable addTriangle,
                     Runnable addText,
                     Runnable addLine,
                     Runnable addImage,
                     Runnable addSVG,
                     Theme initialTheme) {
        applyTheme(initialTheme);

        ChoiceBox<Theme> themeChoice = new ChoiceBox<>();
        themeChoice.getItems().addAll(Theme.values());
        themeChoice.setValue(initialTheme);
        themeChoice.setMaxWidth(Double.MAX_VALUE);
        themeChoice.setAccessibleText("Theme");
        themeChoice.setOnAction(event -> applyTheme(themeChoice.getValue()));

        TitledPane shapes = section("Shapes",
                shapeButton("Add Rectangle", addRectangle),
                shapeButton("Add Circle", addCircle),
                shapeButton("Add Triangle", addTriangle),
                shapeButton("Add Line", addLine));
        getPanes().addAll(shapes,
                section("Text", shapeButton("Add Text", addText)),
                section("Images", shapeButton("Add Image", addImage), shapeButton("Add SVG", addSVG)),
                section("Theme", themeChoice));
        setExpandedPane(shapes);
        setPrefWidth(240);
        setStyle("-fx-background-color: -color-bg-subtle;");
    }

    private TitledPane section(String title, Node... controls) {
        return new TitledPane(title, new VBox(8, controls));
    }

    private Button shapeButton(String label, Runnable action) {
        Button button = new Button(label);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void applyTheme(Theme theme) {
        Application.setUserAgentStylesheet(theme.stylesheetUrl());
    }
}
