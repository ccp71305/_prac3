package com.inttra.mercury.cfast.dashboards.util;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class NumberUtils {
    private static final BigDecimal PERCENTAGE = BigDecimal.valueOf(100);

    public static double divideToPercentage(double numerator, double denominator, int precision) {
        if (denominator == 0) {
            return 0;
        }
        return BigDecimal.valueOf(numerator)
                .multiply(PERCENTAGE)
                .divide(BigDecimal.valueOf(denominator), precision, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static double formatForecastTeu(double teu) {
        return Math.round(teu * 10) / 10.0d;
    }
}
