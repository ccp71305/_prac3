package com.inttra.mercury.common.util;

public class CStringUtil {

    private static double SIZE_KILO = Math.pow(10, 3);
    private static double SIZE_MEGA = Math.pow(10, 6);
    private static double SIZE_GIGA = Math.pow(10, 9);
    private static double SIZE_TERA = Math.pow(10, 12);
    private static double SIZE_PETA = Math.pow(10, 15);
    private static double SIZE_EXA = Math.pow(10, 18);


    /**
     * Method converts string to millisecons.
     * String should be in format D..D[F]
     * D - any digit.
     * F: D:days, H:hours, M:minutes, S: seconds
     * L or none: milliseconds
     * NOTE: Formats can not be mixed !!! (ex: 12H3M)
     *
     * @param val
     * @return
     * @example "12M" 12 minutes
     * "1000" or "1000L" 1000 milliseconds ( 1 sec )
     * "3H" 3 hours
     */
    public static long parseInterval(String val) {
        try {
            if (val == null || val.length() == 0)
                throw new Error("Can not parse NULL value");

            val = val.trim();
            if (val.length() == 0)
                throw new Error("Can not parse empty value");

            char c;
            long multiplier = 1, result = 0;
            for (int i = 0; i < val.length(); ++i) {
                c = val.charAt(i);
                if (Character.isDigit(c))
                    continue;

                // If Non Digit character is not the last one - error
                if (i == 0 || i < val.length() - 1)
                    throw new Error("Letters allowed only at the LAST position of the string after numeric value.");

                // Parse numeric part of the expression
                result = Long.parseLong(val.substring(0, i));
                switch (c) {
                    case 'D':
                        multiplier = 86400000L;
                        break;
                    case 'H':
                        multiplier = 3600000L;
                        break;
                    case 'M':
                        multiplier = 60000L;
                        break;
                    case 'S':
                        multiplier = 1000L;
                        break;
                    case 'L':
                        multiplier = 1L;
                        break;
                    default:
                        throw new Error("Only days(D), hours(H), minutes(M), seconds(S), milliseconds(L) are allowed at the end of the string.");
                }
            }
            return result * multiplier;
        } catch (Throwable e) {
            throw new Error("Can not convert '" + val + "' to milliseconds. " + e.getMessage());
        }
    }

    /**
     * @param obj - Object, which is instance of String
     * @return TRUE if obj is null or if obj is instance of String and is blank, otherwise FALSE
     * @author Taras Klinchik
     */
    public static boolean nullOrBlank(Object obj) {
        return obj == null || (obj instanceof String) && ((String) obj).trim().length() == 0;
    }

    /**
     * Method converts string to seconds
     * String should be in format D..D[F]
     * D - any digit.
     * F: D:days, H:hours, M:minutes, S: seconds
     * L or none: milliseconds
     * NOTE: Formats can not be mixed !!! (ex: 12H3M)
     *
     * @param val
     * @return
     * @example "12M" 12 minutes
     * "1000" or "1000L" 1000 milliseconds ( 1 sec )
     * "3H" 3 hours
     */
    public static int parseSeconds(String val) {
        try {
            if (val == null || val.length() == 0)
                throw new Error("parseSeconds failed, can not parse NULL value");

            val = val.trim();
            if (val.length() == 0)
                throw new Error("parseSeconds failed, can not parse empty value");

            char c;
            int multiplier = 1, result = 0;
            for (int i = 0; i < val.length(); ++i) {
                c = val.charAt(i);
                if (Character.isDigit(c))
                    continue;

                // If Non Digit character is not the last one - error
                if (i == 0 || i < val.length() - 1)
                    throw new Error("Letters allowed only at the LAST position of the string after numeric value.");

                // Parse numeric part of the expression
                result = Integer.parseInt(val.substring(0, i));
                switch (c) {
                    case 'D':
                        multiplier = 86400;
                        break;
                    case 'H':
                        multiplier = 3600;
                        break;
                    case 'M':
                        multiplier = 60;
                        break;
                    case 'S':
                        multiplier = 1;
                        break;
                    case 'L':
                        multiplier = 1 / 1000;
                        break;

                    default:
                        throw new Error("Only days(D), hours(H), minutes(M), seconds(S), milliseconds(L) are allowed at the end of the string.");
                }
            }
            return result * multiplier;
        } catch (Throwable e) {
            throw new Error("Can not convert '" + val + "' to seconds. " + e.getMessage());
        }
    }
}
