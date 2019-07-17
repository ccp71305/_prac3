package com.inttra.mercury.sifeed.builder;

public class CSIFeedUtil {
	
	/**
	 * The method returns the sub string containing first n character.
	 *
	 * @param source the source string
	 * @param n the number of characters from first position 
	 * @return the string
	 */
	public static String subString(String source,int n){
    	String target = null;
    	if(source != null){
    		target = source.substring(0, Math.min(n, source.length()));
    	}
    	return target;

    }

}
