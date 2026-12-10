package tutorial.rac.shapeeditor.library.shapes;

import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class MyTriangle extends Polygon{
    public MyTriangle() {
        getPoints().setAll(
                200.0,200.0,
                300.0,300.0,
                200.0,300.0
        );
        setFill(Color.SKYBLUE);
        setStroke(Color.ORANGE);
        setStrokeWidth(3);
    }
}
