package tutorial.rac.shapeeditor.library.shapes;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class MyText extends Text {
    public MyText(double centerX, double centerY) {
        setText("Edit Text");
        setFont(Font.font("Verdana", 32));
        setFill(Color.WHITE);

        var bounds = getLayoutBounds();
        setX(centerX - bounds.getCenterX());
        setY(centerY - bounds.getCenterY());
    }
}
