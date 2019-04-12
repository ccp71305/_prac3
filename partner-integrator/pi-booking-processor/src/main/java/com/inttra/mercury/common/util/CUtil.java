package com.inttra.mercury.common.util;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;

public final class CUtil {

    private static final String EMAIL_ALLOWED_SYMBOLS   = "_-@.";
    private static final String EMAIL_DISALLOWED_SYMBOLS= ",;";



    public static String getStackTrace(Throwable e) {
        String strMessage = null;
        try {
            ByteArrayOutputStream   baos        = new ByteArrayOutputStream();
            PrintWriter             pw          = new PrintWriter(baos);
            e.printStackTrace(pw);
            pw.flush();
            strMessage = new String(baos.toByteArray());
            pw.close();
        }
        catch ( Exception e2 ) {
            strMessage = "Error occurred while getting stack trace.";
        }
        return strMessage;
    }

    public static String getErrorMessage(Throwable e) {
        if ( e.getMessage() == null )
            return getStackTrace(e);
        else
            return e.getMessage();
    }

    /*
     * Modify to use getContextClassLoader().loadClass() instead of Class.forName()
     * as the way the loaded class is cached by Class.forName() may be causing 
     * problems with hot deployment in JBoss.
     * 
     * Ref: https://issues.jboss.org/browse/JBJMX-61
     */
	public static Class<?> getClass(String strClass) throws ClassNotFoundException
    {
		Class<?> cls = null;
		
        try {
			cls = Thread.currentThread().getContextClassLoader().loadClass(strClass);
		} catch (Exception e) {
			//e.printStackTrace();
			cls = Class.forName(strClass);
		}
        
        
        return cls;
    }


    public static boolean isEmailValid( String str ) {
        int nAtIndex    = 0;
        int nDotIndex   = 0;

        if ( str == null ) return false;
        //Minimum size for address is six (a@b.cd)
        if ( str.length() < 6 ) return false;
        //Cannot have consecutive dots
        if(str.indexOf("..") != -1)return false;
        //Cannot contain spaces
        if(str.indexOf(" ") != -1)return false;
        //Must be one "@" character with at least 1 character preceeding it
        if ( (nAtIndex = str.indexOf('@')) < 1 ) return false;
        //May not have more than one "@" character
        if ( str.indexOf('@', nAtIndex + 1) != -1 ) return false;
        //Must be "." after "@" with at least one character between
        if ( (nDotIndex = str.indexOf('.', nAtIndex + 2)) == -1 ) return false;
        //Must be at least 2 characters after last "."
        if ( (str.substring(str.lastIndexOf('.') + 1)).length() < 2 ) return false;

        //All characters in address must be alphanumeric or allowed symbol
        for ( int i = 0; i < str.length(); i++ ) {
            if ( !Character.isLetter(str.charAt(i)) &&
                 !Character.isDigit(str.charAt(i)) &&
                 EMAIL_ALLOWED_SYMBOLS.indexOf(str.charAt(i)) == -1 )
                return false;
            if ( EMAIL_DISALLOWED_SYMBOLS.indexOf(str.charAt(i)) != -1 )
                return false;
        }
        return true;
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

    public static boolean in(String s, String[] as)
    {
        for (int i = 0; i < as.length; i++) {
            if (as[i].equals(s))
                return true;
        }
        return false;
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

    public static boolean inheritsBaseClass(Class clsClass, Class clsBase)
    {
        if ( clsClass == null )
            return false;
        if ( clsClass.equals(clsBase) )
            return true;
        if ( clsClass.getSuperclass() == null )
            return false;
        else
            return inheritsBaseClass(clsClass.getSuperclass(), clsBase);
    }

    public static boolean implementsInterface(Class clsClass, Class clsInterface)
    {
        if ( clsClass == null )
            return false;
        Class[] intfs = clsClass.getInterfaces();
        for ( Class intf : intfs ) {
            if ( intf.equals(clsInterface) )
                return true;
        }
        return implementsInterface(clsClass.getSuperclass(), clsInterface);
    }


}
