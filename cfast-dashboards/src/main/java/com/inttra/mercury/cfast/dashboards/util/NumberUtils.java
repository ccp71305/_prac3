package com.inttra.mercury.cfast.dashboards.util;

public class NumberUtils {
    public static float divide(double numerator, double denominator, int precision) {
        if (denominator == 0) return 0;
        final double quotient = numerator / denominator;
        final double pow = Math.pow(10, precision);
        return (float) (Math.round(quotient * pow) / pow);
    }

    public static float divideToPercentage(double numerator, double denominator, int precision) {
        return 100 * divide(numerator, denominator, precision + 2);
    }
}
