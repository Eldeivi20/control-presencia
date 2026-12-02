package software.ulpgc.presence.infrastructure.http.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import software.ulpgc.presence.infrastructure.http.InvalidRequestException;

public class JsonCodec {
    private final Gson gson = new GsonBuilder().disableHtmlEscaping().create();

    public String toJson(Object value) {
        return gson.toJson(value);
    }

    public <T> T fromJson(String json, Class<T> type) {
        T value = parse(json, type);
        if (value == null) throw new InvalidRequestException("The request body is empty");
        return value;
    }

    private <T> T parse(String json, Class<T> type) {
        try {
            return gson.fromJson(json, type);
        } catch (JsonParseException exception) {
            throw new InvalidRequestException("The request body is not valid JSON for " + type.getSimpleName());
        }
    }
}
