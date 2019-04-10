package com.inttra.common.util;

import java.util.Date;
import java.util.GregorianCalendar;

import com.inttra.common.ENotFound;

public final class CTimeZone extends Object implements java.io.Serializable
{
    // Time offset from GMT in milliseconds
    private int m_nOffset;

    //The month in which this rule occurs (0-based).
    private int m_nStartMonth;
    private int m_nEndMonth;

    //The week in the month (1-based).
    private int m_nStartWeekOfMonth;
    private int m_nEndWeekOfMonth;

    //The day of the week
    private int m_nStartDayOfWeek;
    private int m_nEndDayOfWeek;

    private int m_nTime;

    private final int m_nDSTOffset = -1 * 60 * 60 * 1000; // 1 hour


    // Set of constants which will be used
    public static final int MONTH_JANUARY   = GregorianCalendar.JANUARY;
    public static final int MONTH_FEBRUARY  = GregorianCalendar.FEBRUARY;
    public static final int MONTH_MARCH     = GregorianCalendar.MARCH;
    public static final int MONTH_APRIL     = GregorianCalendar.APRIL;
    public static final int MONTH_MAY       = GregorianCalendar.MAY;
    public static final int MONTH_JUNE      = GregorianCalendar.JUNE;
    public static final int MONTH_JULY      = GregorianCalendar.JULY;
    public static final int MONTH_AUGUST    = GregorianCalendar.AUGUST;
    public static final int MONTH_SEPTEMBER = GregorianCalendar.SEPTEMBER;
    public static final int MONTH_OCTOBER   = GregorianCalendar.OCTOBER;
    public static final int MONTH_NOVEMBER  = GregorianCalendar.NOVEMBER;
    public static final int MONTH_DECEMBER  = GregorianCalendar.DECEMBER;

    public static final int DAY_SUNDAY      = GregorianCalendar.SUNDAY;
    public static final int DAY_MONDAY      = GregorianCalendar.MONDAY;
    public static final int DAY_TUESDAY     = GregorianCalendar.SUNDAY;
    public static final int DAY_WEDNESDAY   = GregorianCalendar.WEDNESDAY;
    public static final int DAY_THURSDAY    = GregorianCalendar.THURSDAY;
    public static final int DAY_FRIDAY      = GregorianCalendar.FRIDAY;
    public static final int DAY_SATURDAY    = GregorianCalendar.SATURDAY;

    public static final int WEEK_IN_MONTH_LAST  = -1;
    public static final int WEEK_IN_MONTH_FIRST = 1;
    public static final int WEEK_IN_MONTH_SECOND= 2;
    public static final int WEEK_IN_MONTH_THIRD = 3;

    public static final int TIMEZONE_GMT = 0;
    
    public static CTimeZone getDefault()
    {
    	return new CTimeZone(TIMEZONE_GMT);
    }


    /**
     * Constructs the object CTimeZone with specified offset from GMT,
     * only if time zone does not have day light savings, otherwise use another constructor
     * @param p_nOffset             Offset from GMT in milliseconds
     */
    public CTimeZone(int p_nOffset)
    {
        super();
        m_Initialize();
        m_nOffset = p_nOffset;
    }

    /**
     * Constructs the object CTimeZone with specified offset from GMT
     * @param p_nOffset             Offset from GMT in milliseconds
     * @param p_nStartMonth         Start month of Day Light Savings, 0 based ( JANUARY, FEBRUARY - use constants )
     * @param p_nStartWeekOfMonth   Start week of month of Day Light Savings ( FIRST, SECOND, THIRD, LAST - use constants )
     * @param p_nStartDayOfWeek     Start day of week ( SUNDAY, MONDAY, etc - use constants )
     * @param p_nEndMonth           End month of Day Light Savings
     * @param p_nEndWeekOfMonth     End week of month of Day Light Savings
     * @param p_nEndDayOfWeek       End day of week
     * @param p_nTime               Time of the day in hours ( Note: The time should be in hours - from 0 to 23 )
     */
    public CTimeZone(int p_nOffset,
                     int p_nStartMonth,
                     int p_nStartWeekOfMonth,
                     int p_nStartDayOfWeek,
                     int p_nEndMonth,
                     int p_nEndWeekOfMonth,
                     int p_nEndDayOfWeek,
                     int p_nTime)
    {
        super();
        m_Initialize();
        m_nOffset           = p_nOffset;
        m_nStartMonth       = p_nStartMonth;
        m_nStartWeekOfMonth = p_nStartWeekOfMonth;
        m_nStartDayOfWeek   = p_nStartDayOfWeek;
        m_nEndMonth         = p_nEndMonth;
        m_nEndWeekOfMonth   = p_nEndWeekOfMonth;
        m_nEndDayOfWeek     = p_nEndDayOfWeek;
        m_nTime             = p_nTime;
    }

   /**
     * Private method that initializes private variables of this class
    */
    private void m_Initialize()
    {
        m_nOffset           = 0;
        m_nStartMonth       = 0;
        m_nStartWeekOfMonth = 0;
        m_nStartDayOfWeek   = 0;
        m_nEndMonth         = 0;
        m_nEndWeekOfMonth   = 0;
        m_nEndDayOfWeek     = 0;
        m_nTime             = 0;
    }

  /**
    * Gets instance of time zone based on predefined constants in this class, such as GMT time zone
    * @param p_nTimeZoneId is one of the constants that is defined in this class for time zone
    * @return new created time zone
    * @throws ENotFound exception if passed time zone id is not defined in constants of this class
    * @author Taras Klinchik
    */
    public static CTimeZone getInstance( int p_nTimeZoneId ) throws ENotFound
    {
        /*
        CTimeZone tz = null;

        switch ( p_nTimeZoneId ) {
        case TIMEZONE_GMT:ENotFound
            tz = new CTimeZone(0);
            break;
        default:
            throw new ENotFound("No time zone found in constants for time zone id " + p_nTimeZoneId);
        }
        return tz;
        */
        return null; //JPV
    }


   /**
     * Checks if this time zone is using daylight saving time
     * @return Either this time zone using day light saving
     */
    public boolean useDaylightTime()
    {
        return (m_nStartMonth       != 0 &&
                m_nStartWeekOfMonth != 0 &&
                m_nStartDayOfWeek   != 0 &&
                m_nEndMonth         != 0 &&
                m_nEndWeekOfMonth   != 0 &&
                m_nEndDayOfWeek     != 0 ) ? true : false;
    }

  /**
    * Returns offset in milliseconds for this time zone from GMT
    * @return Offset in milliseconds for this time zone from GMT
    */
    public int getOffset()
    {
        return m_nOffset;
    }


  /**
    * Returns Daylight Savings Time offset in milliseconds for this time zone from GMT
    * @param p_lDate GMT date
    * @return DTS offset in milliseconds
    */
    public int getDSTOffset(long p_lDate)
    {
        if ( !useDaylightTime() )
            return 0;

        GregorianCalendar calendar = new GregorianCalendar();
        GregorianCalendar startDST = new GregorianCalendar();
        GregorianCalendar endDST   = new GregorianCalendar();

        startDST.clear();
        endDST.clear();

        calendar.setTime(new Date(p_lDate));

        startDST.set(GregorianCalendar.YEAR,                 calendar.get(GregorianCalendar.YEAR));
        startDST.set(GregorianCalendar.MONTH,                m_nStartMonth);
        startDST.set(GregorianCalendar.DAY_OF_WEEK,          m_nStartDayOfWeek);
        startDST.set(GregorianCalendar.HOUR,                 m_nTime);
        startDST.set(GregorianCalendar.MINUTE,               0);
        startDST.set(GregorianCalendar.SECOND,               1);
        startDST.set(GregorianCalendar.DAY_OF_WEEK_IN_MONTH, m_nStartWeekOfMonth);

        endDST.set(GregorianCalendar.YEAR,                   calendar.get(GregorianCalendar.YEAR));
        endDST.set(GregorianCalendar.MONTH,                  m_nEndMonth);
        endDST.set(GregorianCalendar.DAY_OF_WEEK,            m_nEndDayOfWeek);
        endDST.set(GregorianCalendar.HOUR,                   1);
        endDST.set(GregorianCalendar.MINUTE,                 0);
        endDST.set(GregorianCalendar.SECOND,                 1);
        endDST.set(GregorianCalendar.DAY_OF_WEEK_IN_MONTH,   m_nEndWeekOfMonth);

        // This checks if current date is before END OF DAYLIGHT SAVINGS |OR| AFTER START OF DAYLIGHT SAVINGS
        // because they both have the same value of year in this case
        if ( calendar.before(endDST) || calendar.after(startDST) ) {
            return m_nDSTOffset;
        }
        return 0;
    }

    public static void main (String[] astr)
    {
        try {
            CTimeZone input = new CTimeZone(-5 * 60 * 60 * 1000,
                                            CTimeZone.MONTH_OCTOBER,
                                            CTimeZone.WEEK_IN_MONTH_LAST,
                                            CTimeZone.DAY_SUNDAY,
                                            CTimeZone.MONTH_APRIL,
                                            CTimeZone.WEEK_IN_MONTH_FIRST,
                                            CTimeZone.DAY_SUNDAY,
                                            2);

            CTimeZone output = new CTimeZone(2 * 60 * 60 * 1000,
                                            CTimeZone.MONTH_OCTOBER,
                                            CTimeZone.WEEK_IN_MONTH_FIRST,
                                            CTimeZone.DAY_MONDAY,
                                            CTimeZone.MONTH_APRIL,
                                            CTimeZone.WEEK_IN_MONTH_FIRST,
                                            CTimeZone.DAY_SUNDAY,
                                            1);

            CDate date = new CDate("02 Oct 2001 16", "dd MMM yyyy HH", input, output);

            System.out.println(date.toString());
        }
        catch(Exception e) {
            System.out.println("Exception occurred : " + e.getMessage());
        }
    }
}
