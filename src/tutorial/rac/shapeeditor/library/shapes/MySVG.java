package tutorial.rac.shapeeditor.library.shapes;

import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

public class MySVG extends SVGPath{
    public MySVG(double centerX, double centerY) {
        setContent("M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 " +
                "2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09 " +
                "C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5 " +
                "c0 3.78-3.4 6.86-8.55 11.54L12 21.35z");

        setFill(Color.CRIMSON);
        setStroke(Color.DARKRED);
        setStrokeWidth(2);

        var bounds = getLayoutBounds();
        setLayoutX(centerX - bounds.getCenterX());
        setLayoutY(centerY - bounds.getCenterY());
    }
}
