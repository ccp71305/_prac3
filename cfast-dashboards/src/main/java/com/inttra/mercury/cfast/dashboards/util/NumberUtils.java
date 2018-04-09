package com.inttra.mercury.cfast.dashboards.util;

public class NumberUtils {
    private static final int PERCENTAGE = 100;

    public static float divideToPercentage(float numerator, float denominator, int precision) {
        if (denominator == 0) {
            return 0;
        }
        final double quotient = numerator / denominator;
        final double pow = Math.pow(10, precision);
        return (float) (Math.round(PERCENTAGE * quotient * pow) / pow);
    }
}
