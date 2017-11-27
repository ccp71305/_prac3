package com.inttra.mercury.cam.excel.forecast.regex;

import java.util.regex.Pattern;

public final class ForecastExcelRegexp {

    /**
     * Sample value: Wk34, 2017 or WK34,2017
     * <br>
     * Group #1 - week of the year number
     * <br>
     * Group #2 - year
     */
    public static final Pattern WEEK_YEAR_REGEX = Pattern.compile("^\\s*Wk\\s(\\d{1,2}),\\s?(\\d{4})\\s*$", Pattern.CASE_INSENSITIVE);

    /**
     * Sample value: 111111111111111 (05-Oct-17-Oct-17)
     * <br>
     * Group #1 - contract number
     * <br>
     * Group #2 - start date
     * <br>
     * Group #3 - end date
     */
    public static final Pattern CONTRACT_NUMBER_REGEX =
            Pattern.compile("^\\s*([a-zA-Z0-9_. -]{1,35})\\s?(\\((\\d{2}-[a-zA-Z]{3}-\\d{4})-(\\d{2}-[a-zA-Z]{3}-\\d{4})\\))?\\s*$");

    /**
     * Sample value: MAEU - Maersk or 22UP - 20 Hard Top
     * <br>
     * Group #1 - code
     * <br>
     * Group #2 - description
     */
    public static final Pattern CODE_WITH_DESCRIPTION_REGEX = Pattern.compile("^\\s*(\\w+)\\s-\\s(.*)");

    /**
     * Any pair of continents with dash between, e.g. AS-AF
     */
    public static final Pattern TRADE_LANE_PATTERN = Pattern.compile("(AF|AS|EU|OC|NA|SA)-(AF|AS|EU|OC|NA|SA)");
}
