package tutorial.rac.shapeeditor.library.ui;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import tutorial.rac.shapeeditor.library.shapes.MyText;

import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

public final class ShapeStyleMenu extends ContextMenu {
    private final Shape shape;

    public ShapeStyleMenu(Shape shape) {
        this.shape = shape;
        if (shape instanceof MyText text) {
            getItems().addAll(
                    menuItem("Edit Text…", () -> editText(text)),
                    menuItem("Font…", () -> editFont(text)),
                    menuItem("Font Size…", () -> editNumber("Font Size", "Size", text.getFont().getSize(),
                            Double.MIN_VALUE, size -> text.setFont(new Font(text.getFont().getName(), size))))
            );
        }
        getItems().addAll(
                menuItem("Fill Color…", () -> editColor("Fill Color", shape.getFill(), shape::setFill)),
                menuItem("Border Color…", () -> editColor("Border Color", shape.getStroke(), shape::setStroke)),
                menuItem("Border Width…", () -> editNumber("Border Width", "Width in pixels",
                        shape.getStrokeWidth(), 0, shape::setStrokeWidth)),
                menuItem("Rotation…", () -> editNumber("Rotation", "Angle in degrees",
                        shape.getRotate(), Double.NEGATIVE_INFINITY, shape::setRotate))
        );
    }

    private MenuItem menuItem(String label, Runnable action) {
        MenuItem item = new MenuItem(label);
        item.setOnAction(event -> action.run());
        return item;
    }

    private void editText(MyText text) {
        TextInputDialog dialog = new TextInputDialog(text.getText());
        dialog.setTitle("Edit Text");
        dialog.setHeaderText(null);
        dialog.setContentText("Text");
        showDialog(dialog, text::setText);
    }

    private void editFont(MyText text) {
        ComboBox<String> fonts = new ComboBox<>(FXCollections.observableArrayList(Font.getFontNames()));
        fonts.setValue(text.getFont().getName());
        fonts.setAccessibleText("Font");
        fonts.setPrefWidth(320);

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Font");
        dialog.getDialogPane().setContent(fonts);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> button == ButtonType.OK ? fonts.getValue() : null);
        showDialog(dialog, name -> text.setFont(new Font(name, text.getFont().getSize())));
    }

    private void editColor(String title, Paint current, Consumer<Color> apply) {
        ColorPicker picker = new ColorPicker(current instanceof Color color ? color : Color.TRANSPARENT);
        picker.setAccessibleText(title);

        Dialog<Color> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().setContent(picker);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> button == ButtonType.OK ? picker.getValue() : null);
        showDialog(dialog, apply);
    }

    private void editNumber(String title, String prompt, double current, double minimum, DoubleConsumer apply) {
        TextInputDialog dialog = new TextInputDialog(Double.toString(current));
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);
        var input = dialog.getEditor();
        dialog.getDialogPane().lookupButton(ButtonType.OK).disableProperty().bind(Bindings.createBooleanBinding(
                () -> !isValidNumber(input.getText(), minimum), input.textProperty()));
        showDialog(dialog, text -> apply.accept(Double.parseDouble(text)));
    }

    private <T> void showDialog(Dialog<T> dialog, Consumer<T> apply) {
        dialog.initOwner(shape.getScene().getWindow());
        dialog.setOnHidden(event -> {
            T result = dialog.getResult();
            if (result != null) {
                apply.accept(result);
            }
        });
        dialog.show();
    }

    private boolean isValidNumber(String text, double minimum) {
        try {
            double value = Double.parseDouble(text);
            return Double.isFinite(value) && value >= minimum;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
