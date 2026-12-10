package tutorial.rac.shapeeditor.library.shapes;

import javafx.scene.paint.Color;
import javafx.scene.shape.Polyline;

public class MyLine extends Polyline {
    public MyLine() {
        super(50, 100, 100, 50, 150, 100);

        setStroke(Color.SKYBLUE);
        setStrokeWidth(3);
    }
}
