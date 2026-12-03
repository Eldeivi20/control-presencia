package software.ulpgc.presence.client.http;

record ErrorResponse(String error, String message) {
    static ErrorResponse unknown(String body) {
        return new ErrorResponse("UNKNOWN_ERROR", body);
    }
}
