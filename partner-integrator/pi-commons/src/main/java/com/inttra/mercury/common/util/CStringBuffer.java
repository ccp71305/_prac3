package com.inttra.mercury.common.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.CharBuffer;

public final class CStringBuffer implements java.io.Serializable, IBuffer {

    /**
     * use serialVersionUID from JDK 1.0.2 for interoperability
     */
    static final long serialVersionUID = 3388685877147921107L;
    /**
     * init length
     */
    int _initLength;
    /**
     * The value is used for character storage.
     *
     * @serial
     */
    private char value[];
    /**
     * The count is the number of characters in the buffer.
     *
     * @serial
     */
    private int count;
    /**
     * A flag indicating whether the buffer is shared
     *
     * @serial
     */
    private boolean shared;
    /**
     * Capacity expansion factor, between 1.1 and 2.0
     * (inclusive).
     */
    private double m_dExpandFactor = 2.0;

    /**
     * Constructs a string buffer with no characters in it and an
     * initial capacity of 16 characters.
     */
    public CStringBuffer() {
        this(16);
    }

    /**
     * Constructs a string buffer with no characters in it and an
     * initial capacity of 16 characters.
     *
     * @param      expandFactor    number between 0.1 and 1.0
     *                              (inclusive), for expanding the
     *                              buffer.
     * @exception NegativeArraySizeException  if the <code>length</code>
     *               argument is less than <code>0</code>.
     */
    /* TK: It is dangerous to have this constructor since there's another one with int parameter only
    public CStringBuffer(double expandFactor) {
		this(16);
		setExpandFactor(expandFactor);		
	}*/

    /**
     * Constructs a string buffer with no characters in it and an
     * initial capacity specified by the <code>length</code> argument.
     *
     * @param length the initial capacity.
     * @throws NegativeArraySizeException if the <code>length</code>
     *                                    argument is less than <code>0</code>.
     */
    public CStringBuffer(int length) {
        value = new char[length];
        shared = false;
        _initLength = length;
    }

    /**
     * Constructs a string buffer with no characters in it and an
     * initial capacity specified by the <code>length</code> argument.
     *
     * @param length       the initial capacity.
     * @param expandFactor number between 0.1 and 1.0
     *                     (inclusive), for expanding the
     *                     buffer.
     * @throws NegativeArraySizeException if the <code>length</code>
     *                                    argument is less than <code>0</code>.
     */
    public CStringBuffer(int length, double expandFactor) {
        this(length);
        setExpandFactor(expandFactor);
    }

    /**
     * Constructs a string buffer so that it represents the same
     * sequence of characters as the string argument; in other
     * words, the initial contents of the string buffer is a copy of the
     * argument string. The initial capacity of the string buffer is
     * <code>16</code> plus the length of the string argument.
     *
     * @param str the initial contents of the buffer.
     */
    public CStringBuffer(String str) {
        this(str.length() + 16);
        append(str);
    }

    /**
     * Constructs a string buffer so that it represents the same
     * sequence of characters as the string argument; in other
     * words, the initial contents of the string buffer is a copy of the
     * argument string. The initial capacity of the string buffer is
     * <code>16</code> plus the length of the string argument.
     *
     * @param str          the initial contents of the buffer.
     * @param expandFactor number between 0.1 and 1.0
     *                     (inclusive), for expanding the
     *                     buffer.
     */
    public CStringBuffer(String str, double expandFactor) {
        this(str.length() + 16);
        append(str);
        setExpandFactor(expandFactor);
    }

    CStringBuffer(char[] asrc, int start, int len) {
        value = new char[len];
        append(asrc, start, len);
    }

    /**
     * Constructs a string buffer so that it represents
     * sequence of characters  of argument char array.
     * The initial capacity of the string buffer is
     * <code>16</code> plus the length of the char array argument.
     */
    public CStringBuffer(char[] newValue, int initSize) {
        this(newValue.length + initSize);
        append(newValue);
    }

    /**
     * Constructs a string buffer so that it represents
     * sequence of characters  of argument char array.
     * The initial capacity of the string buffer is
     * <code>16</code> plus the length of the char array argument.
     */
    public CStringBuffer(char[] newValue) {
        this(newValue.length);
        append(newValue);
    }

    /**
     * Code shared by String and StringBuffer to do searches. The
     * source is the character array being searched, and the target
     * is the string being searched for.
     */
    static int indexOf(char[] source, int sourceCount, char[] target, int targetCount, int fromIndex) {
        if (fromIndex >= sourceCount)
            return (targetCount == 0 ? sourceCount : -1);

        if (fromIndex < 0)
            fromIndex = 0;

        if (targetCount == 0)
            return fromIndex;

        char first = target[0];
        int i = fromIndex;
        int max = (sourceCount - targetCount);

        startSearchForFirstChar:
        while (true) {
            /* Look for first character. */
            while (i <= max && source[i] != first) {
                i++;
            }
            if (i > max)
                return -1;

			/* Found first character, now look at the rest of v2 */
            int j = i + 1;
            int end = j + targetCount - 1;
            int k = 1;
            while (j < end) {
                if (source[j++] != target[k++]) {
                    i++;
					/* Look for str's first char again. */
                    continue startSearchForFirstChar;
                }
            }
            return i;	 /* Found whole string. */
        }
    }

    /**
     * Code shared by String and StringBuffer to do searches. The
     * source is the character array being searched, and the target
     * is the string being searched for.
     */
    static int lastIndexOf(char[] source, int sourceCount, char[] target, int targetCount, int fromIndex) {
		/*
	 * Check arguments; return immediately where possible. For
	 * consistency, don't check for null str.
	 */
        int rightIndex = sourceCount - targetCount;
        if (fromIndex < 0)
            return -1;

        if (fromIndex > rightIndex)
            fromIndex = rightIndex;

		/* Empty string always matches. */
        if (targetCount == 0)
            return fromIndex;

        int strLastIndex = targetCount - 1;
        char strLastChar = target[strLastIndex];
        int min = targetCount - 1;
        int i = min + fromIndex;
        startSearchForLastChar:
        while (true) {
            while (i >= min && source[i] != strLastChar) {
                i--;
            }
            if (i < min) {
                return -1;
            }
            int j = i - 1;
            int start = j - (targetCount - 1);
            int k = strLastIndex - 1;

            while (j > start) {
                if (source[j--] != target[k--]) {
                    i--;
                    continue startSearchForLastChar;
                }
            }
            return start + 1;
        }
    }

    public static void main(String args[]) {
        try {
            //File f = new File("X:\\gen2\\test\\dev_edidata\\prospero\\inbound\\315_IFTSTA\\MAEU_315_I.151694.831158304");
            //CStringBuffer buf = CIOUtil.readInputStream(new FileInputStream(f), CCharset.CHARSET_ISO_8859_1, new CStringBuffer((int)f.length() * 2), 5012, (int)f.length());

			/*
			{
				long lStart = System.currentTimeMillis();
				int fromIndex = 0;
				int index 	  = 0;
				int count	  = 0;
				while ( index != -1 ) {
					index = buf.indexOfSmall(new String[] {
				                       "\nST",
				                       "\nGE",
				                       "\nIEA",
				                       "\nISA"
				                       },
				                 fromIndex, buf.length());
					if ( index != -1 ) {
						index += 3;
						fromIndex = index;
						count++;
					}
				}
				System.out.println("Current search:");
				System.out.println("\tCount : "  + count);
				System.out.println("\tTime  : "  + (System.currentTimeMillis() - lStart));
			}

			{
				long lStart = System.currentTimeMillis();
				int fromIndex = 0;
				int index 	  = 0;
				int count	  = 0;
				while ( index != -1 ) {
					index = buf.indexOfLarge(new String[] {
				                       "\nST",
				                       "\nGE",
				                       "\nIEA",
				                       "\nISA"
				                       },
				                 fromIndex, buf.length());
					if ( index != -1 ) {
						index += 3;
						fromIndex = index;
						count++;
					}
				}
				System.out.println("Optimized search:");
				System.out.println("\tCount : "  + count);
				System.out.println("\tTime  : "  + (System.currentTimeMillis() - lStart));
			}


			{
				long lStart = System.currentTimeMillis();
				int fromIndex = 0;
				int index 	  = 0;
				int count	  = 0;
				while ( index != -1 ) {
					index = buf.indexOf(new String[] {
				                       "\nST",
				                       "\nGE",
				                       "\nIEA",
				                       "\nISA",
				                       "\nGS"
				                       },
				                 fromIndex, buf.length());
					if ( index != -1 ) {
						index += 3;
						fromIndex = index;
						count++;
					}
				}
				System.out.println("New search:");
				System.out.println("\tCount : "  + count);
				System.out.println("\tTime  : "  + (System.currentTimeMillis() - lStart));
			}
			*/

			/*
			System.out.println(buf.indexOf(new String[] {"abc", "cde", "efg"}, 5, buf.length()));
			System.out.println(buf.indexOf(new String[] {"abC", "cde", "efg"}, 5, buf.length()));
			System.out.println(buf.indexOf(new String[] {"abC", "Cde", "efg"}, 5, buf.length()));
			*/
			/*
			String str = "TEST";
			byte[] ab = str.getBytes();
			System.out.println("Length : " + ab.length);
			ByteArrayInputStream is = new ByteArrayInputStream(ab);
			System.out.println("Before : " + buf.toString());
			//buf.replace(9, 10, is, 5);
			buf.insert(10, is, 4);
			System.out.println("After  : " + buf.toString());
			*/
        } catch (Exception e) {
            System.out.println("Error : " + e.getMessage());
        }
    }

    char[] getContent() {
        return value;
    }

    public CStringBuffer clone() {
        return new CStringBuffer(value);
    }

	/*
	public InputStream getInputStream(CCharset chr)
	{
		return getByteBuffer(new CByteBuffer(length()), chr).getInputStream();
	}
	
	public CByteBuffer getByteBuffer(CByteBuffer buf, CCharset chr)
	{
		try {
			CharsetEncoder ce = chr.getCharset().newEncoder().onMalformedInput(CodingErrorAction.REPLACE).onUnmappableCharacter(CodingErrorAction.REPLACE);
			buf.ensureCapacity((int)(length()*(double)ce.maxBytesPerChar()));
	
			ByteBuffer     bb = buf.getByteBuffer();
			CharBuffer     cb = CharBuffer.wrap(value);
			ce.reset();
			CoderResult    cr = ce.encode(cb, bb, true);
			//if (!cr.isUnderflow())	// commented out by TK on Jun 6, 06. Throws exception when should not
			//    cr.throwException();
			//cr = ce.flush(bb);
			if( !cr.isUnderflow() )
				cr.throwException();
			buf.refreshWithByteBuffer(bb, bb.position());
	
			return buf;
		}
		catch(Exception e) {
			throw new ERuntime("Exception occurred while converting encoding characters into bytes using " + chr.getCharsetName() + " characterset. " + e.getMessage());
		}
	}

	public CByteBuffer getByteBuffer(CByteBuffer buf, int startIndex , int endIndex, CCharset chr) throws Exception
	{
		CharsetEncoder ce = chr.getCharset().newEncoder().onMalformedInput(CodingErrorAction.REPLACE).onUnmappableCharacter(CodingErrorAction.REPLACE);
		buf.ensureCapacity((int)((endIndex - startIndex)*(double)ce.maxBytesPerChar()));
		ByteBuffer     bb = buf.getByteBuffer();

		CharBuffer     cb = CharBuffer.wrap(value, startIndex , endIndex - startIndex );
		ce.reset();
		CoderResult    cr = ce.encode(cb, bb, true);
		//if (!cr.isUnderflow())	// commented out by TK on Jun 6, 06. Throws exception when should not
		//    cr.throwException();
		cr = ce.flush(bb);
		if( !cr.isUnderflow() )
			cr.throwException();
		buf.refreshWithByteBuffer(bb, bb.position());

		return buf;
	}
	*/

    CharBuffer getCharBuffer() {
        return CharBuffer.wrap(value, 0, capacity());
    }

    void refreshWithCharBuffer(CharBuffer buf, int length) {
        value = buf.array();
        // TK: buf.length() is not working for whatever reason that is why length parameter is passed
        count = length;
    }

    public void setExpandFactor(double expandFactor) {
        if (expandFactor > 1.0)
            m_dExpandFactor = 2.0;
        else if (expandFactor < 0.1)
            m_dExpandFactor = 1.1;
        else
            m_dExpandFactor = expandFactor + 1;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#length()
     */
    public int length() {
        return count;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#capacity()
     */
    public int capacity() {
        return value.length;
    }

    /**
     * Copies the buffer value.  This is normally only called when shared
     * is true.
     */
    private final void copy() {
        char newValue[] = new char[value.length];
        System.arraycopy(value, 0, newValue, 0, count);
        value = newValue;
        shared = false;
    }

    /**
     * Ensures that the capacity of the buffer is at least equal to the
     * specified minimum.
     * If the current capacity of this string buffer is less than the
     * argument, then a new internal buffer is allocated with greater
     * capacity. The new capacity is the larger of:
     * <ul>
     * <li>The <code>minimumCapacity</code> argument.
     * <li>Twice the old capacity, plus <code>2</code>.
     * </ul>
     * If the <code>minimumCapacity</code> argument is nonpositive, this
     * method takes no action and simply returns.
     *
     * @param minimumCapacity the minimum desired capacity.
     */
    public void ensureCapacity(int minimumCapacity) {
        if (minimumCapacity > value.length) {
            expandCapacity(minimumCapacity, false);
        }
    }

    public void increaseCapacityBy(int additional) {
        ensureCapacity(additional + length());
    }

    /**
     * This implements the expansion semantics of ensureCapacity but is
     * unsynchronized for use internally by methods which are already
     * synchronized.
     */
    private void expandCapacity(int minimumCapacity, boolean useExpandFactor) {
        int newCapacity = minimumCapacity;
        if (useExpandFactor)
            newCapacity = (int) ((value.length + 1) * m_dExpandFactor);

        if (newCapacity < 0) {
            newCapacity = Integer.MAX_VALUE;
        } else if (minimumCapacity > newCapacity) {
            newCapacity = minimumCapacity;
        }

        char newValue[] = new char[newCapacity];
        System.arraycopy(value, 0, newValue, 0, count);
        value = newValue;
        shared = false;
    }

    /**
     * Sets the length of this String buffer.
     * This string buffer is altered to represent a new character sequence
     * whose length is specified by the argument. For every nonnegative
     * index <i>k</i> less than <code>newLength</code>, the character at
     * index <i>k</i> in the new character sequence is the same as the
     * character at index <i>k</i> in the old sequence if <i>k</i> is less
     * than the length of the old character sequence; otherwise, it is the
     * null character <code>'\u0000'</code>.
     * <p>
     * In other words, if the <code>newLength</code> argument is less than
     * the current length of the string buffer, the string buffer is
     * truncated to contain exactly the number of characters given by the
     * <code>newLength</code> argument.
     * <p>
     * If the <code>newLength</code> argument is greater than or equal
     * to the current length, sufficient null characters
     * (<code>'&#92;u0000'</code>) are appended to the string buffer so that
     * length becomes the <code>newLength</code> argument.
     * <p>
     * The <code>newLength</code> argument must be greater than or equal
     * to <code>0</code>.
     *
     * @param newLength the new length of the buffer.
     * @throws IndexOutOfBoundsException if the
     *                                   <code>newLength</code> argument is negative.
     */
    public void setLength(int newLength) {
        if (newLength < 0) {
            throw new StringIndexOutOfBoundsException(newLength);
        }

        if (newLength > value.length) {
            expandCapacity(newLength, false);
        }

        if (count < newLength) {
            if (shared) copy();
            for (; count < newLength; count++) {
                value[count] = '\0';
            }
        } else {
            count = newLength;
            if (shared) {
                if (newLength > 0) {
                    copy();
                } else {
                    // If newLength is zero, assume the CStringBuffer is being
                    // stripped for reuse; Make new buffer of default size
                    value = new char[16];
                    shared = false;
                }
            }
        }
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#charAt(int)
     */
    public char charAt(int index) {
        if ((index < 0) || (index >= count)) {
            throw new StringIndexOutOfBoundsException(index);
        }
        return value[index];
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#byteAt(int)
     */
    public byte byteAt(int index) {
        return (byte) charAt(index);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#getChars(int, int, char[], int)
     */
    public void getChars(int srcBegin, int srcEnd, char dst[], int dstBegin) {
        if (srcBegin < 0) {
            throw new StringIndexOutOfBoundsException(srcBegin);
        }
        if ((srcEnd < 0) || (srcEnd > count)) {
            throw new StringIndexOutOfBoundsException(srcEnd);
        }
        if (srcBegin > srcEnd) {
            throw new StringIndexOutOfBoundsException("srcBegin > srcEnd");
        }
        System.arraycopy(value, srcBegin, dst, dstBegin, srcEnd - srcBegin);
    }

    /**
     * The character at the specified index of this string buffer is set
     * to <code>ch</code>. The string buffer is altered to represent a new
     * character sequence that is identical to the old character sequence,
     * except that it contains the character <code>ch</code> at position
     * <code>index</code>.
     * <p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than the length of this string buffer.
     *
     * @param index the index of the character to modify.
     * @param ch    the new character.
     * @throws IndexOutOfBoundsException if <code>index</code> is
     *                                   negative or greater than or equal to <code>length()</code>.
     */
    public void setCharAt(int index, char ch) {
        if ((index < 0) || (index >= count)) {
            throw new StringIndexOutOfBoundsException(index);
        }
        if (shared) copy();
        value[index] = ch;
    }

    /**
     * Appends the string representation of the <code>Object</code>
     * argument to this string buffer.
     * <p>
     * The argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then appended to this string buffer.
     *
     * @param obj an <code>Object</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @see String#valueOf(Object)
     */
    public CStringBuffer append(Object obj) {
        return append(String.valueOf(obj));
    }

    public CStringBuffer append(CStringBuffer str) {
        if (str == null)
            str = new CStringBuffer("null");

        int len = str.length();
        int newcount = count + len;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        str.getChars(0, len, value, count);
        count = newcount;
        return this;
    }

    /**
     * Appends the string to this string buffer.
     * <p>
     * The characters of the <code>String</code> argument are appended, in
     * order, to the contents of this string buffer, increasing the
     * length of this string buffer by the length of the argument.
     * If <code>str</code> is <code>null</code>, then the four characters
     * <code>"null"</code> are appended to this string buffer.
     * <p>
     * Let <i>n</i> be the length of the old character sequence, the one
     * contained in the string buffer just prior to execution of the
     * <code>append</code> method. Then the character at index <i>k</i> in
     * the new character sequence is equal to the character at index <i>k</i>
     * in the old character sequence, if <i>k</i> is less than <i>n</i>;
     * otherwise, it is equal to the character at index <i>k-n</i> in the
     * argument <code>str</code>.
     *
     * @param str a string.
     * @return a reference to this <code>CStringBuffer</code>.
     */
    public CStringBuffer append(String str) {
        if (str == null) {
            str = String.valueOf(str);
        }

        int len = str.length();
        int newcount = count + len;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        str.getChars(0, len, value, count);
        count = newcount;
        return this;
    }

    /**
     * Appends the string representation of the <code>char</code> array
     * argument to this string buffer.
     * <p>
     * The characters of the array argument are appended, in order, to
     * the contents of this string buffer. The length of this string
     * buffer increases by the length of the argument.
     * <p>
     * The overall effect is exactly as if the argument were converted to
     * a string by the method {@link String#valueOf(char[])} and the
     * characters of that string were then {@link #append(String) appended}
     * to this <code>CStringBuffer</code> object.
     *
     * @param str the characters to be appended.
     * @return a reference to this <code>CStringBuffer</code> object.
     */
    public CStringBuffer append(char str[]) {
        int len = str.length;
        int newcount = count + len;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        System.arraycopy(str, 0, value, count, len);
        count = newcount;
        return this;
    }

    /**
     * Appends the string representation of a subarray of the
     * <code>char</code> array argument to this string buffer.
     * <p>
     * Characters of the character array <code>str</code>, starting at
     * index <code>offset</code>, are appended, in order, to the contents
     * of this string buffer. The length of this string buffer increases
     * by the value of <code>len</code>.
     * <p>
     * The overall effect is exactly as if the arguments were converted to
     * a string by the method {@link String#valueOf(char[], int, int)} and the
     * characters of that string were then {@link #append(String) appended}
     * to this <code>CStringBuffer</code> object.
     *
     * @param str    the characters to be appended.
     * @param offset the index of the first character to append.
     * @param len    the number of characters to append.
     * @return a reference to this <code>CStringBuffer</code> object.
     */
    public CStringBuffer append(char str[], int offset, int len) {
        int newcount = count + len;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        System.arraycopy(str, offset, value, count, len);
        count = newcount;
        return this;
    }

    /**
     * Appends the string representation of the <code>boolean</code>
     * argument to the string buffer.
     * <p>
     * The argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then appended to this string buffer.
     *
     * @param b a <code>boolean</code>.
     * @return a reference to this <code>CStringBuffer</code>.
     * @see String#valueOf(boolean)
     */
    public CStringBuffer append(boolean b) {
        return append(String.valueOf(b));
    }

    /**
     * Appends the string representation of the <code>char</code>
     * argument to this string buffer.
     * <p>
     * The argument is appended to the contents of this string buffer.
     * The length of this string buffer increases by <code>1</code>.
     * <p>
     * The overall effect is exactly as if the argument were converted to
     * a string by the method {@link String#valueOf(char)} and the character
     * in that string were then {@link #append(String) appended} to this
     * <code>CStringBuffer</code> object.
     *
     * @param c a <code>char</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     */
    public CStringBuffer append(char c) {
        int newcount = count + 1;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        value[count++] = c;
        return this;
    }

    /**
     * Appends the string representation of the <code>int</code>
     * argument to this string buffer.
     * <p>
     * The argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then appended to this string buffer.
     *
     * @param i an <code>int</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @see String#valueOf(int)
     */
    public CStringBuffer append(int i) {
        return append(String.valueOf(i));
    }

    /**
     * Appends the string representation of the <code>long</code>
     * argument to this string buffer.
     * <p>
     * The argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then appended to this string buffer.
     *
     * @param l a <code>long</code>.
     * @return a referenct to this <code>CStringBuffer</code> object.
     * @see String#valueOf(long)
     */
    public CStringBuffer append(long l) {
        return append(String.valueOf(l));
    }

    /**
     * Appends the string representation of the <code>float</code>
     * argument to this string buffer.
     * <p>
     * The argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then appended to this string buffer.
     *
     * @param f a <code>float</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @see String#valueOf(float)
     */
    public CStringBuffer append(float f) {
        return append(String.valueOf(f));
    }

    /**
     * Appends the string representation of the <code>double</code>
     * argument to this string buffer.
     * <p>
     * The argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then appended to this string buffer.
     *
     * @param d a <code>double</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @see String#valueOf(double)
     */
    public CStringBuffer append(double d) {
        return append(String.valueOf(d));
    }

    /**
     * Removes the characters in a substring of this <code>StringBuffer</code>.
     * The substring begins at the specified <code>start</code> and extends to
     * the character at index <code>end - 1</code> or to the end of the
     * <code>CStringBuffer</code> if no such character exists. If
     * <code>start</code> is equal to <code>end</code>, no changes are made.
     *
     * @param start The beginning index, inclusive.
     * @param end   The ending index, exclusive.
     * @return This string buffer.
     * @throws StringIndexOutOfBoundsException if <code>start</code>
     *                                         is negative, greater than <code>length()</code>, or
     *                                         greater than <code>end</code>.
     * @since 1.2
     */
    public CStringBuffer delete(int start, int end) {
        if (start < 0)
            throw new StringIndexOutOfBoundsException(start);
        if (end > count)
            end = count;
        if (start > end)
            throw new StringIndexOutOfBoundsException();

        int len = end - start;
        if (len > 0) {
            if (shared)
                copy();
            System.arraycopy(value, start + len, value, start, count - end);
            count -= len;
        }
        return this;
    }

    public void clear() {
        //for ( int i = 0; i < length(); i++ )
        //	value[i] = '\0';
        shared = false;
        count = 0;
        if (_initLength == 0)
            value = new char[16];
        else
            value = new char[_initLength];

        //delete(0, length());
    }

    /**
     * Removes the character at the specified position in this
     * <code>CStringBuffer</code> (shortening the <code>CStringBuffer</code>
     * by one character).
     *
     * @param index Index of character to remove
     * @return This string buffer.
     * @throws StringIndexOutOfBoundsException if the <code>index</code>
     *                                         is negative or greater than or equal to
     *                                         <code>length()</code>.
     * @since 1.2
     */
    public CStringBuffer deleteCharAt(int index) {
        if ((index < 0) || (index >= count))
            throw new StringIndexOutOfBoundsException();
        if (shared)
            copy();
        System.arraycopy(value, index + 1, value, index, count - index - 1);
        count--;
        return this;
    }

    /**
     * Replaces the characters between start and end positions with the characters in InputStream
     * Note, in a case IOException is thrown by InputStream the buffer will preserve the characters read from InputStream until the point of failure
     *
     * @author Taras Klinchik
     **/
    public CStringBuffer replace(int start, int end, InputStream is, int nLength) throws IOException {
        if (start < 0)
            throw new StringIndexOutOfBoundsException(start);
        if (end > count)
            end = count;
        if (start > end)
            throw new StringIndexOutOfBoundsException();

        int len = nLength;
        int newCount = count + len - (end - start);
        if (newCount > value.length)
            expandCapacity(newCount, true);
        else if (shared)
            copy();

        System.arraycopy(value, end, value, start + len, count - end);
        int nCounter = 0;
        int nChar = 0;
        try {
            while (nCounter < nLength) {
                nChar = is.read();
                if (nChar != -1)
                    value[start + (nCounter++)] = (char) nChar;
                else {
                    // Clean up buffer since number of characters available in InputStream is below nLength
                    System.arraycopy(value,
                            start + nLength,    // ABCD + E___ -> OPRS
                            value,                //
                            start + nCounter,    // ABCD + E    -> ___OPRS
                            count - end);        // OPRS
                    newCount -= (nLength - nCounter);
                    break;
                }
            }
        } catch (IOException e) {
            // ABCDKLOPRS   (replace KL with EFGH)
            // ABCD    OPRS (expanded buffer)
            // ABCDE   OPRS (read only E so far)
            // ABCDEFOPRS   (fixing buffer)
            System.arraycopy(value,
                    start + nLength,    // ABCD + E___ -> OPRS
                    value,                //
                    start + nCounter,    // ABCD + E    -> ___OPRS
                    count - end);        // OPRS
            newCount -= (nLength - nCounter);
            throw e;
        }
        count = newCount;
        return this;
    }

    /**
     * Replaces the characters in a substring of this <code>CStringBuffer</code>
     * with characters in the specified <code>String</code>. The substring
     * begins at the specified <code>start</code> and extends to the character
     * at index <code>end - 1</code> or to the end of the
     * <code>CStringBuffer</code> if no such character exists. First the
     * characters in the substring are removed and then the specified
     * <code>String</code> is inserted at <code>start</code>. (The
     * <code>CStringBuffer</code> will be lengthened to accommodate the
     * specified String if necessary.)
     *
     * @param start The beginning index, inclusive.
     * @param end   The ending index, exclusive.
     * @param str   String that will replace previous contents.
     * @return This string buffer.
     * @throws StringIndexOutOfBoundsException if <code>start</code>
     *                                         is negative, greater than <code>length()</code>, or
     *                                         greater than <code>end</code>.
     * @since 1.2
     */
    public CStringBuffer replace(int start, int end, String str) {
        if (start < 0)
            throw new StringIndexOutOfBoundsException(start);
        if (end > count)
            end = count;
        if (start > end)
            throw new StringIndexOutOfBoundsException();

        int len = str.length();
        int newCount = count + len - (end - start);
        if (newCount > value.length)
            expandCapacity(newCount, true);
        else if (shared)
            copy();

        System.arraycopy(value, end, value, start + len, count - end);
        str.getChars(0, len, value, start);
        count = newCount;
        return this;
    }

    public CStringBuffer replace(char oldChar, char newChar) {
        if (oldChar != newChar) {
            for (int i = 0; i < length(); i++) {
                if (value[i] == oldChar)
                    value[i] = newChar;
            }
        }
        return this;
    }

    public CStringBuffer replace(char oldChar, char newChar, int fromIndex, int toIndex) {
        if (oldChar == newChar) return this;
        if (fromIndex < 0)
            fromIndex = 0;
        if (fromIndex > length())
            throw new StringIndexOutOfBoundsException(fromIndex);
        if (toIndex < 0)
            throw new StringIndexOutOfBoundsException(toIndex);
        if (toIndex > length())
            toIndex = length();


        for (int i = fromIndex; i < toIndex; i++) {
            if (value[i] == oldChar)
                value[i] = newChar;
        }

        return this;
    }

    public CStringBuffer replace(String strOld, String strNew) {
        return replace(strOld, strNew, 0);
    }

    public CStringBuffer replace(String strOld, String strNew, int fromIndex) {
        return replace(strOld, strNew, fromIndex, length());
    }

    public CStringBuffer replace(String strOld, String strNew, int fromIndex, int toIndex) {
        if (fromIndex < 0)
            fromIndex = 0;
        if (fromIndex > length())
            throw new StringIndexOutOfBoundsException(fromIndex);
        if (toIndex < 0)
            throw new StringIndexOutOfBoundsException(toIndex);
        if (toIndex > length())
            toIndex = length();

        if (strOld.length() == 0 || strOld.equals(strNew) || strNew == null)
            return this;
        int i = indexOf(strOld, fromIndex);

        while (i != -1 && i <= toIndex) {
            //if ( b )
            //    insert(i + strOld.length(), strNew.substring(strOld.length()));
            //else {
            delete(i, i + strOld.length());
            insert(i, strNew);
            //}
            i = indexOf(strOld, i + strNew.length());//(strNew.length() > strOld.length() ? strNew.length() - strOld.length() : strOld.length() - strNew.length()));
        }
        return this;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#substring(int)
     */
    public String substring(int start) {
        return substring(start, count);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#substring(int, int)
     */
    public String substring(int start, int end) {
        if (start < 0)
            throw new StringIndexOutOfBoundsException(start);
        if (end > count)
            throw new StringIndexOutOfBoundsException(end);
        if (start > end)
            throw new StringIndexOutOfBoundsException(end - start);
        return new String(value, start, end - start);
    }

    public CStringBuffer substring(int start, int end, CStringBuffer dest) {
        if (start < 0)
            throw new StringIndexOutOfBoundsException(start);
        if (end > count)
            throw new StringIndexOutOfBoundsException(end);
        if (start > end)
            throw new StringIndexOutOfBoundsException(end - start);
        dest.append(value, start, end - start);
        return dest;
    }

    /**
     * Inserts the string representation of a subarray of the <code>str</code>
     * array argument into this string buffer. The subarray begins at the
     * specified <code>offset</code> and extends <code>len</code> characters.
     * The characters of the subarray are inserted into this string buffer at
     * the position indicated by <code>index</code>. The length of this
     * <code>CStringBuffer</code> increases by <code>len</code> characters.
     *
     * @param index  position at which to insert subarray.
     * @param str    A character array.
     * @param offset the index of the first character in subarray to
     *               to be inserted.
     * @param len    the number of characters in the subarray to
     *               to be inserted.
     * @return This string buffer.
     * @throws StringIndexOutOfBoundsException if <code>index</code>
     *                                         is negative or greater than <code>length()</code>, or
     *                                         <code>offset</code> or <code>len</code> are negative, or
     *                                         <code>(offset+len)</code> is greater than
     *                                         <code>str.length</code>.
     * @since 1.2
     */
    public CStringBuffer insert(int index, char str[], int offset,
                                int len) {
        if ((index < 0) || (index > count))
            throw new StringIndexOutOfBoundsException();
        if ((offset < 0) || (offset + len < 0) || (offset + len > str.length))
            throw new StringIndexOutOfBoundsException(offset);
        if (len < 0)
            throw new StringIndexOutOfBoundsException(len);
        int newCount = count + len;
        if (newCount > value.length)
            expandCapacity(newCount, true);
        else if (shared)
            copy();
        System.arraycopy(value, index, value, index + len, count - index);
        System.arraycopy(str, offset, value, index, len);
        count = newCount;
        return this;
    }

    /**
     * Inserts the string representation of the <code>Object</code>
     * argument into this string buffer.
     * <p>
     * The second argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then inserted into this string buffer at the indicated
     * offset.
     * <p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than or equal to the length of this
     * string buffer.
     *
     * @param offset the offset.
     * @param obj    an <code>Object</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws StringIndexOutOfBoundsException if the offset is invalid.
     * @see String#valueOf(Object)
     */
    public CStringBuffer insert(int offset, Object obj) {
        return insert(offset, String.valueOf(obj));
    }

    public CStringBuffer insert(int offset, InputStream is, int nLength) throws IOException {
        if ((offset < 0) || (offset > count))
            throw new StringIndexOutOfBoundsException();
        int len = nLength;
        int newcount = count + len;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        else if (shared)
            copy();
        System.arraycopy(value, offset, value, offset + len, count - offset);
        //str.getChars(0, len, value, offset);
        int nCounter = 0;
        int nChar = 0;

        try {
            while (nCounter < nLength) {
                nChar = is.read();
                if (nChar != -1)
                    value[offset + (nCounter++)] = (char) nChar;
                else {
                    // Clean up buffer since number of characters available in InputStream is below nLength
                    System.arraycopy(value,
                            offset + nLength,    // ABCD + E___ -> OPRS
                            value,                //
                            offset + nCounter,    // ABCD + E    -> ___OPRS
                            count - offset);        // OPRS
                    newcount -= (nLength - nCounter);
                    break;
                }
            }
        } catch (IOException e) {
            // ABCDKLOPRS   (replace KL with EFGH)
            // ABCD    OPRS (expanded buffer)
            // ABCDE   OPRS (read only E so far)
            // ABCDEFOPRS   (fixing buffer)
            System.arraycopy(value,
                    offset + nLength,    // ABCD + E___ -> OPRS
                    value,                //
                    offset + nCounter,    // ABCD + E    -> ___OPRS
                    count - offset);        // OPRS
            newcount -= (nLength - nCounter);
            throw e;
        }
        //
        count = newcount;
        return this;
    }

    /**
     * Inserts the string into this string buffer.
     * <p>
     * The characters of the <code>String</code> argument are inserted, in
     * order, into this string buffer at the indicated offset, moving up any
     * characters originally above that position and increasing the length
     * of this string buffer by the length of the argument. If
     * <code>str</code> is <code>null</code>, then the four characters
     * <code>"null"</code> are inserted into this string buffer.
     * <p>
     * The character at index <i>k</i> in the new character sequence is
     * equal to:
     * <ul>
     * <li>the character at index <i>k</i> in the old character sequence, if
     * <i>k</i> is less than <code>offset</code>
     * <li>the character at index <i>k</i><code>-offset</code> in the
     * argument <code>str</code>, if <i>k</i> is not less than
     * <code>offset</code> but is less than <code>offset+str.length()</code>
     * <li>the character at index <i>k</i><code>-str.length()</code> in the
     * old character sequence, if <i>k</i> is not less than
     * <code>offset+str.length()</code>
     * </ul><p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than or equal to the length of this
     * string buffer.
     *
     * @param offset the offset.
     * @param str    a string.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws StringIndexOutOfBoundsException if the offset is invalid.
     */
    public CStringBuffer insert(int offset, String str) {
        if ((offset < 0) || (offset > count)) {
            throw new StringIndexOutOfBoundsException();
        }

        if (str == null) {
            str = String.valueOf(str);
        }
        int len = str.length();
        int newcount = count + len;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        else if (shared)
            copy();
        System.arraycopy(value, offset, value, offset + len, count - offset);
        str.getChars(0, len, value, offset);
        count = newcount;
        return this;
    }

    /**
     * Inserts the string representation of the <code>char</code> array
     * argument into this string buffer.
     * <p>
     * The characters of the array argument are inserted into the
     * contents of this string buffer at the position indicated by
     * <code>offset</code>. The length of this string buffer increases by
     * the length of the argument.
     * <p>
     * The overall effect is exactly as if the argument were converted to
     * a string by the method {@link String#valueOf(char[])} and the
     * characters of that string were then
     * {@link #insert(int, String) inserted} into this
     * <code>CStringBuffer</code>  object at the position indicated by
     * <code>offset</code>.
     *
     * @param offset the offset.
     * @param str    a character array.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws StringIndexOutOfBoundsException if the offset is invalid.
     */
    public CStringBuffer insert(int offset, char str[]) {
        if ((offset < 0) || (offset > count)) {
            throw new StringIndexOutOfBoundsException();
        }
        int len = str.length;
        int newcount = count + len;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        else if (shared)
            copy();
        System.arraycopy(value, offset, value, offset + len, count - offset);
        System.arraycopy(str, 0, value, offset, len);
        count = newcount;
        return this;
    }

    /**
     * Inserts the string representation of the <code>boolean</code>
     * argument into this string buffer.
     * <p>
     * The second argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then inserted into this string buffer at the indicated
     * offset.
     * <p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than or equal to the length of this
     * string buffer.
     *
     * @param offset the offset.
     * @param b      a <code>boolean</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws StringIndexOutOfBoundsException if the offset is invalid.
     * @see String#valueOf(boolean)
     */
    public CStringBuffer insert(int offset, boolean b) {
        return insert(offset, String.valueOf(b));
    }

    /**
     * Inserts the string representation of the <code>char</code>
     * argument into this string buffer.
     * <p>
     * The second argument is inserted into the contents of this string
     * buffer at the position indicated by <code>offset</code>. The length
     * of this string buffer increases by one.
     * <p>
     * The overall effect is exactly as if the argument were converted to
     * a string by the method {@link String#valueOf(char)} and the character
     * in that string were then {@link #insert(int, String) inserted} into
     * this <code>CStringBuffer</code> object at the position indicated by
     * <code>offset</code>.
     * <p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than or equal to the length of this
     * string buffer.
     *
     * @param offset the offset.
     * @param c      a <code>char</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws IndexOutOfBoundsException if the offset is invalid.
     */
    public CStringBuffer insert(int offset, char c) {
        int newcount = count + 1;
        if (newcount > value.length)
            expandCapacity(newcount, true);
        else if (shared)
            copy();
        System.arraycopy(value, offset, value, offset + 1, count - offset);
        value[offset] = c;
        count = newcount;
        return this;
    }

    /**
     * Inserts the string representation of the second <code>int</code>
     * argument into this string buffer.
     * <p>
     * The second argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then inserted into this string buffer at the indicated
     * offset.
     * <p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than or equal to the length of this
     * string buffer.
     *
     * @param offset the offset.
     * @param i      an <code>int</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws StringIndexOutOfBoundsException if the offset is invalid.
     * @see String#valueOf(int)
     */
    public CStringBuffer insert(int offset, int i) {
        return insert(offset, String.valueOf(i));
    }

    /**
     * Inserts the string representation of the <code>long</code>
     * argument into this string buffer.
     * <p>
     * The second argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then inserted into this string buffer at the position
     * indicated by <code>offset</code>.
     * <p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than or equal to the length of this
     * string buffer.
     *
     * @param offset the offset.
     * @param l      a <code>long</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws StringIndexOutOfBoundsException if the offset is invalid.
     * @see String#valueOf(long)
     */
    public CStringBuffer insert(int offset, long l) {
        return insert(offset, String.valueOf(l));
    }

    /**
     * Inserts the string representation of the <code>float</code>
     * argument into this string buffer.
     * <p>
     * The second argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then inserted into this string buffer at the indicated
     * offset.
     * <p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than or equal to the length of this
     * string buffer.
     *
     * @param offset the offset.
     * @param f      a <code>float</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws StringIndexOutOfBoundsException if the offset is invalid.
     * @see String#valueOf(float)
     */
    public CStringBuffer insert(int offset, float f) {
        return insert(offset, String.valueOf(f));
    }

    /**
     * Inserts the string representation of the <code>double</code>
     * argument into this string buffer.
     * <p>
     * The second argument is converted to a string as if by the method
     * <code>String.valueOf</code>, and the characters of that
     * string are then inserted into this string buffer at the indicated
     * offset.
     * <p>
     * The offset argument must be greater than or equal to
     * <code>0</code>, and less than or equal to the length of this
     * string buffer.
     *
     * @param offset the offset.
     * @param d      a <code>double</code>.
     * @return a reference to this <code>CStringBuffer</code> object.
     * @throws StringIndexOutOfBoundsException if the offset is invalid.
     * @see String#valueOf(double)
     */
    public CStringBuffer insert(int offset, double d) {
        return insert(offset, String.valueOf(d));
    }

    /**
     * The character sequence contained in this string buffer is
     * replaced by the reverse of the sequence.
     * <p>
     * Let <i>n</i> be the length of the old character sequence, the one
     * contained in the string buffer just prior to execution of the
     * <code>reverse</code> method. Then the character at index <i>k</i> in
     * the new character sequence is equal to the character at index
     * <i>n-k-1</i> in the old character sequence.
     *
     * @return a reference to this <code>CStringBuffer</code> object..
     * @since JDK1.0.2
     */
    public CStringBuffer reverse() {
        if (shared) copy();
        int n = count - 1;
        for (int j = (n - 1) >> 1; j >= 0; --j) {
            char temp = value[j];
            value[j] = value[n - j];
            value[n - j] = temp;
        }
        return this;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#toString()
     */
    public String toString() {
        char[] ch = new char[count];
        System.arraycopy(value, 0, ch, 0, count);
        return new String(ch);
    }

    //
    // The following two methods are needed by String to efficiently
    // convert a CStringBuffer into a String.  They are not public.
    // They shouldn't be called by anyone but String.
    final void setShared() {
        shared = true;
    }

    final char[] getValue() {
        return value;
    }

    /**
     * readObject is called to restore the state of the CStringBuffer from
     * a stream.
     */
    private void readObject(java.io.ObjectInputStream s)
            throws IOException, ClassNotFoundException {
        s.defaultReadObject();
        value = (char[]) value.clone();
        shared = false;
    }

    // Additional methods
	/* (non-Javadoc)
	 * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(int)
	 */
    public int indexOf(int ch) {
        return indexOf(ch, 0);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(int, int)
     */
    public int indexOf(int ch, int fromIndex) {
        if (fromIndex < 0)
            fromIndex = 0;
        else if (fromIndex >= count) // Note: fromIndex might be near -1>>>1.
            return -1;

        for (int i = fromIndex; i < count; i++) {
            if (value[i] == ch)
                return i;
        }
        return -1;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(int, int, int)
     */
    public int indexOf(int ch, int fromIndex, int endIndex) {
        if (fromIndex < 0)
            fromIndex = 0;
        else if (fromIndex >= count) // Note: fromIndex might be near -1>>>1.
            return -1;
        if (endIndex >= count)
            endIndex = count;

        for (int i = fromIndex; i < endIndex; i++) {
            if (value[i] == ch)
                return i;
        }
        return -1;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#countOf(int)
     */
    public int countOf(int ch) {
        return countOf(ch, 0, count);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#countOf(int, int, int)
     */
    public int countOf(int ch, int fromIndex, int endIndex) {
        int counter = 0;
        if (fromIndex < 0)
            fromIndex = 0;
        else if (fromIndex >= count) // Note: fromIndex might be near -1>>>1.
            return 0;
        if (endIndex >= count)
            endIndex = count;

        for (int i = fromIndex; i < endIndex; i++) {
            if (value[i] == ch)
                counter++;
        }
        return counter;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(char[], int)
     */
    public int indexOf(char[] ach, int fromIndex) {
        return indexOf(ach, fromIndex, length());
    }
	
	
	/*
	private int indexOfLarge(String[] astr, int fromIndex, int endIndex) 
	{
		Map<Integer, String[]> map = new HashMap<Integer, String[]>(astr.length);		
		 
		for ( int i = 0; i < astr.length; i++ ) {
			Integer n = (int)astr[i].charAt(0);
			String[] astr2 = map.get(n);
			if ( astr2 != null ) {
				String[] astr3 = new String[astr2.length + 1];
				System.arraycopy(astr2, 0, astr3, 0, astr2.length);
				astr2 = astr3;
			}
			else
				astr2 = new String[1];
			
			astr2[astr2.length - 1] = astr[i];
			map.put(n, astr2);// + astr[i].charAt(1));
		}
				
		if( fromIndex < 0 )
			fromIndex = 0;
		else if( fromIndex >= count ) // Note: fromIndex might be near -1>>>1.
			return -1;
		if( endIndex >= count )
			endIndex = count;

		for( int i = fromIndex ; i < endIndex ; i++ ) {
			if ( i < endIndex - 1 ) {				
				astr = map.get((int)(charAt(i)));
				if ( astr != null ) {
					
					for( int j = 0; j < astr.length; j++ ) {
						// check if the first character of the string matches
						if( value[i] == astr[j].charAt(0) ) {
							boolean bMatch = true;
							// try to match the rest of the characters
							for( int n = 1; n < astr[j].length(); n++ ) {
								if( astr[j].charAt(n) != value[i+n] ) {
									bMatch = false;
									break;
								}
							}
							if( bMatch )
								return i;
							continue;
						}
					}
				}
			}
			else
				break;
			
		}
		return -1;
	}
	*/

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(java.lang.String[])
     */
    public int indexOf(String[] astr) {
        return indexOf(astr, 0);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(java.lang.String[], int)
     */
    public int indexOf(String[] astr, int fromIndex) {
        return indexOf(astr, fromIndex, length());
    }

    public int indexOf(String[] astr, int fromIndex, int endIndex) {
        if (fromIndex < 0)
            fromIndex = 0;
        else if (fromIndex >= count) // Note: fromIndex might be near -1>>>1.
            return -1;
        if (endIndex >= count)
            endIndex = count;

        for (int i = fromIndex; i < endIndex; i++) {
            for (int j = 0; j < astr.length; j++) {
                // check if the first character of the string matches
                if (value[i] == astr[j].charAt(0)) {
                    boolean bMatch = true;
                    // try to match the rest of the characters
                    for (int n = 1/* since 0th char is already checked*/; n < astr[j].length(); n++) {
                        if (astr[j].charAt(n) != value[i + n]) {
                            bMatch = false;
                            break;
                        }
                    }
                    if (bMatch)
                        return i;
                    continue;
                }
            }
        }
        return -1;
		/*
		if ( Math.min(endIndex, length()) - fromIndex > 10000 && astr.length > 2 )
			return indexOfLarge(astr, fromIndex, endIndex);
		else
			return indexOfSmall(astr, fromIndex, endIndex);
		*/
    }

    public int indexOf(char c, char cEscapeChar) {
        return indexOf(c, cEscapeChar, 0);
    }

    public int indexOf(char c, char cEscapeChar, int fromIndex) {
        int n = indexOf(c, fromIndex);
        if (n == -1)
            return -1;
        else {
            int orig = n;
            while (n != 0 && charAt(n - 1) == cEscapeChar)
                n--;

            if ((orig - n) % 2 == 0)
                return orig;
            else
                return indexOf(c, cEscapeChar, orig + 1);
        }
    }

    public int indexOf(char c, char cEscapeChar, int fromIndex, int endIndex) {
        int n = indexOf(c, fromIndex, endIndex);
        if (n == -1)
            return -1;
        else {
            int orig = n;
            while (n != 0 && charAt(n - 1) == cEscapeChar)
                n--;

            if ((orig - n) % 2 == 0)
                return orig;
            else
                return indexOf(c, cEscapeChar, orig + 1, endIndex);
        }
    }

    public int indexOf(String str, char cEscapeChar, int fromIndex) {
        int n = indexOf(str, fromIndex);
        if (n == -1)
            return -1;
        else {
            int orig = n;
            while (n != 0 && charAt(n - 1) == cEscapeChar)
                n--;

            if ((orig - n) % 2 == 0)
                return orig;
            else
                return indexOf(str, cEscapeChar, orig + 1);
        }
    }

    public int indexOf(String str, char cEscapeChar, int fromIndex, int endIndex) {
        int n = indexOf(str, fromIndex, endIndex);
        if (n == -1)
            return -1;
        else {
            int orig = n;
            while (n != 0 && charAt(n - 1) == cEscapeChar)
                n--;

            if ((orig - n) % 2 == 0)
                return orig;
            else
                return indexOf(str, cEscapeChar, orig + 1, endIndex);
        }
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#countOf(java.lang.String[], int)
     */
    public int countOf(String[] astr, int fromIndex) {
        return countOf(astr, fromIndex, length());
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#countOf(java.lang.String[])
     */
    public int countOf(String[] astr) {
        return countOf(astr, 0, length());
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#countOf(java.lang.String, int)
     */
    public int countOf(String str, int fromIndex) {
        return countOf(str, fromIndex, length());
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#countOf(java.lang.String)
     */
    public int countOf(String str) {
        return countOf(str, 0, length());
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#countOf(java.lang.String, int, int)
     */
    public int countOf(String str, int fromIndex, int endIndex) {
        if (fromIndex < 0)
            fromIndex = 0;
        else if (fromIndex >= count) // Note: fromIndex might be near -1>>>1.
            return 0;
        if (endIndex >= count)
            endIndex = count;

        int nTotalCount = 0;

        for (int i = fromIndex; i < endIndex; i++) {
            // check if the first character of the string matches
            if (value[i] == str.charAt(0)) {
                boolean bMatch = true;
                // try to match the rest of the characters
                for (int n = 1/* since 0th char is already checked*/; n < str.length(); n++) {
                    if (str.charAt(n) != value[i + n]) {
                        bMatch = false;
                        break;
                    }
                }
                if (bMatch) {
                    // Increment by the length of matched string - 1 (because first FOR loop will increment it by 1)
                    i += str.length() - 1;
                    nTotalCount++;
                }
                continue;
            }

        }
        return nTotalCount;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#countOf(java.lang.String[], int, int)
     */
    public int countOf(String[] astr, int fromIndex, int endIndex) {
        if (fromIndex < 0)
            fromIndex = 0;
        else if (fromIndex >= count) // Note: fromIndex might be near -1>>>1.
            return 0;
        if (endIndex >= count)
            endIndex = count;

        int nTotalCount = 0;

        for (int i = fromIndex; i < endIndex; i++) {
            for (int j = 0; j < astr.length; j++) {
                // check if the first character of the string matches
                if (value[i] == astr[j].charAt(0)) {
                    boolean bMatch = true;
                    // try to match the rest of the characters
                    for (int n = 1/* since 0th char is already checked*/; n < astr[j].length(); n++) {
                        if (astr[j].charAt(n) != value[i + n]) {
                            bMatch = false;
                            break;
                        }
                    }
                    if (bMatch) {
                        // Increment by the length of matched string - 1 (because first FOR loop will increment it by 1)
                        i += astr[j].length() - 1;
                        nTotalCount++;
                    }
                    continue;
                }
            }
        }
        return nTotalCount;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(char[], int, int)
     */
    public int indexOf(char[] ach, int fromIndex, int endIndex) {
        if (fromIndex < 0)
            fromIndex = 0;
        else if (fromIndex >= count) // Note: fromIndex might be near -1>>>1.
            return -1;
        if (endIndex >= count)
            endIndex = count;

        for (int i = fromIndex; i < endIndex; i++) {
            for (int j = 0; j < ach.length; j++) {
                if (value[i] == ach[j])
                    return i;
            }
        }
        return -1;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(java.lang.String, int)
     */
    public int indexOf(String str, int fromIndex) {
        return indexOf(str, fromIndex, count);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(java.lang.String, int, int)
     */
    public int indexOf(String str, int fromIndex, int endIndex) {
        char[] ach = new char[str.length()];
        str.getChars(0, str.length(), ach, 0);
        return indexOf(value, endIndex, ach, str.length(), fromIndex);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOf(java.lang.String)
     */
    public int indexOf(String str) {
        char[] ach = new char[str.length()];
        str.getChars(0, str.length(), ach, 0);
        return indexOf(value, count, ach, str.length(), 0);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#lastIndexOf(java.lang.String)
     */
    public int lastIndexOf(String str) {
        return lastIndexOf(str, count);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#lastIndexOf(java.lang.String, int)
     */
    public int lastIndexOf(String str, int fromIndex) {
        char[] ach = new char[str.length()];
        str.getChars(0, str.length(), ach, 0);
        return lastIndexOf(value, count, ach, ach.length, fromIndex);
    }

    public int lastIndexOf(String str, char cEscapeChar, int fromIndex) {
        int n = lastIndexOf(str, fromIndex);
        if (n == -1)
            return -1;
        else {
            int orig = n;
            while (n != 0 && charAt(n - 1) == cEscapeChar)
                n--;

            if ((orig - n) % 2 == 0)
                return orig;
            else
                return lastIndexOf(str, cEscapeChar, orig - 1);
        }
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#lastIndexOf(int)
     */
    public int lastIndexOf(int ch) {
        return lastIndexOf(ch, count - 1);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#lastIndexOf(int, int)
     */
    public int lastIndexOf(int ch, int fromIndex) {
        int min = 0;
        char v[] = value;

        for (int i = ((fromIndex >= count) ? count - 1 : fromIndex); i >= min; i--) {
            if (v[i] == ch) {
                return i;
            }
        }
        return -1;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#lastIndexOf(int, int, int)
     */
    public int lastIndexOf(int ch, int fromIndex, int toIndex) {
        if (toIndex < 0)
            toIndex = 0;
        int min = toIndex;
        char v[] = value;

        for (int i = ((fromIndex >= count) ? count - 1 : fromIndex); i >= min; i--) {
            if (v[i] == ch) {
                return i;
            }
        }
        return -1;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#lastIndexOf(char[], int, int)
     */
    public int lastIndexOf(char[] ach, int fromIndex, int toIndex) {
        if (toIndex < 0)
            toIndex = 0;
        int min = toIndex;
        char v[] = value;

        for (int i = ((fromIndex >= count) ? count - 1 : fromIndex); i >= min; i--) {
            for (int j = 0; j < ach.length; j++) {
                if (v[i] == ach[j])
                    return i;
            }
        }
        return -1;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#lastIndexOf(char[], int)
     */
    public int lastIndexOf(char[] ach, int fromIndex) {
        int min = 0;
        char v[] = value;

        for (int i = ((fromIndex >= count) ? count - 1 : fromIndex); i >= min; i--) {
            for (int j = 0; j < ach.length; j++) {
                if (v[i] == ach[j])
                    return i;
            }
        }
        return -1;
    }

    public CStringBuffer delete(char ch) {
        return delete(ch, 0);
    }

    public CStringBuffer delete(char ch, int start) {
        int nIndx = indexOf(ch, start);

        while (nIndx != -1) {
            deleteCharAt(nIndx);
            nIndx = indexOf(ch, nIndx);
        }
        return this;
    }

    public CStringBuffer delete(String str) {
        return delete(str, 0);
    }

    public CStringBuffer delete(String str, int start) {
        int nIndx = indexOf(str, start);

        while (nIndx != -1) {
            delete(nIndx, nIndx + str.length());
            nIndx = indexOf(str, nIndx);
        }
        return this;
    }

    /**
     * Trims trailing spaces
     *
     * @author Taras Klinchik
     **/
    public CStringBuffer rightTrim() {
        return rightTrim(' ');
    }

    /**
     * Trims trailing characters
     *
     * @author Taras Klinchik
     **/
    public CStringBuffer rightTrim(char c) {
        while (count > 0) {
            if (value[count - 1] == c)
                delete(count - 1, count);
            else
                break;
        }
        return this;
    }

    /**
     * Trims multiple trailing characters
     *
     * @author Taras Klinchik
     **/
    public CStringBuffer rightTrim(char[] ac) {
        boolean bFound = false;
        while (count > 0) {
            bFound = false;
            for (int i = 0; i < ac.length; i++) {
                if (value[count - 1] == ac[i]) {
                    bFound = true;
                    delete(count - 1, count);
                    break;
                }
            }
            if (!bFound)
                break;
        }
        return this;
    }

    /**
     * Trims trailing spaces
     *
     * @author Taras Klinchik
     **/
    public CStringBuffer leftTrim() {
        return leftTrim(' ');
    }

    /**
     * Trims trailing characters
     *
     * @author Taras Klinchik
     **/
    public CStringBuffer leftTrim(char c) {
        while (count > 0) {
            if (value[0] == c)
                delete(0, 1);
            else
                break;
        }
        return this;
    }

    /**
     * Trims multiple leading characters
     *
     * @author Taras Klinchik
     **/
    public CStringBuffer leftTrim(char[] ac) {
        boolean bFound = false;
        while (count > 0) {
            bFound = false;
            for (int i = 0; i < ac.length; i++) {
                if (value[0] == ac[i]) {
                    bFound = true;
                    delete(0, 1);
                    break;
                }
            }
            if (!bFound)
                break;
        }
        return this;
    }

    /**
     * Trims trailing and leading spaces
     *
     * @author Taras Klinchik
     **/
    public CStringBuffer trim() {
        leftTrim();
        rightTrim();
        return this;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#readBetween(java.lang.String, java.lang.String, int)
     */
    public String readBetween(String start, String end, int fromIndex) {
        fromIndex = start == null ? fromIndex : indexOf(start, fromIndex);
        if (fromIndex < 0)
            return null;

        if (start != null)
            fromIndex += start.length();

        int endPos = end == null ? length() : indexOf(end, fromIndex);

        if (endPos < 0)
            return null;

        return substring(fromIndex, endPos);
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#readBetween(char, char, int)
     */
    public String readBetween(char start, char end, int fromIndex) {
        fromIndex = start == 0 ? fromIndex : indexOf(start, fromIndex);
        if (fromIndex < 0)
            return null;

        if (start > 0)
            ++fromIndex;

        int endPos = end == 0 ? length() : indexOf(end, fromIndex);

        if (endPos < 0)
            return null;

        return substring(fromIndex, endPos);
    }

    public String replaceBetween(String strVal, String start, String end, int fromIndex) {
        fromIndex = start == null ? fromIndex : indexOf(start, fromIndex);
        if (fromIndex < 0)
            return null;

        if (start != null)
            fromIndex += start.length();

        int endPos = end == null ? length() : indexOf(end, fromIndex);

        if (endPos < 0)
            return null;

        String retVal = substring(fromIndex, endPos);
        replace(fromIndex, endPos, strVal);
        return retVal;
    }

    public String replaceBetween(String strVal, char start, char end, int fromIndex) {
        fromIndex = start == 0 ? fromIndex : indexOf(start, fromIndex);
        if (fromIndex < 0)
            return null;

        if (start > 0)
            ++fromIndex;

        int endPos = end == 0 ? length() : indexOf(end, fromIndex);

        if (endPos < 0)
            return null;

        String retVal = substring(fromIndex, endPos);
        replace(fromIndex, endPos, strVal);
        return retVal;
    }

	/*public int indexOfNth(char ch, int index, int occurence) {
		return indexOfNth(ch, index, occurence, length());
	}*/

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#indexOfNth(java.lang.String, int, int)
     */
    public int indexOfNth(String pattern, int index, int occurence) {
        if (occurence < 1)
            return -1;

        int count = 1;
        while ((index = indexOf(pattern, index)) != -1 && count < occurence) {
            ++count;
            ++index;
        }
        return index;
    }

    /**
     * @author Taras Klinchik
     */
    public int indexOfNth(char ch, int fromIndex, int endIndex, int occurence) {
        if (occurence < 1)
            return -1;
        if (fromIndex < 0)
            fromIndex = 0;
        if (endIndex > length())
            endIndex = length();

        int count = 0;
        int index = 0;
        for (int i = fromIndex; i < endIndex; i++) {
            if (charAt(i) == ch) {
                index = i;
                count++;
            }
            if (count == occurence)
                break;
        }
        return index;
    }

    /**
     * Appends a new line character to the buffer
     */
    public CStringBuffer appendNewLine() {
        return append("\n");
    }

    /**
     * Appends a blank space to the buffer
     */
    public CStringBuffer appendSpace() {
        return append(" ");
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#regionMatches(int, java.lang.String, int, int)
     */
    public boolean regionMatches(int toffset, String other, int ooffset, int len) {
        char ta[] = value;
        int to = toffset;
        //char pa[] = other.value;
        int po = ooffset;
        // Note: toffset, ooffset, or len might be near -1>>>1.
        if ((ooffset < 0) || (toffset < 0) || (toffset > (long) count - len)
                || (ooffset > (long) other.length() - len)) {
            return false;
        }
        while (len-- > 0) {
            if (ta[to++] != other.charAt(po++)) {
                return false;
            }
        }
        return true;
    }

    /* (non-Javadoc)
     * @see com.inttra.common.util.IImmutableStringBuffer#regionMatches(boolean, int, java.lang.String, int, int)
     */
    public boolean regionMatches(boolean ignoreCase, int toffset, String other, int ooffset, int len) {
        char ta[] = value;
        int to = toffset;
        //char pa[] = other.value;
        int po = ooffset;
        // Note: toffset, ooffset, or len might be near -1>>>1.
        if ((ooffset < 0) || (toffset < 0) || (toffset > (long) count - len) ||
                (ooffset > (long) other.length() - len)) {
            return false;
        }
        while (len-- > 0) {
            char c1 = ta[to++];
            char c2 = other.charAt(po++);
            if (c1 == c2) {
                continue;
            }
            if (ignoreCase) {
                // If characters don't match but case may be ignored,
                // try converting both characters to uppercase.
                // If the results match, then the comparison scan should
                // continue.
                char u1 = Character.toUpperCase(c1);
                char u2 = Character.toUpperCase(c2);
                if (u1 == u2) {
                    continue;
                }
                // Unfortunately, conversion to uppercase does not work properly
                // for the Georgian alphabet, which has strange rules about case
                // conversion.  So we need to make one last check before
                // exiting.
                if (Character.toLowerCase(u1) == Character.toLowerCase(u2)) {
                    continue;
                }
            }
            return false;
        }
        return true;
    }
}
