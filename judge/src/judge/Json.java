package judge;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import java.math.BigDecimal;

final class Json {
    private static final Pattern NUMBER = Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");
    private final String text;
    private int pos;

    private Json(String text) { this.text = text; }
    static Object read(Path path) throws IOException {
        if (Files.size(path) > 262144) throw new IOException("JSON too large");
        return parse(Files.readString(path));
    }
    static Object parse(String text) {
        Json reader = new Json(text);
        Object value = reader.value(0);
        reader.space();
        if (reader.pos != text.length()) throw reader.invalid();
        return value;
    }
    private IllegalArgumentException invalid() { return new IllegalArgumentException("JSON: " + pos); }
    private void space() { while (pos < text.length() && " \r\n\t".indexOf(text.charAt(pos)) >= 0) pos++; }
    private boolean take(char token) { space(); return pos < text.length() && text.charAt(pos) == token && ++pos > 0; }
    private void need(char token) { if (!take(token)) throw invalid(); }
    private Object value(int depth) {
        if (depth > 32) throw invalid();
        if (take('{')) {
            Map<String,Object> result = new LinkedHashMap<>();
            if (!take('}')) {
                do {
                    String key = string();
                    if (result.containsKey(key)) throw invalid();
                    need(':');
                    result.put(key, value(depth + 1));
                } while (take(','));
                need('}');
            }
            return result;
        }
        if (take('[')) {
            List<Object> result = new ArrayList<>();
            if (!take(']')) {
                do { result.add(value(depth + 1)); } while (take(','));
                need(']');
            }
            return result;
        }
        if (pos < text.length() && text.charAt(pos) == '"') return string();
        if (text.startsWith("true", pos)) { pos += 4; return true; }
        if (text.startsWith("false", pos)) { pos += 5; return false; }
        if (text.startsWith("null", pos)) { pos += 4; return null; }
        var number = NUMBER.matcher(text).region(pos, text.length());
        if (!number.lookingAt()) throw invalid();
        pos = number.end();
        return new BigDecimal(number.group());
    }
    private String string() {
        need('"');
        StringBuilder result = new StringBuilder();
        while (pos < text.length()) {
            char ch = text.charAt(pos++);
            if (ch == '"') {
                if (!java.nio.charset.StandardCharsets.UTF_8.newEncoder().canEncode(result)) throw invalid();
                return result.toString();
            }
            if (ch < 32) throw invalid();
            if (ch == '\\') {
                if (pos == text.length()) throw invalid();
                ch = switch (text.charAt(pos++)) {
                    case '"' -> '"'; case '\\' -> '\\'; case '/' -> '/'; case 'b' -> '\b';
                    case 'f' -> '\f'; case 'n' -> '\n'; case 'r' -> '\r'; case 't' -> '\t';
                    case 'u' -> {
                        if (pos + 4 > text.length() || !text.substring(pos, pos + 4).matches("[0-9a-fA-F]{4}")) throw invalid();
                        char code = (char) Integer.parseInt(text.substring(pos, pos + 4), 16);
                        pos += 4;
                        yield code;
                    }
                    default -> throw invalid();
                };
            }
            result.append(ch);
        }
        throw invalid();
    }
    @SuppressWarnings("unchecked")
    static Map<String,Object> obj(Object value) { return (Map<String,Object>) Objects.requireNonNull(value); }
    static List<?> list(Object value) { return (List<?>) Objects.requireNonNull(value); }
    static String str(Object value) { return (String) Objects.requireNonNull(value); }
    static int integer(Object value) { return ((Number) value instanceof BigDecimal decimal ? decimal : new BigDecimal(value.toString())).intValueExact(); }
    static Map<String,Object> map(Object... entries) {
        Map<String,Object> result = new LinkedHashMap<>();
        for (int index = 0; index < entries.length; index += 2) result.put((String) entries[index], entries[index + 1]);
        return result;
    }
    static String write(Object value) {
        if (value == null) return "null";
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map<?,?> map) {
            StringJoiner out = new StringJoiner(",", "{", "}");
            map.forEach((key, item) -> out.add(write(key) + ":" + write(item)));
            return out.toString();
        }
        if (value instanceof Collection<?> list) {
            StringJoiner out = new StringJoiner(",", "[", "]");
            list.forEach(item -> out.add(write(item)));
            return out.toString();
        }
        StringBuilder out = new StringBuilder("\"");
        for (char ch : value.toString().toCharArray()) {
            if (ch == '"' || ch == '\\') out.append('\\').append(ch);
            else if (ch < 32 || Character.isSurrogate(ch)) out.append(String.format("\\u%04x", (int) ch));
            else out.append(ch);
        }
        return out.append('"').toString();
    }
}
