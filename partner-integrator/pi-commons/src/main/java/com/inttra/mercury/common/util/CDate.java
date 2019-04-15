package com.inttra.mercury.common.util;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Java Date class wrapper, adds additional format functionality.
 * @author Taras Klinchik
 * @version 1.0
 */

public class CDate extends Date implements java.io.Serializable
{
    /**
	 * 
	 */
	private static final long serialVersionUID = 7893752314862092100L;
	private int m_nYear;
    private int m_nMonth;
    private int m_nDay;
    private int m_nHour;
    private int m_nMinute;
    private int m_nSecond;

    private CTimeZone         m_inputTZ;
    private CTimeZone         m_outputTZ;
    private GregorianCalendar m_calendar;

  /** The format is dd-MMM-yyyy hh:mm:ss a ( 28-JAN-2002 2:43:44 PM )
    * @see java.text.SimpleDateFormat
    */
    public static final String FORMAT_DATE_TIME_SECONDS = "dd-MMM-yyyy hh:mm:ss a";

    public static final int DAY_MILLIS = 86400000;
    
    /**
     * Default constructor creates new instance of the Date object
     * based on locale for output

     */

    public CDate()
    {
       this(null,null);
    }

    /**
     * Default constructor creates new instance of the Date object
     * based on locale for output
     * @param p_inputTZ in this constructor is a CTimeZone of local computer where class is being executed
     * @param p_outputTZ is a CTimeZone for output data, GMT if null
     * @author Taras Klinchik
     */

    public CDate(CTimeZone p_inputTZ, CTimeZone p_outputTZ)
    {
        super();
        setTimeZones(p_inputTZ, p_outputTZ);
        this.setTime( this.getTime()
                     -(long) m_inputTZ.getOffset()
                     -(long) m_inputTZ.getDSTOffset(this.getTime())
                     +(long) m_outputTZ.getOffset());
        this.setTime( this.getTime()
                     +(long) m_outputTZ.getDSTOffset(this.getTime()));

        initialize();
    }

    /**
     * Constructor creates new instance of the Date object
     * from long type of date
     * based on locale for input and output
     * @param p_lDate is a date in long
     * @param p_inputTZ is a CTimeZone for date specified in p_lDate param, GMT if null
     * @param p_outputTZ is a CTimeZone for output data, GMT if null
     * @author Taras Klinchik
     */

    public CDate(long p_lDate, CTimeZone p_inputTZ, CTimeZone p_outputTZ)
    {
        super();
        setTimeZones(p_inputTZ, p_outputTZ);
        this.setTime( p_lDate
                     -(long) m_inputTZ.getOffset()
                     -(long) m_inputTZ.getDSTOffset(p_lDate)
                     +(long) m_outputTZ.getOffset());
        this.setTime( this.getTime()
                     +(long) m_outputTZ.getDSTOffset(this.getTime()));
        initialize();
    }

    /**
     * Constructs object from a date based on it's locale.
     * @param p_date is a date as java.util.Date
     * @param p_inputTZ is a CTimeZone for date specified in p_lDate param, GMT if null
     * @param p_outputTZ is a CTimeZone for output data, GMT if null
     * @author Taras Klinchik
     */

    public CDate(Date p_date, CTimeZone p_inputTZ, CTimeZone p_outputTZ)
    {
        super();
        Calendar cal = Calendar.getInstance();
        cal.setTime(p_date);
        setTimeZones(p_inputTZ, p_outputTZ);
        this.setTime( p_date.getTime()
                     -(long) m_inputTZ.getOffset()
                     -(long) m_inputTZ.getDSTOffset(p_date.getTime())
                     +(long) m_outputTZ.getOffset());
        this.setTime( this.getTime()
                     +(long) m_outputTZ.getDSTOffset(this.getTime()));
        initialize();
    }

    /**
     * Constructs object from string date, given format and it's locale.
     * @param p_strDate is a string date
     * @param p_strFormat is a date specified format such as MM/dd/yy, dd-MMM-yyyy hh:mm:ss, etc.
     * @param p_inputTZ is a CTimeZone for date specified in p_lDate param, GMT if null
     * @param p_outputTZ is a CTimeZone for output data, GMT if null
     * @author Taras Klinchik
     */

    public CDate( String p_strDate, String p_strFormat, CTimeZone p_inputTZ, CTimeZone p_outputTZ ) throws ParseException
    {
        super();
        Date                l_date  = null;
        SimpleDateFormat    l_df    = null;

        setTimeZones(p_inputTZ, p_outputTZ);
        l_df          = new SimpleDateFormat(p_strFormat);
        l_date        = l_df.parse(p_strDate);

        this.setTime( l_date.getTime()
                     -(long) m_inputTZ.getOffset()
                     -(long) m_inputTZ.getDSTOffset(l_date.getTime())
                     +(long) m_outputTZ.getOffset());
        this.setTime( this.getTime()
                     +(long) m_outputTZ.getDSTOffset(this.getTime()));

        initialize();

    }

    /**
     * Constructs object from year, month and date given as integers.
     * @param p_nYear is a 4 digit number for year
     * @param p_nMonth is a 0-11 month number in a year
     * @param p_nDate is a 0-30 day of the month
     * @param p_nHour is a hour of the day ( Please note that it's value from 0 to 23 )
     * @param p_nMinute is a minutes of hour
     * @param p_nSecond is a seconds of a minute
     * @param p_inputTZ is a CTimeZone for date specified in p_lDate param, GMT if null
     * @param p_outputTZ is a CTimeZone for output data, GMT if null
     * @author Taras Klinchik
     */


    public CDate( int       p_nYear,
                  int       p_nMonth,
                  int       p_nDate,
                  int       p_nHour,
                  int       p_nMinute,
                  int       p_nSecond,
                  CTimeZone p_inputTZ,
                  CTimeZone p_outputTZ )
    {
        super();

        setTimeZones(p_inputTZ, p_outputTZ);
        long l_lDate = ((new GregorianCalendar(p_nYear, p_nMonth, p_nDate, p_nHour, p_nMinute, p_nSecond)).getTime()).getTime();
        this.setTime( l_lDate
                     -(long) m_inputTZ.getOffset()
                     -(long) m_inputTZ.getDSTOffset(l_lDate)
                     +(long) m_outputTZ.getOffset());
        this.setTime( this.getTime()
                     +(long) m_outputTZ.getDSTOffset(this.getTime()));
        initialize();
    }

    /**
     * Initialize object.
     */
    private void initialize()
    {
        m_calendar = new GregorianCalendar();
        m_calendar.setTime(this);

        m_nYear     = m_calendar.get(Calendar.YEAR);
        m_nMonth    = m_calendar.get(Calendar.MONTH);
        m_nDay      = m_calendar.get(Calendar.DAY_OF_MONTH);
        m_nHour     = m_calendar.get(Calendar.HOUR_OF_DAY);
        m_nMinute   = m_calendar.get(Calendar.MINUTE);
        m_nSecond   = m_calendar.get(Calendar.SECOND);
    }

    /**
     * Initialize input and output time zones if they are null
     */
    private void setTimeZones(CTimeZone p_inputTZ, CTimeZone p_outputTZ)
    {
        if ( p_inputTZ == null )
            m_inputTZ = new CTimeZone(0);
        else
            m_inputTZ = p_inputTZ;

        if ( p_outputTZ == null )
            m_outputTZ = new CTimeZone(0);
        else
            m_outputTZ= p_outputTZ;
    }

  /**
    * Converts a current date and time to a new time zone's date and time
    * @author Taras Klinchik
    * @param p_outputTZ new time zone that this date will be changed to
    */
    public void setOutputTimeZone(CTimeZone p_outputTZ)
    {
        setTimeZones(m_outputTZ, p_outputTZ);
        this.setTime( this.getTime()
                     -(long) m_inputTZ.getOffset()
                     -(long) m_inputTZ.getDSTOffset(this.getTime())
                     +(long) m_outputTZ.getOffset());
        this.setTime( this.getTime()
                     +(long) m_outputTZ.getDSTOffset(this.getTime()));
        initialize();
    }

    /**
     * Returns month number as integer
     * @return Month of the year 0-11 value
     * @deprecated
     */
    public int getMonth()
    {
        return m_nMonth;
    }
    
    public CTimeZone getOutputTimeZone() {
    	return m_outputTZ;
    }
    
    public CTimeZone getInputTimeZone() {
    	return m_inputTZ;
    }

    /**
     * Returns day number as integer.
     * @return  Day of the month 0-30
     */
    public int getDayOfMonth()
    {
        return m_nDay;
    }

    /**
     * Returns hour of the day as an integer
     * @return Hour of the day
     */
    public int getHourOfDay()
    {
        return m_nHour;
    }

    /**
     * Returns hour of the morning or afternoon ( 0 - 11 format )
     * @return Hour of the morning or afternoon (depends on getAmPm() method)
     */
    public int getHour()
    {
        return m_calendar.get(Calendar.HOUR);
    }

    /**
     * Returns true if time is between 0:00:00am and 11:59:59, otherwise false
     * @return TRUE if AM, FALSE if PM
     */
    public boolean isAMTime()
    {
        return m_calendar.get(Calendar.AM_PM) == Calendar.AM ? true : false;
    }

    /**
     * Returns minutes of the hour as an integer
     * @return Minutes of the hour
     */
    public int getMinute()
    {
        return m_nMinute;
    }

    /**
     * Returns seconds of the minute as an integer
     * @return Seconds of the minute
     */
    public int getSecond()
    {
        return m_nSecond;
    }

    /**
     * Returns year as integer.
     * @return Year as a four digit number
     * @deprecated
     */
    public int getYear()
    {
        return m_nYear;
    }

    /**
     * Static method returns max days in month passed in where months begin from 0
     * @return Maximum number of days for a specific month
     */

    public static int getMaxDaysInMonth( int p_nMonth )
    {
        if ( (p_nMonth == 0) || (p_nMonth == 2) || (p_nMonth == 4) || (p_nMonth == 6) || (p_nMonth == 7) || (p_nMonth == 9) || (p_nMonth == 11) )
            return 31;
        else if ( (p_nMonth == 3) || (p_nMonth == 5) || (p_nMonth == 8) || (p_nMonth == 10) )
            return 30;
        else if ( p_nMonth == 1 )
            return 29;
        else
            return -1;
    }

    /**
     * Non-static method returns max days in month of date object is set to,
     * with leap year figured in where months begin from 0...
     * @return Maximum number of days in the month of the current date object
     */
    public int getMaxDaysInMonth()
    {
        if ( (m_nMonth == 0) || (m_nMonth == 2) || (m_nMonth == 4) || (m_nMonth == 6) || (m_nMonth == 7) || (m_nMonth == 9) || (m_nMonth == 11) )
            return 31;
        else if ( (m_nMonth == 3) || (m_nMonth == 5) || (m_nMonth == 8) || (m_nMonth == 10) )
            return 30;
        else if ( m_nMonth == 1 ) {
            if ( m_nYear % 4 == 0 )
                return 29;
            else
                return 28;
        }
        else
            return -1;
    }

    /**
     * Returns four digit year as string
     * @return Year in four digits format
     */

    public String getFourDigitYear()
    {
        return String.valueOf(m_nYear);
    }

    /**
     * Returns two digits year as string
     * @return Two digits year
     */
    public String getTwoDigitYear()
    {
        return(String.valueOf(m_nYear)).substring(2);
    }

    /**
     * Returns two digits date as string
     * @return Two digit day in the month
     */
    public String getTwoDigitDate()
    {
        DecimalFormat twoDigit = new DecimalFormat("00");
        return twoDigit.format(m_nDay);
    }

    /**
     * Returns two digits month as a string
     * @return Two digits month
     */
    public String getTwoDigitMonth()
    {
        DecimalFormat twoDigit = new DecimalFormat("00");
        return twoDigit.format( m_nMonth + 1 );
    }

    public boolean hasTime()
    {
        if ( m_nHour == 0 && m_nMinute == 0 && m_nSecond == 0 )
            return false;
        return true;
    }

    /**
     * Returns date in a string format. Format "MM/dd/yyyy".
     * @return Date as with a default date format
     */

    public String toString()
    {
        String str = format(FORMAT_DATE_TIME_SECONDS);
        return str;
    }

    /**
     * Formats date to format specified
     * @param l_strFormat The format that date needs to be converted to
     * @return Formated date as a string by format specified
     * @exception ParseException if errors occur during parsing of format and date
     * @see java.text.SimpleDateFormat
     */

    public String format(String l_strFormat)
    {
        if ( l_strFormat == null )
            return null;
        SimpleDateFormat l_dtFormat = new SimpleDateFormat(l_strFormat);

        return l_dtFormat.format(this);
    }

    public int dayDifference(CDate dt)
    {
        return (int)Math.floor(Math.abs(dt.getTime() - getTime()) / DAY_MILLIS);
    }

    public static void main ( String[] astr )
    {
        try {
            CTimeZone input = new CTimeZone(-5 * 60 * 60 * 1000,
                                            CTimeZone.MONTH_OCTOBER,
                                            CTimeZone.WEEK_IN_MONTH_FIRST,
                                            CTimeZone.DAY_SUNDAY,
                                            CTimeZone.MONTH_APRIL,
                                            CTimeZone.WEEK_IN_MONTH_LAST,
                                            CTimeZone.DAY_SUNDAY,
                                            2);

            CTimeZone output = new CTimeZone(2 * 60 * 60 * 1000,
                                            CTimeZone.MONTH_OCTOBER,
                                            CTimeZone.WEEK_IN_MONTH_FIRST,
                                            CTimeZone.DAY_SUNDAY,
                                            CTimeZone.MONTH_APRIL,
                                            CTimeZone.WEEK_IN_MONTH_LAST,
                                            CTimeZone.DAY_SUNDAY,
                                            1);
            CTimeZone output3 = new CTimeZone(3 * 60 * 60 * 1000,
                                            CTimeZone.MONTH_DECEMBER,
                                            CTimeZone.WEEK_IN_MONTH_LAST,
                                            CTimeZone.DAY_THURSDAY,
                                            CTimeZone.MONTH_APRIL,
                                            CTimeZone.WEEK_IN_MONTH_LAST,
                                            CTimeZone.DAY_SUNDAY,
                                            18);
            CDate date = new CDate(input, output);
            System.out.println("DATE : " + date.format(CDate.FORMAT_DATE_TIME_SECONDS));
            date.setOutputTimeZone(output3);
            System.out.println("DATE : " + date.format(CDate.FORMAT_DATE_TIME_SECONDS));
        }
        catch(Exception e) {
            System.out.println("Exception : " + e.getMessage());
        }
    }
}