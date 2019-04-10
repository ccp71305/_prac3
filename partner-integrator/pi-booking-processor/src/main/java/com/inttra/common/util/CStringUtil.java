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
   }
