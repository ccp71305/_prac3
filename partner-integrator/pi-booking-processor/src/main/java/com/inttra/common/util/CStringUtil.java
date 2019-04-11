package com.inttra.common.util;

import com.inttra.common.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CStringUtil {

	private static double SIZE_KILO 		= Math.pow(10, 3);
	private static double SIZE_MEGA 		= Math.pow(10, 6);
	private static double SIZE_GIGA 		= Math.pow(10, 9);
	private static double SIZE_TERA 		= Math.pow(10, 12);
	private static double SIZE_PETA 		= Math.pow(10, 15);
	private static double SIZE_EXA 			= Math.pow(10, 18);

	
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
	
    public enum NSizeUnit {
    	
    	Gigabyte("GB", 0x40000000), Megabyte("MB", 0x100000), Kilobyte("KB", 0x400), Byte("B",1);

    	String _code;
    	long _size;
    	
    	NSizeUnit(String code, long size) {
    		_code = code;
    		_size = size;
    	}
    	
    	public String getCode() {
    		return _code;
    	}
    	public long getSize() {
    		return _size;
    	}
    	public static NSizeUnit resolve(String code) throws EException{
    		if (code == null)
				throw new EException("Unable to resolve NSizeUnit :" + code);
    		NSizeUnit[] all = values();
    		for (NSizeUnit each : all) {
    			if (each.getCode().equalsIgnoreCase(code))
    				return each;
    		}
			throw new EException("Unable to resolve NSizeUnit :" + code);
    	}
    };

    public static void main(String[] astr)
    {
    	TreeSet<Integer> 			set1 = new TreeSet<Integer>();
    	HashSet<Integer> 			set2 = new HashSet<Integer>();
    	HashMap<Integer, String> 	set3 = new HashMap<Integer, String>();
    	Integer[]					an	 = new Integer[5];
    	int							count= 0;
    	
    	while ( set1.size() != an.length ) {
    		int n = (int)(Math.random() * 1000);
    		set1.add(n);
    		set2.add(n);
    		set3.put(n, "Test");
    		an[count++] = n;
    	}
    	System.out.println("Size is " + set1.size());
    	
    	long lTime1 = 0;
    	long lTime2 = 0;
    	long lTime3 = 0;
    	long lTime4 = 0;
    	
    	for ( int i = 0; i < 100000; i++ ) {
    		int n = (int)Math.random() * 1000;
    		long lStart = 0;
    		
    		lStart = System.nanoTime();
    		set1.contains(n);
    		lTime1 += System.nanoTime() - lStart;
    		
    		lStart = System.nanoTime();
    		set2.contains(n);
    		lTime2 += System.nanoTime() - lStart;
    		
    		lStart = System.nanoTime();
    		set3.containsKey(n);
    		lTime3 += System.nanoTime() - lStart;
    		
    		lStart = System.nanoTime();
    		for ( int j = 0; j < an.length; j++ ) {
    			if ( an[j] == n )
    				break;
    		}
    		lTime4 += System.nanoTime() - lStart;
    	}
    	System.out.println("TreeSet       : " + lTime1);
    	System.out.println("HashSet       : " + lTime2);
    	System.out.println("LinkedHashSet : " + lTime3);
    	System.out.println("[Array]       : " + lTime4);
    	

    	/*
    	try {
            breakString("str", 0, 12, NBreakStringOption.FirstWhitespace, NBreakStringOption.LastWhitespace);
        }
        catch(Exception e) {
            System.out.println("ERROR : " + e.getMessage());
        }*/
    	/*
        try {
            ArrayList al = parameterize("stoptm  \"task manager\" name [this is another one too] {this is test}", ("\"\"[]").toCharArray());
            for ( int i = 0; i < al.size(); i++ )
                System.out.println("PARAM " + (i+1) + " : '" + (String)al.get(i) + "'");
        }
        catch(Exception e) {
            System.out.println("ERROR : " + e.getMessage());
        }
        */
    }
    /**
     * @param strParamList  list of parameters to be broken. Ex: execute tmstats "This is one parameter"
     * @param achGroupChars pairs of start/end chars. Ex: " and ", [ and ], / and \. Array must have non-odd number of params, one for start char another for end.
     **/
    public static ArrayList<String> parameterize(
                                        String  strParamList,
                                        char[]  achGroupChars) throws EException
    {
        ArrayList<String>   al          = new ArrayList<String>();
        int                 nStartIndex = 0;
        int                 nEndIndex   = 0;
        char                ch          = ' ';

        if ( achGroupChars.length != 0 && (Math.round(achGroupChars.length/2)) * 2 != achGroupChars.length )
            throw new EException("Number of group character parameters must be non-odd");

        if ( nullOrBlank(strParamList) )
            return al;


        while (nEndIndex + 1 < strParamList.length()) {
            ch = strParamList.charAt(nStartIndex);
            for ( int i = 0; i < achGroupChars.length; i = i + 2 ) {
                if ( ch == achGroupChars[i]) {
                    nEndIndex = strParamList.indexOf(achGroupChars[i + 1], nStartIndex + 1) + 1;
                    break;
                }
            }
            if ( nEndIndex <= nStartIndex ) {
                nEndIndex = strParamList.indexOf(' ', nStartIndex);
                if ( nEndIndex == -1 )
                    nEndIndex = strParamList.length();
            }
            al.add(strParamList.substring(nStartIndex, nEndIndex));
            if ( nEndIndex < strParamList.length() && strParamList.charAt(nEndIndex) == ' ')
                nEndIndex++;
            nStartIndex = nEndIndex;
        }
        return al;
    }

    
/**
     * @see com.jedi.base.util.CStringUtil.breakString(CStringBuffer, int, int, int)
     *
     **/
    public static void breakString	   ( String     			str,
                                  	     List<String>			lDestination,
                                         int        			nMinLineLength,
                                         int        			nMaxLineLength,
                                         NBreakStringOption... 	nOptions )
    throws     EException
    {
        breakString((str == null ? null : new CStringBuffer(str)), lDestination, nMinLineLength, nMaxLineLength, nOptions);
    }

    /**
     * Breaks string based on:<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;1. Min and max line length<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;2. Delimiters specified in <b>nOptions</b><br>
     * &nbsp;&nbsp;&nbsp;&nbsp;3. Combination of 1 and 2<br><br>
     * Following characters are concidered to be whitespaces in this method:<br>
     * <b>32 (Space), 9 (Tab), 12 (New form feed)</b><br>
     * Following characters are concidered to be newline characters in this method:<br>
     * <b>13 (Carriage return), 10 (New line feed)</b><br>
     *
     * @param buf - String buffer to be broken
     * @param nMinLineLength - Minimum line length required
     * @param nMaxLineLength - Maximum line length allowed
     * @param nOptions - Options of breaking string, as follows: <br>
     * &nbsp;&nbsp;&nbsp;&nbsp;FIRST_WHITESPACE and FIRST_NEWLINE - High priority delimiters<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;LAST_WHITESPACE  and LAST_NEWLINE  - Low priority delimiters (should be used only in conjunction with high priority delimiter options and will be utilized only if high priority delimiters not found to prevent breaking string in the middle of the word)<br>
     * &nbsp;&nbsp;&nbsp;&nbsp;DELETE_NEWLINE, RIGHT_TRIM_INLINE, LEFT_TRIM_INLINE - Additional options for string management
     *
     * @author Taras Klinchik
     * @throws EException exception when parameters have incorrect values or internal error occurred
     * @return List with strings broken into lines as separate elements of the list
     **/
    public static void breakString(		 CStringBuffer  		buf,
                                         List<String>			lDestination,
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


    public static String pad(String str, int nLength, boolean bLeftJustified) {
        return pad(str,nLength,bLeftJustified,' ');
    }

	public static String pad(String str, int nLength, boolean bLeftJustified, char cPadChar) {
        if ( str == null )
            str = "";

        if ( bLeftJustified ) {
            for ( int i = str.length(); i < nLength; i++ )
                str += cPadChar;
        }
        else {
            for ( int i = str.length(); i < nLength; i++ )
                str = cPadChar + str;
        }
        return str;
    }

    public static String[] split(String str, char separator) {
        if ( str == null )
            return new String[0];

        StringTokenizer st = new StringTokenizer(str, String.valueOf(separator));
        String[] arr = new String[st.countTokens()];

        for ( int i = 0; st.hasMoreTokens(); ++i ) {
            arr[i] = st.nextToken();
        }
        return arr;
    }


    /*
	 * Input:SELECT actor.actor_id, actor.actor_type_id B,
	 * actor.actor_status_id C, actor.NAME, actor.interface_id, actor.company_id D,
	 * FROM actor
	 * 
	 * Output:actor_id,B,C,NAME,interface_id,D 
	 */
	@SuppressWarnings("unchecked")
	public static String[] split(String srcStr,String token, int fromIndex, int toIndex) {
		String targetString = srcStr.substring(fromIndex, toIndex);
		targetString = targetString.replaceAll("(\\s+)"+token,token);
		// Compile the regex.
		String regex = "(\\w+)("+token+")";
		Pattern pattern = Pattern.compile(regex);
		// Create the 'target' string we wish to interrogate.
		// Get a Matcher based on the target string.
		Matcher matcher = pattern.matcher(targetString);
		// Find all the matches.
		List tokens = new ArrayList<String>();
		while (matcher.find()) {
			
			tokens.add(matcher.group().replace(token,""));
		}

		return (String[])tokens.toArray(new String[0]);
	}
    
    
    public static String readBetween(CStringBuffer str, char start, char end, int fromIndex) {
        if ( str == null )
            return null;
        fromIndex = start == 0 ? fromIndex : str.indexOf(start, fromIndex);
        if ( fromIndex < 0 )
            return null;

        if ( start > 0 )
            ++fromIndex;

        int endPos = end == 0 ? str.length() : str.indexOf(end, fromIndex);

        if ( endPos < 0 )
            return null;

        return str.substring(fromIndex, endPos);
    }

    public static String readBetween(CStringBuffer str, String start, String end, int fromIndex) {
        fromIndex = start == null ? fromIndex : str.indexOf(start, fromIndex);
        if ( fromIndex < 0 )
            return null;

        if ( start != null )
            fromIndex += start.length();

        int endPos = end == null ? str.length() : str.indexOf(end, fromIndex);

        if ( endPos < 0 )
            return null;

        return str.substring(fromIndex, endPos);
    }

    public static String readBetween(String str, char start, char end, int fromIndex) {
        if ( str == null )
            return null;
        fromIndex = start == 0 ? fromIndex : str.indexOf(start, fromIndex);
        if ( fromIndex < 0 )
            return null;

        if ( start > 0 )
            ++fromIndex;

        int endPos = end == 0 ? str.length() : str.indexOf(end, fromIndex);

        if ( endPos < 0 )
            return null;

        return str.substring(fromIndex, endPos);
    }

    public static String readBetween(String str, String start, String end, int fromIndex) {
        fromIndex = start == null ? fromIndex : str.indexOf(start, fromIndex);
        if ( fromIndex < 0 )
            return null;

        if ( start != null )
            fromIndex += start.length();

        int endPos = end == null ? str.length() : str.indexOf(end, fromIndex);

        if ( endPos < 0 )
            return null;

        return str.substring(fromIndex, endPos);
    }

    public static int readBetween(String str, String start, String end, int fromIndex, CStringBuffer bufOut)
    {
        fromIndex = start == null ? fromIndex : str.indexOf(start, fromIndex);
        if ( fromIndex < 0 )
            return -1;

        if ( start != null )
            fromIndex += start.length();

        int endPos = end == null ? str.length() : str.indexOf(end, fromIndex);

        if ( endPos < 0 )
            return -1;

        bufOut.append(str.substring(fromIndex, endPos));

        return fromIndex;
    }

    public static String setEmptyIfNull( String str ) {
        if ( str == null || str.length() == 0 )
            return "";
        return str;
    }

    /**
     * Checks if string is null or empty then returns the other string otherwise returns it
     * @author Taras Klinchik
     **/
    public static String setIfNullOrEmpty(String strCheck, String strResult ) {
        if ( strCheck == null || strCheck.length() == 0 )
            return strResult;
        return strCheck;
    }

    public static String setEmptyIfNull( Object obj ) {
        String str = "";

        if ( obj != null )
            str = (String)obj;
        return str;
    }

    // integers
    public static String setNullIfZero( int nValue ) {
        if ( nValue == 0 )
            return null;
        return String.valueOf(nValue);
    }

    // doubles
    public static String setNullIfZero( double dValue ) {
        if ( dValue == 0 )
            return null;

        return String.valueOf(dValue);
    }

    // Strings
    public static String setNullIfEmpty( String str ) {
        if ( str == null || str.length() == 0 )
            return null;

        return str;
    }

    /**
    * @author Taras Klinchik
    * @param str is a string that will be checked on numeric value
    * @return TRUE if str contains only numeric values, otherwise FALSE
    */
    public static boolean isNumeric(String str) {
        if ( str == null || str.length() == 0 )
            return false;

        for ( int i = 0; i < str.length(); i++ )
            if ( !Character.isDigit(str.charAt(i)) )
                return false;

        return true;
    }

    private static boolean isNumeric(char ch) {
        return Character.isDigit(ch);
    }

    /**
      * @author Taras Klinchik
      * @param str is a string
      * @param str1 is a string that needs to be replaced within str with str2
      * @param str2 is a string that will replace str1
      * @return String str with replaced str1 with str2
      */

    public static String replace(String str, String str1, String str2) {
        if ( str == null )
            return null;

        if ( str1 == null )
            return str;

        String str3 = str2 != null ? str2 : "";
        CStringBuffer buf = new CStringBuffer();
        int i = str1.length();
        int j = 0;
        for ( int k = 0; (k = str.indexOf(str1, j)) != -1; ) {
            buf.append(str.substring(j, k)).append(str2);
            j = k + i;
        }

        buf.append(str.substring(j, str.length()));
        return buf.toString();
    }

    /**
      * @author Taras Klinchik
      * @param obj - Object, which is instance of String
      * @return TRUE if obj is null or if obj is instance of String and is blank, otherwise FALSE
      */
    public static boolean nullOrBlank(Object obj) {
        return obj == null || (obj instanceof String) && ((String)obj).trim().length() == 0;
    }

    public static String generateRandomString(int nLength) {
        CStringBuffer buf = new CStringBuffer(nLength);

        for ( int i = 0; i < nLength; i++ )
            buf.append(achAlpha[generateRandomNumber(0, 51)]);

        return buf.toString();
    }

    public static int generateRandomNumber(int nLow, int nHigh) {
        int n = nHigh - nLow + 1;
        int i = rand.nextInt() % n;
        if ( i < 0 )
            i = -i;
        return nLow + i;
    }

    /**
     * Method converts string to bytes.
     * String should be in format D..D[F]
     * D - any digit.
     * F: GB:Gigabyte, MB:Megabyte, KB:Kilobyte, B: Byte
     *
     * @param val
     *
     * @return
     * @example "12MB" 12 Megabytes
     * "1024" or "1024B" 1024 Bytes (1 KB)
     */
    public static long parseSize(String val)
    {
        try
        {
            if ( val == null || val.length() == 0 )
                throw new Error("Can not parse NULL value");

            val = val.trim();
            if ( val.length() == 0 )
                throw new Error("Can not parse empty value");

            int i = 0;
            for( i = 0; i < val.length(); ++i )
            {
                char c = val.charAt(i);
                if ( !Character.isDigit(c) ) {
                	break;
                }
            }
            // Only allow 2 letters from the first non-digit char
            if ( i == 0 || i < val.length() - 2 )
                throw new Error("Letters allowed only at the LAST 2 positions of the string after numeric value.");
            // Parse numeric part of the expression
            long result = Long.parseLong(val.substring(0, i));
            long multiplier = 1;
        	String unit = val.substring(i);
        	if (!nullOrBlank(unit)) {
        		NSizeUnit resolved = NSizeUnit.resolve(unit);
        		multiplier = resolved.getSize();
        	}
            return result * multiplier;
        }
        catch( Throwable e )
        {
            throw new Error("Can not convert '" + val + "' to bytes. " + e.getMessage());
        }
    }
    /**
     * Method converts string to millisecons.
     * String should be in format D..D[F]
     * D - any digit.
     * F: D:days, H:hours, M:minutes, S: seconds
     *    L or none: milliseconds
     * NOTE: Formats can not be mixed !!! (ex: 12H3M)
     *
     * @param val
     *
     * @return
     * @example "12M" 12 minutes
     * "1000" or "1000L" 1000 milliseconds ( 1 sec )
     * "3H" 3 hours
     */
    public static long parseInterval(String val)
    {
        try
        {
            if ( val == null || val.length() == 0 )
                throw new Error("Can not parse NULL value");

            val = val.trim();
            if ( val.length() == 0 )
                throw new Error("Can not parse empty value");

            char c;
            long multiplier = 1, result = 0;
            for( int i = 0; i < val.length(); ++i )
            {
                c = val.charAt(i);
                if ( Character.isDigit(c) )
                    continue;

                // If Non Digit character is not the last one - error
                if ( i == 0 || i < val.length() - 1 )
                    throw new Error("Letters allowed only at the LAST position of the string after numeric value.");

                // Parse numeric part of the expression
                result = Long.parseLong(val.substring(0, i));
                switch ( c )
                {
                    case 'D': multiplier = 86400000L; break;
                    case 'H': multiplier = 3600000L;  break;
                    case 'M': multiplier = 60000L;    break;
                    case 'S': multiplier = 1000L;     break;
                    case 'L': multiplier = 1L;        break;
                    default:
                        throw new Error("Only days(D), hours(H), minutes(M), seconds(S), milliseconds(L) are allowed at the end of the string.");
                }
            }
            return result * multiplier;
        }
        catch( Throwable e )
        {
            throw new Error("Can not convert '" + val + "' to milliseconds. " + e.getMessage());
        }
    }
    
    /**
     * Method converts string to seconds
     * String should be in format D..D[F]
     * D - any digit.
     * F: D:days, H:hours, M:minutes, S: seconds
     *    L or none: milliseconds
     * NOTE: Formats can not be mixed !!! (ex: 12H3M)
     *
     * @param val
     *
     * @return
     * @example "12M" 12 minutes
     * "1000" or "1000L" 1000 milliseconds ( 1 sec )
     * "3H" 3 hours
     */
    public static int parseSeconds(String val)
    {
        try
        {
            if ( val == null || val.length() == 0 )
                throw new Error("parseSeconds failed, can not parse NULL value");

            val = val.trim();
            if ( val.length() == 0 )
                throw new Error("parseSeconds failed, can not parse empty value");

            char c;
            int multiplier = 1, result = 0;
            for( int i = 0; i < val.length(); ++i )
            {
                c = val.charAt(i);
                if ( Character.isDigit(c) )
                    continue;

                // If Non Digit character is not the last one - error
                if ( i == 0 || i < val.length() - 1 )
                    throw new Error("Letters allowed only at the LAST position of the string after numeric value.");

                // Parse numeric part of the expression
                result = Integer.parseInt(val.substring(0, i));
                switch ( c )
                {
                    case 'D': multiplier = 86400; break;
                    case 'H': multiplier = 3600;  break;
                    case 'M': multiplier = 60;    break;
                    case 'S': multiplier = 1;     break;
                    case 'L': multiplier = 1/1000; break;    
                    
                    default:
                        throw new Error("Only days(D), hours(H), minutes(M), seconds(S), milliseconds(L) are allowed at the end of the string.");
                }
            }
            return result * multiplier;
        }
        catch( Throwable e )
        {
            throw new Error("Can not convert '" + val + "' to seconds. " + e.getMessage());
        }
    }


    public static boolean validateChars(String s, char[] validChars)
    {
        for (int i = 0; i < s.length(); i++) {
            if (!in(s.charAt(i), validChars))
                return false;
        }
        return true;
    }

    public static boolean in(String s, String[] as)
    {
        for (int i = 0; i < as.length; i++) {
            if (as[i].equals(s))
                return true;
        }
        return false;
    }

    public static boolean in(int n, int[] an)
    {
        for (int i = 0; i < an.length; i++) {
            if (an[i] == n)
                return true;
        }
        return false;
    }

    public static boolean in(boolean b, boolean[] ab)
    {
        for (int i = 0; i < ab.length; i++) {
            if (ab[i] == b)
                return true;
        }
        return false;
    }

    public static boolean in(long l, long[] al)
    {
        for (int i = 0; i < al.length; i++) {
            if (al[i] == l)
                return true;
        }
        return false;
    }

    public static boolean in(char c, char[] ac)
    {
        for (int i = 0; i < ac.length; i++) {
            if (ac[i] == c)
                return true;
        }
        return false;
    }


    public static String findReplace(String s, String sFind, String sReplace)
    {
        if ( (nullOrBlank(s)) || (nullOrBlank(sFind)) || (nullOrBlank(sReplace)) )
            return s;

        StringBuffer    b           = new StringBuffer(s.length() + 16);
        int             nFindLen    = sFind.length();
        int             p           = 0;
        int             n           = 0;
        while ((n = s.indexOf(sFind, p)) != -1) {
            b.append(s.substring(p, n)).append(sReplace);
            p = n + nFindLen;
        }
        b.append(s.substring(p));

        return b.toString();
    }

    public static String[] explode(String str, char cDelim)
    {
        String[] astr = new String[countOccurrences(str, cDelim) + 1];
        int n = 0, p = 0, count = 0;
        while ((n = str.indexOf(cDelim, p)) != -1) {
            astr[count++] = str.substring(p, n);
            p = n + 1;
        }
        astr[count] = str.substring(p);
        return astr;
    }
	/**
     * Counts occurences of cDelim in str
     * @param str String to search in
     * @param cDelim Character to search for
	 * 
     * @return int Number of occurrences of cDelim in str
	 */
    public static int countOccurrences(String str, char cDelim)
    {
        int n = 0, p = 0, count = 0;
        while ((n = str.indexOf(cDelim, p)) != -1) {
            count++;
            p = n + 1;
        }
        return count;
    }
	/**
     * Counts occurences of s2 in s1
     * @param s1 String to search in
     * @param s2 Stirng to search for
	 * 
     * @return int Number of occurrences of s2 in s1
	 */
    public static int countOccurrences(String s1, String s2)
    {
        int nCount = 0, n = 0;
        while ((n = s1.indexOf(s2, n) + 1) != 0)
            nCount++;
        return nCount;
    }
    
    /**
     * This method will return comma separated String with all to objects' toString() method
     * @param args objects
     * @return comma separated
	 * @author Sudheer
     */
    public static String commaSeparatedString(Object...args) {
        String str = "";
        if(args != null) {
            for (Object object : args) {
				str += ( object != null ? object.toString(): "" ) + ","; 
            }
        }
        if(str.endsWith(",")) {
            str = str.substring(0,str.length()-1);
        }
        return str;
    }

	/**
     * Formats time span. Example: 1 hour 32 minutes 2 seconds
	 * @param lTimeSpan
     * @param bShort Either to use short or full words for day,
     *               hour, minute...
	 * 
	 * @return String
	 */
	public static String formatTimeSpan(long lTimeSpan, boolean bShort)
	{
		String  str         = "";

        if ( lTimeSpan >= 1000 * 60 * 60 * 24 ) {// 24 hours/1 Day
            str   += (int)Math.floor(lTimeSpan/(1000 * 60 * 60 * 24)) + (bShort ? "days" : " days ");
            lTimeSpan -= Math.floor(lTimeSpan/(1000 * 60 * 60 * 24)) * (1000 * 60 * 60 * 24);
        }
        if ( lTimeSpan >= 1000 * 60 * 60 ) {// 1 hour
            str   += (int)Math.floor(lTimeSpan/(1000 * 60 * 60)) + (bShort ? "hr." : " hours ");
            lTimeSpan -= Math.floor(lTimeSpan/(1000 * 60 * 60)) * (1000 * 60 * 60);
        }

        if ( lTimeSpan >= 1000 * 60 ) {// 1 minute
            str   += (int)Math.floor(lTimeSpan/(1000 * 60)) + (bShort ? "min." : " minutes ");
            lTimeSpan -= Math.floor(lTimeSpan/(1000 * 60)) * (1000 * 60);
        }

        if ( lTimeSpan >= 1000 ) { // 1 second
            str += (int)Math.floor(lTimeSpan/(1000)) + (bShort ? "sec." : " seconds ");
            lTimeSpan -= Math.floor(lTimeSpan/(1000)) * (1000);
        }
        str += (int)lTimeSpan + (bShort ? "ms." : " milliseconds");

		return str;
	}
    
    /**
     * It extracts the trailing string literals of a string containing alpha numeric characters
     * <pre>
     * examples:
     * 10M - 'M' will be returned
     * 10MIN -  'MIN' will be returned
     * A10MON - 'MON' will be returned
     * </pre>
     * @param str input string in the format [[NUMERICS][ALPHABETICS]]
     * @return string literals
     */
    public static String extractString(String str) {
        if(str == null) return null;
        CStringBuffer sb = new CStringBuffer(str.length());
        char[] ch = str.toCharArray();
        for (int i = ch.length -1 ; i >= 0; i--) {
            if(Character.isLetter(ch[i]) || ch[i] == ' ') {
                sb.append(ch[i]);
            } else if(Character.isWhitespace(ch[i])) {
                continue;
            } else {
                break;
            }
        }        
        if(sb.length() > 0) {
            return sb.reverse().toString();
        } else {
            return null;
        }
    }

    /**
     * Return first numeric digits. if the string does not start with 
     * numeric, then it will return -1
     * <pre>
     * Examples:
     * 10M - 10 will be returned
     * 1M234 - 1  will be returned
     * M235 -  -1  will be returned
     * 1000 - 1000  will be returned
     * </pre>
     * 
     * @param interval
     * @return
     */
    public static int extractNumeric(String interval) {

        if(interval == null) return -1;
        
        CStringBuffer sb = new CStringBuffer(interval.length());
        char[] ch = interval.toCharArray();
        for (int i = 0; i < ch.length; i++) {
            if(Character.isDigit(ch[i])) {
                sb.append(ch[i]);
            } else {
                break;
            }
        }
        if(sb.length()>0) {
            return Integer.valueOf(sb.toString());
        } else {
            return -1;
        }
    }

	private static String formatSizeHelper(double dValue, double dUnit, String strUnit)
	{
		int nMajor = (int)Math.floor(dValue/dUnit);
		dValue -= nMajor * dUnit;
		int nMinor = (int)(dValue / (dUnit/1000));
		return String.valueOf(nMajor) + (nMinor == 0 ? "" : "." + String.valueOf(nMinor).substring(0, 1)) + strUnit;
	}
	
	/**
     * Formats size in bytes into the following output:
     * 5.3Mb
     * 540kb
     * 320Gb
     * 1.3Tb
	 * @param lSize
	 * 
	 * @return String
	 */
	public static String formatSize(long lSize)
	{
		if( lSize >= SIZE_EXA )
			throw new RuntimeException("Unable to format size " + lSize + ". Exa is the maximum supported size");
		if( lSize > SIZE_PETA )
			return formatSizeHelper(lSize, SIZE_PETA, "Pb");
		if( lSize > SIZE_TERA )
			return formatSizeHelper(lSize, SIZE_TERA, "Tb");
		if( lSize > SIZE_GIGA )
			return formatSizeHelper(lSize, SIZE_GIGA, "Gb");
		if( lSize > SIZE_MEGA )
			return formatSizeHelper(lSize, SIZE_MEGA, "Mb");
		if( lSize > SIZE_KILO )
			return formatSizeHelper(lSize, SIZE_KILO, "Kb");
		return String.valueOf(lSize) + "b";
	}

	public static String unEscape(String str, char cEscapeChar) {
		if (str.indexOf(cEscapeChar) == -1)
			return str;
		else {
			CStringBuffer buf = new CStringBuffer(str.length() - 1);
			int n = str.indexOf(cEscapeChar);
			buf.append(str.substring(0, n));
			do {
                if (n == str.length())
					break;

				int nTmp = n + 2;
				if (nTmp > str.length())
					n = -1;
				else {
					n = str.indexOf(cEscapeChar, nTmp);
					if (n == -1)
						buf.append(str.substring(nTmp - 1));
					else
						buf.append(str.substring(nTmp - 1, n));
				}
			} 
			while (n != -1);

			return buf.toString();
		}
	}

    
    private static Random rand = new Random();
    private static final char[] achAlpha = {'A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q','R','S','T','U','V','W','X','Y','Z',
        'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z'};
}
