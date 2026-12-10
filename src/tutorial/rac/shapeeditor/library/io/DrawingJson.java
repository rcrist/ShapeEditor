package tutorial.rac.shapeeditor.library.io;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import tutorial.rac.shapeeditor.library.shapes.MyCircle;
import tutorial.rac.shapeeditor.library.shapes.MyImage.Sprite;
import tutorial.rac.shapeeditor.library.shapes.MyLine;
import tutorial.rac.shapeeditor.library.shapes.MyRectangle;
import tutorial.rac.shapeeditor.library.shapes.MySVG;
import tutorial.rac.shapeeditor.library.shapes.MyText;
import tutorial.rac.shapeeditor.library.shapes.MyTriangle;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class DrawingJson {
    private DrawingJson() {}

    public static List<Node> load(Path source) throws IOException {
        Fields document = Fields.from(JsonParser.parse(Files.readString(source)));
        double version = document.number("version");
        if (version != 1) {
            throw new IllegalArgumentException("Unsupported drawing version: " + version);
        }

        List<Node> items = new ArrayList<>();
        for (Object value : document.array("items")) {
            try {
                items.add(readItem(Fields.from(value)));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Item " + (items.size() + 1) + ": " + exception.getMessage(), exception);
            }
        }
        return items;
    }

    public static void save(Path destination, double canvasWidth, double canvasHeight, List<? extends Node> items)
            throws IOException {
        String json = "{\n  \"version\": 1,\n"
                + "  \"canvasWidth\": " + jsonValue(canvasWidth) + ",\n"
                + "  \"canvasHeight\": " + jsonValue(canvasHeight) + ",\n"
                + "  \"items\": " + items.stream().map(DrawingJson::itemFields).map(DrawingJson::jsonObject)
                        .collect(Collectors.joining(",\n    ", "[\n    ", "\n  ]"))
                + "\n}\n";

        Path target = destination.toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), ".drawing-", ".tmp");
        try {
            Files.writeString(temporary, json);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static Node readItem(Fields fields) {
        String type = fields.text("type");
        Node item = switch (type) {
            case "rectangle" -> {
                var rectangle = new MyRectangle();
                rectangle.setX(fields.number("x"));
                rectangle.setY(fields.number("y"));
                rectangle.setWidth(fields.number("width"));
                rectangle.setHeight(fields.number("height"));
                rectangle.setArcWidth(fields.number("arcWidth"));
                rectangle.setArcHeight(fields.number("arcHeight"));
                yield rectangle;
            }
            case "circle" -> {
                var circle = new MyCircle();
                circle.setCenterX(fields.number("centerX"));
                circle.setCenterY(fields.number("centerY"));
                circle.setRadius(fields.number("radius"));
                yield circle;
            }
            case "polygon" -> {
                var polygon = new MyTriangle();
                polygon.getPoints().setAll(fields.points(3));
                yield polygon;
            }
            case "polyline" -> {
                var line = new MyLine();
                line.getPoints().setAll(fields.points(2));
                yield line;
            }
            case "svgPath" -> {
                var path = new MySVG(0, 0);
                path.setContent(fields.text("content"));
                path.setFillRule(FillRule.valueOf(fields.text("fillRule")));
                yield path;
            }
            case "text" -> readText(fields);
            case "image" -> readImage(fields);
            default -> throw new IllegalArgumentException("Unsupported drawing item: " + type);
        };
        item.setLayoutX(fields.number("layoutX"));
        item.setLayoutY(fields.number("layoutY"));
        item.setTranslateX(fields.number("translateX"));
        item.setTranslateY(fields.number("translateY"));
        item.setRotate(fields.number("rotation"));
        if (item instanceof Shape shape) {
            shape.setFill(fields.color("fill"));
            shape.setStroke(fields.color("stroke"));
            shape.setStrokeWidth(fields.number("strokeWidth"));
        }
        return item;
    }

    private static MyText readText(Fields fields) {
        double size = fields.number("fontSize");
        if (size <= 0) {
            throw new IllegalArgumentException("Font size must be positive");
        }
        var text = new MyText(0, 0);
        text.setText(fields.text("text"));
        text.setFont(new Font(fields.text("fontName"), size));
        text.setX(fields.number("x"));
        text.setY(fields.number("y"));
        return text;
    }

    private static ImageView readImage(Fields fields) {
        Sprite sprite = Sprite.valueOf(fields.text("sprite"));
        Image image = new Image(sprite.resourceUrl());
        if (image.isError()) {
            throw new IllegalArgumentException("Could not load image " + sprite.label(), image.getException());
        }
        ImageView view = new ImageView(image);
        view.setX(fields.number("x"));
        view.setY(fields.number("y"));
        view.setFitWidth(fields.number("fitWidth"));
        view.setFitHeight(fields.number("fitHeight"));
        view.setPreserveRatio(fields.require("preserveRatio", Boolean.class));
        return view;
    }

    private static Map<String, Object> itemFields(Node item) {
        Map<String, Object> fields = new LinkedHashMap<>();
        switch (item) {
            case Rectangle rectangle -> {
                fields.put("type", "rectangle");
                fields.put("x", rectangle.getX());
                fields.put("y", rectangle.getY());
                fields.put("width", rectangle.getWidth());
                fields.put("height", rectangle.getHeight());
                fields.put("arcWidth", rectangle.getArcWidth());
                fields.put("arcHeight", rectangle.getArcHeight());
            }
            case Circle circle -> {
                fields.put("type", "circle");
                fields.put("centerX", circle.getCenterX());
                fields.put("centerY", circle.getCenterY());
                fields.put("radius", circle.getRadius());
            }
            case Polygon polygon -> {
                fields.put("type", "polygon");
                fields.put("points", polygon.getPoints());
            }
            case Polyline line -> {
                fields.put("type", "polyline");
                fields.put("points", line.getPoints());
            }
            case SVGPath path -> {
                fields.put("type", "svgPath");
                fields.put("content", path.getContent());
                fields.put("fillRule", path.getFillRule().name());
            }
            case Text text -> {
                fields.put("type", "text");
                fields.put("text", text.getText());
                fields.put("x", text.getX());
                fields.put("y", text.getY());
                fields.put("fontName", text.getFont().getName());
                fields.put("fontSize", text.getFont().getSize());
            }
            case ImageView image -> {
                fields.put("type", "image");
                fields.put("sprite", spriteName(image));
                fields.put("x", image.getX());
                fields.put("y", image.getY());
                fields.put("fitWidth", image.getFitWidth());
                fields.put("fitHeight", image.getFitHeight());
                fields.put("preserveRatio", image.isPreserveRatio());
            }
            default -> throw new IllegalArgumentException("Unsupported drawing item: " + item.getClass().getSimpleName());
        }
        fields.put("layoutX", item.getLayoutX());
        fields.put("layoutY", item.getLayoutY());
        fields.put("translateX", item.getTranslateX());
        fields.put("translateY", item.getTranslateY());
        fields.put("rotation", item.getRotate());
        if (item instanceof Shape shape) {
            fields.put("fill", colorChannels(shape.getFill()));
            fields.put("stroke", colorChannels(shape.getStroke()));
            fields.put("strokeWidth", shape.getStrokeWidth());
        }
        return fields;
    }

    private static String spriteName(ImageView image) {
        String url = image.getImage().getUrl();
        return Arrays.stream(Sprite.values())
                .filter(sprite -> sprite.resourceUrl().equals(url))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported drawing image"))
                .name();
    }

    private static List<Double> colorChannels(Paint paint) {
        return switch (paint) {
            case null -> null;
            case Color color -> List.of(color.getRed(), color.getGreen(), color.getBlue(), color.getOpacity());
            default -> throw new IllegalArgumentException("Unsupported drawing color: " + paint);
        };
    }

    private static String jsonObject(Map<String, Object> fields) {
        return fields.entrySet().stream()
                .map(field -> quote(field.getKey()) + ": " + jsonValue(field.getValue()))
                .collect(Collectors.joining(", ", "{", "}"));
    }

    private static String jsonValue(Object value) {
        return switch (value) {
            case null -> "null";
            case String text -> quote(text);
            case Double number when Double.isFinite(number) -> number.toString();
            case Boolean flag -> flag.toString();
            case List<?> values -> values.stream().map(DrawingJson::jsonValue).collect(Collectors.joining(", ", "[", "]"));
            default -> throw new IllegalArgumentException("Invalid drawing value: " + value);
        };
    }

    private static String quote(String text) {
        StringBuilder output = new StringBuilder("\"");
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            switch (character) {
                case '"' -> output.append("\\\"");
                case '\\' -> output.append("\\\\");
                default -> {
                    if (character < ' ' || Character.isSurrogate(character)) {
                        output.append("\\u%04x".formatted((int) character));
                    } else {
                        output.append(character);
                    }
                }
            }
        }
        return output.append('"').toString();
    }

    private record Fields(Map<?, ?> values) {
        private static Fields from(Object value) {
            if (value instanceof Map<?, ?> map) {
                return new Fields(map);
            }
            throw new IllegalArgumentException("Expected a JSON object");
        }

        private <T> T require(String name, Class<T> type) {
            Object value = values.get(name);
            if (!type.isInstance(value)) {
                throw new IllegalArgumentException("Missing or invalid field: " + name);
            }
            return type.cast(value);
        }

        private String text(String name) {
            return require(name, String.class);
        }

        private double number(String name) {
            return require(name, Double.class);
        }

        private List<?> array(String name) {
            return require(name, List.class);
        }

        private List<Double> numbers(String name) {
            return array(name).stream().map(value -> {
                if (value instanceof Double number) {
                    return number;
                }
                throw new IllegalArgumentException("Expected numbers in " + name);
            }).toList();
        }

        private List<Double> points(int minimumPoints) {
            List<Double> coordinates = numbers("points");
            if (coordinates.size() < minimumPoints * 2 || coordinates.size() % 2 != 0) {
                throw new IllegalArgumentException("Expected x, y coordinate pairs in points");
            }
            return coordinates;
        }

        private Color color(String name) {
            if (values.containsKey(name) && values.get(name) == null) {
                return null;
            }
            List<Double> channels = numbers(name);
            if (channels.size() != 4) {
                throw new IllegalArgumentException("Expected four color channels in " + name);
            }
            return new Color(channels.get(0), channels.get(1), channels.get(2), channels.get(3));
        }
    }
}
