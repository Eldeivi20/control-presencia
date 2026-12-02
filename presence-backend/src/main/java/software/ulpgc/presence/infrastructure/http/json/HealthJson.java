package software.ulpgc.presence.infrastructure.http.json;

public record HealthJson(String status) {
    public static HealthJson up() {
        return new HealthJson("UP");
    }
}
