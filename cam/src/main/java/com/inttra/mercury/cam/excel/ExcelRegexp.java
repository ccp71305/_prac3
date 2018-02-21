package com.inttra.mercury.cam.excel;

import java.util.regex.Pattern;

public final class ExcelRegexp {

    public static final Pattern WEEK_YEAR_REGEX = Pattern.compile("^\\s*Wk\\s(\\d{1,2}),\\s?(\\d{4})\\s*$", Pattern.CASE_INSENSITIVE);
    public static final Pattern CONTRACT_NUMBER_NO_DATES_REGEX = Pattern.compile("[a-zA-Z0-9_. /-]{1,1024}");
    public static final Pattern CONTRACT_NUMBER_REGEX =
            Pattern.compile("^\\s*([a-zA-Z0-9_. /-]{1,1024})\\s?(\\((\\d{2}-[a-zA-Z]{3}-\\d{4})-(\\d{2}-[a-zA-Z]{3}-\\d{4})\\))?\\s*$");

    public static final Pattern CODE_WITH_DESCRIPTION_REGEX = Pattern.compile("^\\s*(\\w+)\\s-\\s(.*)");
}
