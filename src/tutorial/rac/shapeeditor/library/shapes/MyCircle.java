package tutorial.rac.shapeeditor.library.shapes;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class MyCircle extends Circle {
    public MyCircle() {
        super(100, 100, 50, Color.GREEN);
        setStroke(Color.PURPLE);
        setStrokeWidth(5);
    }
}
