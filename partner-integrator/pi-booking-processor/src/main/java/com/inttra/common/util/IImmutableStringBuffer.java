package com.inttra.common.util;

public interface IImmutableStringBuffer
{
	public Object clone();
	/**
	 * Returns the length (character count) of this string buffer.
	 *
	 * @return  the length of the sequence of characters currently
	 *          represented by this string buffer.
	 */
	public abstract int length();

	/**
	 * Returns the current capacity of the String buffer. The capacity
	 * is the amount of storage available for newly inserted
	 * characters; beyond which an allocation will occur.
	 *
	 * @return  the current capacity of this string buffer.
	 */
	public abstract int capacity();

	/**
	 * The specified character of the sequence currently represented by
	 * the string buffer, as indicated by the <code>index</code> argument,
	 * is returned. The first character of a string buffer is at index
	 * <code>0</code>, the next at index <code>1</code>, and so on, for
	 * array indexing.
	 * <p>
	 * The index argument must be greater than or equal to
	 * <code>0</code>, and less than the length of this string buffer.
	 *
	 * @param      index   the index of the desired character.
	 * @return     the character at the specified index of this string buffer.
	 * @exception  IndexOutOfBoundsException  if <code>index</code> is
	 *             negative or greater than or equal to <code>length()</code>.
	 * @see        com.jedi.base.util.CStringBuffer#length()
	 */
	public abstract char charAt(int index);

	public abstract byte byteAt(int index);

	/**
	 * Characters are copied from this string buffer into the
	 * destination character array <code>dst</code>. The first character to
	 * be copied is at index <code>srcBegin</code>; the last character to
	 * be copied is at index <code>srcEnd-1</code>. The total number of
	 * characters to be copied is <code>srcEnd-srcBegin</code>. The
	 * characters are copied into the subarray of <code>dst</code> starting
	 * at index <code>dstBegin</code> and ending at index:
	 * <p><blockquote><pre>
	 * dstbegin + (srcEnd-srcBegin) - 1
	 * </pre></blockquote>
	 *
	 * @param      srcBegin   start copying at this offset in the string buffer.
	 * @param      srcEnd     stop copying at this offset in the string buffer.
	 * @param      dst        the array to copy the data into.
	 * @param      dstBegin   offset into <code>dst</code>.
	 * @exception  NullPointerException if <code>dst</code> is
	 *             <code>null</code>.
	 * @exception  IndexOutOfBoundsException  if any of the following is true:
	 *             <ul>
	 *             <li><code>srcBegin</code> is negative
	 *             <li><code>dstBegin</code> is negative
	 *             <li>the <code>srcBegin</code> argument is greater than
	 *             the <code>srcEnd</code> argument.
	 *             <li><code>srcEnd</code> is greater than
	 *             <code>this.length()</code>, the current length of this
	 *             string buffer.
	 *             <li><code>dstBegin+srcEnd-srcBegin</code> is greater than
	 *             <code>dst.length</code>
	 *             </ul>
	 */
	public abstract void getChars(int srcBegin, int srcEnd, char dst[],
                                  int dstBegin);

	/**
	 * Returns a new <code>String</code> that contains a subsequence of
	 * characters currently contained in this <code>CStringBuffer</code>.The
	 * substring begins at the specified index and extends to the end of the
	 * <code>CStringBuffer</code>.
	 *
	 * @param      start    The beginning index, inclusive.
	 * @return     The new string.
	 * @exception  StringIndexOutOfBoundsException  if <code>start</code> is
	 *             less than zero, or greater than the length of this
	 *             <code>CStringBuffer</code>.
	 * @since      1.2
	 */
	public abstract String substring(int start);

	/**
	 * Returns a new <code>String</code> that contains a subsequence of
	 * characters currently contained in this <code>CStringBuffer</code>. The
	 * substring begins at the specified <code>start</code> and
	 * extends to the character at index <code>end - 1</code>. An
	 * exception is thrown if
	 *
	 * @param      start    The beginning index, inclusive.
	 * @param      end      The ending index, exclusive.
	 * @return     The new string.
	 * @exception  StringIndexOutOfBoundsException  if <code>start</code>
	 *             or <code>end</code> are negative or greater than
	 *         <code>length()</code>, or <code>start</code> is
	 *         greater than <code>end</code>.
	 * @since      1.2
	 */
	public abstract String substring(int start, int end);

	/**
	 * Converts to a string representing the data in this string buffer.
	 * A new <code>String</code> object is allocated and initialized to
	 * contain the character sequence currently represented by this
	 * string buffer. This <code>String</code> is then returned. Subsequent
	 * changes to the string buffer do not affect the contents of the
	 * <code>String</code>.
	 * <p>
	 * Implementation advice: This method can be coded so as to create a new
	 * <code>String</code> object without allocating new memory to hold a
	 * copy of the character sequence. Instead, the string can share the
	 * memory used by the string buffer. Any subsequent operation that alters
	 * the content or capacity of the string buffer must then make a copy of
	 * the internal buffer at that time. This strategy is effective for
	 * reducing the amount of memory allocated by a string concatenation
	 * operation when it is implemented using a string buffer.
	 *
	 * @return  a string representation of the string buffer.
	 */
	public abstract String toString();

	// Additional methods
	/**
	 * Returns the index within this string of the first occurrence of the
	 * specified character. If a character with value <code>ch</code> occurs
	 * in the character sequence represented by this <code>String</code>
	 * object, then the index of the first such occurrence is returned --
	 * that is, the smallest value <i>k</i> such that:
	 * <blockquote><pre>
	 * this.charAt(<i>k</i>) == ch
	 * </pre></blockquote>
	 * is <code>true</code>. If no such character occurs in this string,
	 * then <code>-1</code> is returned.
	 *
	 * @param   ch   a character.
	 * @return  the index of the first occurrence of the character in the
	 *          character sequence represented by this object, or
	 *          <code>-1</code> if the character does not occur.
	 */
	public abstract int indexOf(int ch);

	/**
	 * Returns the index within this string of the first occurrence of the
	 * specified character, starting the search at the specified index.
	 * <p>
	 * If a character with value <code>ch</code> occurs in the character
	 * sequence represented by this <code>String</code> object at an index
	 * no smaller than <code>fromIndex</code>, then the index of the first
	 * such occurrence is returned--that is, the smallest value <i>k</i>
	 * such that:
	 * <blockquote><pre>
	 * (this.charAt(<i>k</i>) == ch) && (<i>k</i> &gt;= fromIndex)
	 * </pre></blockquote>
	 * is true. If no such character occurs in this string at or after
	 * position <code>fromIndex</code>, then <code>-1</code> is returned.
	 * <p>
	 * There is no restriction on the value of <code>fromIndex</code>. If it
	 * is negative, it has the same effect as if it were zero: this entire
	 * string may be searched. If it is greater than the length of this
	 * string, it has the same effect as if it were equal to the length of
	 * this string: <code>-1</code> is returned.
	 *
	 * @param   ch          a character.
	 * @param   fromIndex   the index to start the search from.
	 * @return  the index of the first occurrence of the character in the
	 *          character sequence represented by this object that is greater
	 *          than or equal to <code>fromIndex</code>, or <code>-1</code>
	 *          if the character does not occur.
	 */
	public abstract int indexOf(int ch, int fromIndex);

	/**
	 *
	 * @author Taras Klinchik
	 **/
	public abstract int indexOf(int ch, int fromIndex, int endIndex);

	public abstract int countOf(int ch);

	/**
	 * Returns number of character occurences in a buffer
	 **/
	public abstract int countOf(int ch, int fromIndex, int endIndex);

	/**
	 * Searches for the first index of one of the characters in char array
	 * @author Taras Klinchik
	 **/
	public abstract int indexOf(char[] ach, int fromIndex);

	/**
	 * Searches for the first occurrence of one of the strings in
	 * string array
	 * @author Taras Klinchik
	 **/
	public abstract int indexOf(String[] astr);

	/**
	 * Searches for the first occurrence of one of the strings in
	 * string array
	 * @author Taras Klinchik
	 **/
	public abstract int indexOf(String[] astr, int fromIndex);

	/**
	 * Searches for the first occurrence of one of the strings in
	 * string array
	 * @author Taras Klinchik
	 **/
	public abstract int indexOf(String[] astr, int fromIndex, int endIndex);

	/**
	 * Searches and counts occurences of strings
	 * @return 0 if no occurences found or number of occurrences
	 * @author Taras Klinchik
	 **/
	public abstract int countOf(String[] astr, int fromIndex);

	/**
	 * Searches and counts occurences of strings
	 * @return 0 if no occurences found or number of occurrences
	 * @author Taras Klinchik
	 **/
	public abstract int countOf(String[] astr);

	/**
	 * Searches and counts occurences of strings
	 * @return 0 if no occurences found or number of occurrences
	 * @author Taras Klinchik
	 **/
	public abstract int countOf(String str, int fromIndex);

	/**
	 * Searches and counts occurences of strings
	 * @return 0 if no occurences found or number of occurrences
	 * @author Taras Klinchik
	 **/
	public abstract int countOf(String str);

	/**
	 * Searches and counts occurences of strings
	 * @return 0 if no occurences found or number of occurrences
	 * @author Taras Klinchik
	 **/
	public abstract int countOf(String str, int fromIndex, int endIndex);

	/**
	 * Searches and counts occurences of strings
	 * @return 0 if no occurences found or number of occurrences
	 * @author Taras Klinchik
	 **/
	public abstract int countOf(String[] astr, int fromIndex, int endIndex);

	/**
	 * Searches for the first index of one of the characters in char array
	 * @author Taras Klinchik
	 **/
	public abstract int indexOf(char[] ach, int fromIndex, int endIndex);

	public abstract int indexOf(String str, int fromIndex);

	public abstract int indexOf(String str, int fromIndex, int endIndex);

	public abstract int indexOf(String str);

	/**
	 * Returns the index within this string of the rightmost occurrence
	 * of the specified substring.  The rightmost empty string "" is
	 * considered to occur at the index value <code>this.length()</code>.
	 * The returned index is the largest value <i>k</i> such that
	 * <blockquote><pre>
	 * this.startsWith(str, k)
	 * </pre></blockquote>
	 * is true.
	 *
	 * @param   str   the substring to search for.
	 * @return  if the string argument occurs one or more times as a substring
	 *          within this object, then the index of the first character of
	 *          the last such substring is returned. If it does not occur as
	 *          a substring, <code>-1</code> is returned.
	 * @exception NullPointerException  if <code>str</code> is
	 *          <code>null</code>.
	 */
	public abstract int lastIndexOf(String str);

	/**
	 * Returns the index within this string of the last occurrence of the
	 * specified substring, searching backward starting at the specified index.
	 * The integer returned is the largest value <i>k</i> such that:
	 * <blockquote><pre>
	 *     k &lt;= Math.min(fromIndex, str.length()) && this.startsWith(str, k)
	 * </pre></blockquote>
	 * If no such value of <i>k</i> exists, then -1 is returned.
	 *
	 * @param   str         the substring to search for.
	 * @param   fromIndex   the index to start the search from.
	 * @return  the index within this string of the last occurrence of the
	 *          specified substring.
	 * @exception NullPointerException if <code>str</code> is
	 *          <code>null</code>.
	 */
	public abstract int lastIndexOf(String str, int fromIndex);

	public abstract int lastIndexOf(int ch);

	public abstract int lastIndexOf(int ch, int fromIndex);

	/**
	 * Reverse search for a character within a range
	 * @author Taras Klinchik
	 **/
	public abstract int lastIndexOf(int ch, int fromIndex, int toIndex);

	/**
	 * Reverse search for one of the characters within a range
	 * @author Taras Klinchik
	 **/
	public abstract int lastIndexOf(char[] ach, int fromIndex, int toIndex);

	/**
	 * Reverse search for one of the characters
	 * @author Taras Klinchik
	 **/
	public abstract int lastIndexOf(char[] ach, int fromIndex);

	/**
	 * Returns string between start and end params.
	 *
	 * @author Steve Berkuta
	 */
	public abstract String readBetween(String start, String end, int fromIndex);

	/**
	 * Returns string between start and end params.
	 *
	 * @author Steve Berkuta
	 */
	public abstract String readBetween(char start, char end, int fromIndex);

	public abstract int indexOfNth(String pattern, int index, int occurence);

	public abstract int indexOfNth(char ch, int fromIndex, int endIndex, int occurence);

	/**
	 * Tests if two string regions are equal.
	 * <p>
	 * A substring of this <tt>String</tt> object is compared to a substring
	 * of the argument other. The result is true if these substrings
	 * represent identical character sequences. The substring of this
	 * <tt>String</tt> object to be compared begins at index <tt>toffset</tt>
	 * and has length <tt>len</tt>. The substring of other to be compared
	 * begins at index <tt>ooffset</tt> and has length <tt>len</tt>. The
	 * result is <tt>false</tt> if and only if at least one of the following
	 * is true:
	 * <ul><li><tt>toffset</tt> is negative.
	 * <li><tt>ooffset</tt> is negative.
	 * <li><tt>toffset+len</tt> is greater than the length of this
	 * <tt>String</tt> object.
	 * <li><tt>ooffset+len</tt> is greater than the length of the other
	 * argument.
	 * <li>There is some nonnegative integer <i>k</i> less than <tt>len</tt>
	 * such that:
	 * <tt>this.charAt(toffset+<i>k</i>)&nbsp;!=&nbsp;other.charAt(ooffset+<i>k</i>)</tt>
	 * </ul>
	 *
	 * @param   toffset   the starting offset of the subregion in this string.
	 * @param   other     the string argument.
	 * @param   ooffset   the starting offset of the subregion in the string
	 *                    argument.
	 * @param   len       the number of characters to compare.
	 * @return  <code>true</code> if the specified subregion of this string
	 *          exactly matches the specified subregion of the string argument;
	 *          <code>false</code> otherwise.
	 */
	public abstract boolean regionMatches(int toffset, String other,
                                          int ooffset, int len);

	/**
	 * Tests if two string regions are equal.
	 * <p>
	 * A substring of this <tt>String</tt> object is compared to a substring
	 * of the argument <tt>other</tt>. The result is <tt>true</tt> if these
	 * substrings represent character sequences that are the same, ignoring
	 * case if and only if <tt>ignoreCase</tt> is true. The substring of
	 * this <tt>String</tt> object to be compared begins at index
	 * <tt>toffset</tt> and has length <tt>len</tt>. The substring of
	 * <tt>other</tt> to be compared begins at index <tt>ooffset</tt> and
	 * has length <tt>len</tt>. The result is <tt>false</tt> if and only if
	 * at least one of the following is true:
	 * <ul><li><tt>toffset</tt> is negative.
	 * <li><tt>ooffset</tt> is negative.
	 * <li><tt>toffset+len</tt> is greater than the length of this
	 * <tt>String</tt> object.
	 * <li><tt>ooffset+len</tt> is greater than the length of the other
	 * argument.
	 * <li><tt>ignoreCase</tt> is <tt>false</tt> and there is some nonnegative
	 * integer <i>k</i> less than <tt>len</tt> such that:
	 * <blockquote><pre>
	 * this.charAt(toffset+k) != other.charAt(ooffset+k)
	 * </pre></blockquote>
	 * <li><tt>ignoreCase</tt> is <tt>true</tt> and there is some nonnegative
	 * integer <i>k</i> less than <tt>len</tt> such that:
	 * <blockquote><pre>
	 * Character.toLowerCase(this.charAt(toffset+k)) !=
	 Character.toLowerCase(other.charAt(ooffset+k))
	 * </pre></blockquote>
	 * and:
	 * <blockquote><pre>
	 * Character.toUpperCase(this.charAt(toffset+k)) !=
	 *         Character.toUpperCase(other.charAt(ooffset+k))
	 * </pre></blockquote>
	 * </ul>
	 *
	 * @param   ignoreCase   if <code>true</code>, ignore case when comparing
	 *                       characters.
	 * @param   toffset      the starting offset of the subregion in this
	 *                       string.
	 * @param   other        the string argument.
	 * @param   ooffset      the starting offset of the subregion in the string
	 *                       argument.
	 * @param   len          the number of characters to compare.
	 * @return  <code>true</code> if the specified subregion of this string
	 *          matches the specified subregion of the string argument;
	 *          <code>false</code> otherwise. Whether the matching is exact
	 *          or case insensitive depends on the <code>ignoreCase</code>
	 *          argument.
	 */
	public abstract boolean regionMatches(boolean ignoreCase, int toffset,
                                          String other, int ooffset, int len);

}