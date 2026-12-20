package visuals;

public class Ease {
    public static float outCubic(float t) { return 1f - (float) Math.pow(1f - t, 3); }
    public static float outBack(float t) {
        float c1 = 1.70158f, c3 = c1 + 1f;
        return 1f + c3 * (float) Math.pow(t - 1f, 3) + c1 * (float) Math.pow(t - 1f, 2);
    }
}
