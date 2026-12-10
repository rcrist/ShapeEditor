package tutorial.rac.shapeeditor.library.shapes;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.Objects;

public class MyImage extends Image {
    private final ImageView imageView;

    public MyImage() {
        super(Sprite.PAC_MAN.resourceUrl());
        imageView = new ImageView(this);
    }

    public ImageView getImageView() {
        return imageView;
    }

    public enum Sprite {
        PAC_MAN("Pac-Man", "pacmanRight.png"),
        RED_GHOST("Red Ghost", "redGhost.png"),
        PINK_GHOST("Pink Ghost", "pinkGhost.png"),
        ORANGE_GHOST("Orange Ghost", "orangeGhost.png"),
        BLUE_GHOST("Blue Ghost", "blueGhost.png"),
        CHERRY("Cherry", "cherry.png");

        private final String label;
        private final String filename;

        Sprite(String label, String filename) {
            this.label = label;
            this.filename = filename;
        }

        public String label() {
            return label;
        }

        public String resourceUrl() {
            String path = "/tutorial/rac/shapeeditor/assets/pacman/" + filename;
            return Objects.requireNonNull(MyImage.class.getResource(path), "Missing sprite: " + path).toExternalForm();
        }
    }
}
