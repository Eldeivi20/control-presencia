package software.ulpgc.presence.infrastructure.http;

import io.javalin.http.Context;
import software.ulpgc.presence.infrastructure.http.json.JsonCodec;

class JsonReplier {
    private static final String JSON_CONTENT_TYPE = "application/json; charset=utf-8";
    private static final int OK = 200;
    private static final int CREATED = 201;

    private final JsonCodec json;

    JsonReplier(JsonCodec json) {
        this.json = json;
    }

    void ok(Context context, Object body) {
        reply(context, OK, body);
    }

    void created(Context context, Object body) {
        reply(context, CREATED, body);
    }

    void reply(Context context, int status, Object body) {
        context.status(status).contentType(JSON_CONTENT_TYPE).result(json.toJson(body));
    }
}
