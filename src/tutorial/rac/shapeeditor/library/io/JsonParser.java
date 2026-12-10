package tutorial.rac.shapeeditor.library.io;

import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

final class JsonParser {
    private static final Pattern NUMBER = Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");
    private static final int MAX_NESTING = 16;

    private final String source;
    private int position;

    private JsonParser(String source) {
        this.source = source;
        position = source.startsWith("\uFEFF") ? 1 : 0;
    }

    static Object parse(String source) {
        JsonParser parser = new JsonParser(source);
        Object value = parser.readValue(0);
        parser.skipWhitespace();
        if (parser.position != source.length()) {
            throw parser.error("Unexpected trailing content");
        }
        return value;
    }

    private Object readValue(int depth) {
        if (depth > MAX_NESTING) {
            throw error("Drawing data is nested too deeply");
        }
        skipWhitespace();
        if (position == source.length()) {
            throw error("Expected a JSON value");
        }
        return switch (source.charAt(position)) {
            case '{' -> readObject(depth + 1);
            case '[' -> readArray(depth + 1);
            case '"' -> readString();
            case 't' -> readLiteral("true", true);
            case 'f' -> readLiteral("false", false);
            case 'n' -> readLiteral("null", null);
            default -> readNumber();
        };
    }

    private Map<String, Object> readObject(int depth) {
        position++;
        Map<String, Object> fields = new LinkedHashMap<>();
        if (!take('}')) {
            do {
                String name = readString();
                expect(':');
                if (fields.containsKey(name)) {
                    throw error("Duplicate field " + name);
                }
                fields.put(name, readValue(depth));
            } while (take(','));
            expect('}');
        }
        return fields;
    }

    private List<Object> readArray(int depth) {
        position++;
        List<Object> values = new ArrayList<>();
        if (!take(']')) {
            do {
                values.add(readValue(depth));
            } while (take(','));
            expect(']');
        }
        return values;
    }

    private String readString() {
        expect('"');
        StringBuilder text = new StringBuilder();
        while (position < source.length()) {
            char character = source.charAt(position++);
            if (character == '"') {
                return text.toString();
            }
            if (character < ' ') {
                throw error("Unescaped control character in text");
            }
            text.append(character == '\\' ? readEscape() : character);
        }
        throw error("Unterminated string");
    }

    private char readEscape() {
        if (position == source.length()) {
            throw error("Incomplete escape sequence");
        }
        return switch (source.charAt(position++)) {
            case '"' -> '"';
            case '\\' -> '\\';
            case '/' -> '/';
            case 'b' -> '\b';
            case 'f' -> '\f';
            case 'n' -> '\n';
            case 'r' -> '\r';
            case 't' -> '\t';
            case 'u' -> readUnicode();
            default -> throw error("Invalid escape sequence");
        };
    }

    private char readUnicode() {
        int end = position + 4;
        if (end > source.length()) {
            throw error("Incomplete Unicode escape");
        }
        try {
            char character = (char) HexFormat.fromHexDigits(source, position, end);
            position = end;
            return character;
        } catch (IllegalArgumentException exception) {
            throw error("Invalid Unicode escape");
        }
    }

    private Object readLiteral(String literal, Object value) {
        if (!source.startsWith(literal, position)) {
            throw error("Expected " + literal);
        }
        position += literal.length();
        return value;
    }

    private double readNumber() {
        var matcher = NUMBER.matcher(source).region(position, source.length());
        if (!matcher.lookingAt()) {
            throw error("Expected a JSON value");
        }
        position = matcher.end();
        double number = Double.parseDouble(matcher.group());
        if (!Double.isFinite(number)) {
            throw error("Number is outside the supported range");
        }
        return number;
    }

    private boolean take(char expected) {
        skipWhitespace();
        if (position < source.length() && source.charAt(position) == expected) {
            position++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        if (!take(expected)) {
            throw error("Expected '" + expected + "'");
        }
    }

    private void skipWhitespace() {
        while (position < source.length() && " \t\r\n".indexOf(source.charAt(position)) >= 0) {
            position++;
        }
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(message + " at character " + (position + 1));
    }
}
