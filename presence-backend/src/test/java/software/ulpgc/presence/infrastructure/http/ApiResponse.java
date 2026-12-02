package software.ulpgc.presence.infrastructure.http;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

record ApiResponse(int status, String body) {
    JsonObject object() {
        return JsonParser.parseString(body).getAsJsonObject();
    }

    JsonArray array() {
        return JsonParser.parseString(body).getAsJsonArray();
    }

    String error() {
        return object().get("error").getAsString();
    }
}
