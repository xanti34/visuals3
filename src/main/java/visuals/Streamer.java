package visuals;

public class Streamer {
    public static String self(String real) {
        return ModuleManager.STREAMER.enabled && ModuleManager.ST_NAME.value ? "Hidden" : real;
    }
    public static String other(String real) {
        return ModuleManager.STREAMER.enabled && ModuleManager.ST_NICKS.value ? "Player" : real;
    }
}
