package tutorial.rac.shapeeditor.library.ui;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import tutorial.rac.shapeeditor.library.shapes.MyImage.Sprite;

public final class ImageSelectionMenu extends ContextMenu {
    public ImageSelectionMenu(ImageView imageView) {
        ToggleGroup choices = new ToggleGroup();
        for (Sprite sprite : Sprite.values()) {
            String url = sprite.resourceUrl();
            RadioMenuItem item = new RadioMenuItem(sprite.label());
            item.setToggleGroup(choices);
            item.setSelected(url.equals(imageView.getImage().getUrl()));
            item.setOnAction(event -> imageView.setImage(new Image(url)));
            getItems().add(item);
        }
    }
}
