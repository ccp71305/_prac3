package com.inttra.mercury.oceanschedulesloader.utility;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * This class is used to
 * - Replaces arbitrary delimited string to a comma separated string, with double quotes around fields
 * - And removes unwanted characters (\n, \r)
 */
@Slf4j
public class CSVReader {

    private static final char DEFAULT_SEPARATOR = ',';
    private static final char DEFAULT_QUOTE = '"';

    /**
     * Format string input as a string containing commas separated fields with double quotes around each field
     * Uses a comma as the separator (to be replaced by a comma - i.e. no change)
     * @param cvsLine - Input line to be parsed
     * @return String containing comma separated fields with double quotes around each field
     */
    public static List<String> parseLine(String cvsLine) {
        return parseLine(cvsLine, DEFAULT_SEPARATOR, DEFAULT_QUOTE);
    }

    /**
     * Format string input as a string containing commas separated fields with double quotes around each field
     * Provided separator character will be replaced with a comma
     * @param cvsLine - Input line to be parsed
     * @param separators - Separator character to be replaced with a comma
     * @return String containing comma separated fields with double quotes around each field
     */
    public static List<String> parseLine(String cvsLine, char separators) {
        return parseLine(cvsLine, separators, DEFAULT_QUOTE);
    }

    /**
     * Format string input as a string containing commas separated fields with double quoting around fields
     * Provided separator character will be replaced with a comma
     * Provided custom quote character will be replaced with a double quote
     * @param cvsLine - Input line to be parsed
     * @param separators - Separator character to be replaced with a comma
     * @param customQuote - Custom quote character to be replaced with a double quote
     * @return String containing comma separated fields with double quotes around each field
     */
    public static List<String> parseLine(String cvsLine, char separators, char customQuote) {
        List<String> result = new ArrayList<>();

        //if empty, return!
        if (cvsLine == null || cvsLine.isEmpty()) {
            return result;
        }

        if (customQuote == ' ') {
            customQuote = DEFAULT_QUOTE;
        }

        if (separators == ' ') {
            separators = DEFAULT_SEPARATOR;
        }

        StringBuffer curVal = new StringBuffer();
        boolean inQuotes = false;
        boolean startCollectChar = false;
        boolean doubleQuotesInColumn = false;
        char[] chars = cvsLine.toCharArray();

        for (char ch : chars) {
            if (inQuotes) {
                startCollectChar = true;
                if (ch == customQuote) {
                    inQuotes = false;
                    doubleQuotesInColumn = false;
                } else {
                    if (ch == '\"') {
                        if (!doubleQuotesInColumn) {
                            curVal.append(ch);
                            doubleQuotesInColumn = true;
                        }
                    } else {
                        curVal.append(ch);
                    }
                }
            } else {
                if (ch == customQuote) {
                    inQuotes = true;

                    if (startCollectChar) {
                        curVal.append('"');
                    }
                } else if (ch == separators) {
                    result.add(curVal.toString());
                    curVal = new StringBuffer();
                    startCollectChar = false;
                } else if (ch == '\r') {
                    //ignore LF characters
                    continue;
                } else if (ch == '\n') {
                    //the end, break!
                    break;
                } else {
                    curVal.append(ch);
                }
            }
        }
        result.add(curVal.toString());
        return result;
    }
}