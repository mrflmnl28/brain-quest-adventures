package ui;

/**
 * Shared timing helpers for the "living UI" layer. All screen animation reads
 * time from here so gallery captures and tests can freeze or scrub the clock.
 */
public final class UIMotion {
    private static long overrideMillis = Long.MIN_VALUE;

    private UIMotion() {
    }

    /** Freeze the motion clock at an absolute epoch-millisecond value. */
    public static void setTimeOverride(long millis) {
        overrideMillis = millis;
    }

    public static void clearTimeOverride() {
        overrideMillis = Long.MIN_VALUE;
    }

    public static boolean isFrozen() {
        return overrideMillis != Long.MIN_VALUE;
    }

    public static long millis() {
        return overrideMillis != Long.MIN_VALUE ? overrideMillis : System.currentTimeMillis();
    }

    public static double seconds() {
        return millis() / 1000.0;
    }

    public static double clamp01(double v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    public static double clamp(double v, double min, double max) {
        return v < min ? min : (v > max ? max : v);
    }

    public static double lerp(double a, double b, double t) {
        return a + (b - a) * clamp01(t);
    }

    public static double easeOutCubic(double t) {
        t = clamp01(t);
        double u = 1 - t;
        return 1 - u * u * u;
    }

    public static double easeInOutSine(double t) {
        t = clamp01(t);
        return 0.5 - 0.5 * Math.cos(Math.PI * t);
    }

    public static double easeOutBack(double t) {
        t = clamp01(t);
        double c1 = 1.70158;
        double c3 = c1 + 1;
        double u = t - 1;
        return 1 + c3 * u * u * u + c1 * u * u;
    }

    /** 0..1 triangle wave, useful for slow pulses. */
    public static double pulse(double seconds, double periodSeconds) {
        if (periodSeconds <= 0) {
            return 0;
        }
        double phase = (seconds % periodSeconds) / periodSeconds;
        return phase < 0.5 ? phase * 2 : (1 - phase) * 2;
    }

    /** 0..1 sine breathing loop. */
    public static double breathe(double seconds, double periodSeconds) {
        if (periodSeconds <= 0) {
            return 0;
        }
        return 0.5 + 0.5 * Math.sin(seconds * Math.PI * 2 / periodSeconds);
    }

    /** Frame-rate independent approach toward a target. */
    public static double approach(double current, double target, double deltaSeconds, double halfLife) {
        if (halfLife <= 0) {
            return target;
        }
        double k = 1 - Math.pow(0.5, Math.max(0, deltaSeconds) / halfLife);
        return current + (target - current) * k;
    }
}
