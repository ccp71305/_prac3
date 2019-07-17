package com.inttra.mercury.common.util;

import com.inttra.mercury.common.exception.EException;

import java.util.List;

public class CStringUtil {

    private static double SIZE_KILO = Math.pow(10, 3);
    private static double SIZE_MEGA = Math.pow(10, 6);
    private static double SIZE_GIGA = Math.pow(10, 9);
    private static double SIZE_TERA = Math.pow(10, 12);
    private static double SIZE_PETA = Math.pow(10, 15);
    private static double SIZE_EXA = Math.pow(10, 18);


    public enum NBreakStringOption {
        FirstWhitespace(1),
        LastWhitespace(2),
        FirstNewline(4),
        LastNewline(8),
        DeleteNewline(32),
        RightTrimInline(64),
        LeftTrimInline(128);

        int _nCode = 0;

        NBreakStringOption(int nCode)
        {
            _nCode = nCode;
        }

        public int getCode()
        {
            return _nCode;
        }
    };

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

    public static void breakString	   ( String     			str,
                                           List<String>			lDestination,
                                           int        			nMinLineLength,
                                           int        			nMaxLineLength,
                                           NBreakStringOption... 	nOptions )
            throws     EException
    {
        breakString((str == null ? null : new CStringBuffer(str)), lDestination, nMinLineLength, nMaxLineLength, nOptions);
    }

    public static void breakString(		 CStringBuffer  		buf,
                                            List<String> lDestination,
                                            int            		nMinLineLength,
                                            int            		nMaxLineLength,
                                            NBreakStringOption... 	anOptions )
            throws         EException
    {
        CStringBuffer       bufLine         = new CStringBuffer(nMaxLineLength);
        int                 nStartIndex     = 0;
        int                 nEndIndex       = 0;
        int                 nCounter        = 0;
        int                 nNextStart      = 0;
        int					nOptions		= 0;
        boolean             bWordBreak      = true;

        if ( anOptions != null ) {
            for ( int i = 0; i < anOptions.length; i++ )
                nOptions = nOptions | anOptions[i].getCode();
        }

        if ( buf == null || buf.length() == 0 )
            return;

        if ( nMinLineLength > nMaxLineLength )
            throw new EException("Minimum line length cannot be greater maximum line length.");

        if ( nOptions == 0 && nMaxLineLength <= 0 )
            throw new EException("Maximum line length must be set if not breaking at a whitespace.");

        if ( (nOptions & NBreakStringOption.DeleteNewline.getCode()) == NBreakStringOption.DeleteNewline.getCode() )
            buf.replace('\n', ' ').replace('\r', ' ');

        while ( true ) {
            bWordBreak = true;

            if ( nCounter > buf.length() )
                throw new EException("Unexpected error occurred in break string algorithm : " + buf.toString() + " - " + nMinLineLength + " - " + nMaxLineLength + " - " + nOptions);
            nCounter++;
            if ( nOptions != 0 ) {
                nEndIndex  = ((buf.length() > nStartIndex + nMaxLineLength && nMaxLineLength > 0) ? (nStartIndex + nMaxLineLength) : buf.length());
                nNextStart = nEndIndex;
                bWordBreak = !(nEndIndex == buf.length());

                if ( (nOptions & NBreakStringOption.FirstNewline.getCode()) == NBreakStringOption.FirstNewline.getCode() ) {
                    int nNewLineIndex   = 0;
                    int     nCharCount              = 1;

                    nNewLineIndex = buf.indexOf(("\r\n").toCharArray(), nStartIndex + nMinLineLength, nEndIndex + 1 /*to account for a newline char that could be located right after max line length*/);
                    // While loop is used only to handle breaking of \r\n combination
                    // See comments below for more details
                    while ( nNewLineIndex != -1 ) {
                        switch ( buf.charAt(nNewLineIndex) ) {
                            case '\r':
                                if ( buf.length() > nNewLineIndex + 1 && buf.charAt(nNewLineIndex + 1) == '\n' ) // Check for \r\n combination
                                    nCharCount = 2;
                                break;
                            case '\n':
                                // Sometimes when Min Line Length is specified \r\n combination could be broken if search of a NEWLINE character would start at '\n' position
                                // therefore this is an adjustment to this case
                                if ( nMinLineLength > 0 && nNewLineIndex > 0 && buf.charAt(nNewLineIndex - 1) == '\r' ) {
                                    nNewLineIndex = buf.indexOf(("\r\n").toCharArray(), nStartIndex + nMinLineLength, nEndIndex);
                                    //Added the line, as it was getting into a infinite loop
                                    nNewLineIndex --;
                                    continue;
                                }
                                break;
                        }
                        nEndIndex = nNewLineIndex;
                        bWordBreak= false;
                        nNextStart= nEndIndex + nCharCount;
                        break;
                    }
                }
                if ( (nOptions & NBreakStringOption.FirstWhitespace.getCode()) == NBreakStringOption.FirstWhitespace.getCode() ) {
                    int nWhiteSpaceIndex = buf.indexOf((" \t\f").toCharArray(), nStartIndex + nMinLineLength, nEndIndex + 1/*to account for a whitespace char that could be located right after max line length*/);
                    if ( nWhiteSpaceIndex != -1 ) {  // if space character was found between start and end index then assign it to end index
                        nEndIndex = nWhiteSpaceIndex;
                        bWordBreak= false;
                        nNextStart= nEndIndex + 1;
                    }
                }
                else if ( (nOptions & NBreakStringOption.LastWhitespace.getCode()) == NBreakStringOption.LastWhitespace.getCode() ) {   // Breaks string at the last whitespace in line instead of breaking it in the middle of the word
                    if ( bWordBreak ) { // If current ending position is at the middle of the word
                        int nWhiteSpaceIndex = buf.lastIndexOf((" \t\f").toCharArray(), nEndIndex, nStartIndex + nMinLineLength);
                        if ( nWhiteSpaceIndex != -1 ) {
                            nEndIndex = nWhiteSpaceIndex;
                            bWordBreak= false;
                            nNextStart= nEndIndex + 1;
                        }
                    }
                }
                if ( (nOptions & NBreakStringOption.LastNewline.getCode()) == NBreakStringOption.LastNewline.getCode() ) {      // Breaks string at the last NEWLINE character in line instead of breaking it in the middle of the word
                    if ( bWordBreak ) {     // If current ending position is at the middle of the word
                        int nNewLineIndex   = 0;
                        int     nCharCount              = 1;

                        nNewLineIndex = buf.lastIndexOf(("\r\n").toCharArray(), nEndIndex, nStartIndex + nMinLineLength);
                        // While loop is used only to handle breaking of \r\n combination
                        // See comments below for more details
                        while ( nNewLineIndex != -1 ) {
                            switch ( buf.charAt(nNewLineIndex) ) {
                                case '\r':
                                    if ( buf.length() > nNewLineIndex + 1 && buf.charAt(nNewLineIndex + 1) == '\n' ) // Check for \r\n combination
                                        nCharCount = 2;
                                    break;
                                case '\n':
                                    // if found '\n' character not in the beginning of next line, then check for \r\n combination and move end index one char back
                                    if ( nNewLineIndex > nStartIndex + nMinLineLength && buf.charAt(nNewLineIndex - 1) == '\r' ) {
                                        nNewLineIndex--;
                                        nCharCount = 2;
                                    }
                                    else if ( nNewLineIndex == nStartIndex + nMinLineLength && nNewLineIndex > 0 && buf.charAt(nNewLineIndex - 1) == '\r' ) {
                                        // Sometimes when Min Line Length is specified \r\n combination could be broken if search of a NEWLINE character would start at '\n' position
                                        // therefore this is an adjustment to this case
                                        nNewLineIndex = buf.lastIndexOf(("\r\n").toCharArray(), nEndIndex, nStartIndex + nMinLineLength);
                                        continue;
                                    }
                                    break;
                            }
                            nEndIndex = nNewLineIndex;
                            bWordBreak= false;
                            nNextStart= nEndIndex + nCharCount;
                            break;
                        }
                    }
                }
                bufLine.append(buf.substring(nStartIndex, nEndIndex));

                if ( (nOptions & NBreakStringOption.RightTrimInline.getCode()) == NBreakStringOption.RightTrimInline.getCode() )
                    bufLine.rightTrim();
                if ( (nOptions & NBreakStringOption.LeftTrimInline.getCode()) == NBreakStringOption.LeftTrimInline.getCode() )
                    bufLine.leftTrim();

                lDestination.add(bufLine.toString());

                bufLine.clear();

                if ( (nOptions & NBreakStringOption.LeftTrimInline.getCode()) == NBreakStringOption.LeftTrimInline.getCode() ) {
                    while ( nNextStart < buf.length() && ( buf.charAt(nNextStart) == ' ' || buf.charAt(nNextStart) == '\t' || buf.charAt(nNextStart) == '\f') )
                        nNextStart++;
                }
                nStartIndex = nNextStart;
            }
            else {                                      // if break is based on min and max line length only
                nEndIndex = ((buf.length() > nStartIndex + nMaxLineLength) ? (nStartIndex + nMaxLineLength) : buf.length());

                if ( nMinLineLength != -1 && nEndIndex - nStartIndex < nMinLineLength ) {
                    if ( lDestination.size() > 0 && nMaxLineLength - (nMinLineLength - (nEndIndex - nStartIndex)) >= nMinLineLength ) {   // if there is enough characters in previous line to fulfil minimum length requirement for previous as well for current lines
                        String strPrev = (String)lDestination.remove(lDestination.size() - 1);

                        bufLine.append(strPrev.substring(0, nMaxLineLength - (nMinLineLength - (nEndIndex - nStartIndex))));
                        if ( (nOptions & NBreakStringOption.RightTrimInline.getCode()) == NBreakStringOption.RightTrimInline.getCode() )
                            bufLine.rightTrim();
                        if ( (nOptions & NBreakStringOption.LeftTrimInline.getCode()) == NBreakStringOption.LeftTrimInline.getCode() )
                            bufLine.leftTrim();
                        lDestination.add(bufLine.toString());

                        bufLine.clear();

                        bufLine.append(strPrev.substring((nMaxLineLength - (nMinLineLength - (nEndIndex - nStartIndex)))) + buf.substring(nStartIndex, nEndIndex));

                        if ( (nOptions & NBreakStringOption.RightTrimInline.getCode()) == NBreakStringOption.RightTrimInline.getCode() )
                            bufLine.rightTrim();
                        if ( (nOptions & NBreakStringOption.LeftTrimInline.getCode()) == NBreakStringOption.LeftTrimInline.getCode() )
                            bufLine.leftTrim();
                        lDestination.add(bufLine.toString());

                        bufLine.clear();
                    }
                    else {  // the line will come out under minimum length
                        bufLine.append(buf.substring(nStartIndex, nEndIndex));

                        if ( (nOptions & NBreakStringOption.RightTrimInline.getCode()) == NBreakStringOption.RightTrimInline.getCode() )
                            bufLine.rightTrim();
                        if ( (nOptions & NBreakStringOption.LeftTrimInline.getCode()) == NBreakStringOption.LeftTrimInline.getCode() )
                            bufLine.leftTrim();
                        lDestination.add(bufLine.toString());

                        bufLine.clear();
                    }
                }
                else {
                    bufLine.append(buf.substring(nStartIndex, nEndIndex));

                    if ( (nOptions & NBreakStringOption.RightTrimInline.getCode()) == NBreakStringOption.RightTrimInline.getCode() )
                        bufLine.rightTrim();
                    if ( (nOptions & NBreakStringOption.LeftTrimInline.getCode()) == NBreakStringOption.LeftTrimInline.getCode() )
                        bufLine.leftTrim();
                    lDestination.add(bufLine.toString());

                    bufLine.clear();
                }
                nStartIndex = nEndIndex;
            }
            if ( buf.length() <= nEndIndex )
                break;
        }
        return;
    }

}