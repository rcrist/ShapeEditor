package tutorial.rac.shapeeditor.library.shapes;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class MyRectangle extends Rectangle {
    public MyRectangle() {
        super(100, 100, Color.BLUE);
        setStroke(Color.RED);
        setStrokeWidth(5);
    }
}