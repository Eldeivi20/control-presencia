package software.ulpgc.presence.client.http;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.function.Function;

final class TextAdapter<T> extends TypeAdapter<T> {
    private final Function<String, T> parser;
    private final Function<T, String> formatter;

    TextAdapter(Function<String, T> parser, Function<T, String> formatter) {
        this.parser = parser;
        this.formatter = formatter;
    }

    @Override
    public void write(JsonWriter writer, T value) throws IOException {
        writer.value(formatter.apply(value));
    }

    @Override
    public T read(JsonReader reader) throws IOException {
        return parser.apply(reader.nextString());
    }
}
