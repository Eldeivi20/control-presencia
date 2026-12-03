package software.ulpgc.presence.client.http;

record HealthResponse(String status) {
    boolean isUp() {
        return "UP".equals(status);
    }
}
