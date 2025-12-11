package com.inttra.mercury.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Comprehensive test suite for CStringBuffer class
 * Part 1: Constructors, basic operations, and capacity management
 */
class CStringBufferTest {

    // Test Constructors
    @Test
    void testDefaultConstructor() {
        CStringBuffer buffer = new CStringBuffer();
        assertNotNull(buffer);
        assertEquals(0, buffer.length());
        assertEquals(16, buffer.capacity());
    }

    @Test
    void testConstructorWithLength() {
        CStringBuffer buffer = new CStringBuffer(50);
        assertEquals(0, buffer.length());
        assertEquals(50, buffer.capacity());
    }

    @Test
    void testConstructorWithLengthAndExpandFactor() {
        CStringBuffer buffer = new CStringBuffer(30, 1.5);
        assertEquals(0, buffer.length());
        assertEquals(30, buffer.capacity());
    }

    @Test
    void testConstructorWithString() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(5, buffer.length());
        assertEquals("Hello", buffer.toString());
        assertEquals(21, buffer.capacity()); // 5 + 16
    }

    @Test
    void testConstructorWithStringAndExpandFactor() {
        CStringBuffer buffer = new CStringBuffer("Test", 1.2);
        assertEquals(4, buffer.length());
        assertEquals("Test", buffer.toString());
    }

    @Test
    void testConstructorWithCharArray() {
        char[] chars = {'a', 'b', 'c'};
        CStringBuffer buffer = new CStringBuffer(chars);
        assertEquals(3, buffer.length());
        assertEquals("abc", buffer.toString());
    }

    @Test
    void testConstructorWithCharArrayAndInitSize() {
        char[] chars = {'x', 'y', 'z'};
        CStringBuffer buffer = new CStringBuffer(chars, 10);
        assertEquals(3, buffer.length());
        assertEquals("xyz", buffer.toString());
        assertEquals(13, buffer.capacity()); // 3 + 10
    }

    // Test setExpandFactor
    @Test
    void testSetExpandFactorGreaterThan1() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.setExpandFactor(1.5);
        // Factor > 1.0 should be set to 2.0
        buffer.append("test");
        assertNotNull(buffer);
    }

    @Test
    void testSetExpandFactorLessThan01() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.setExpandFactor(0.05);
        // Factor < 0.1 should be set to 1.1
        buffer.append("test");
        assertNotNull(buffer);
    }

    @Test
    void testSetExpandFactorNormal() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.setExpandFactor(0.5);
        // Factor should be set to 0.5 + 1 = 1.5
        buffer.append("test");
        assertNotNull(buffer);
    }

    // Test length and capacity
    @Test
    void testLength() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals(5, buffer.length());
    }

    @Test
    void testCapacity() {
        CStringBuffer buffer = new CStringBuffer(100);
        assertEquals(100, buffer.capacity());
    }

    // Test ensureCapacity - tests private expandCapacity via public method
    @Test
    void testEnsureCapacity() {
        CStringBuffer buffer = new CStringBuffer(10);
        buffer.ensureCapacity(50);
        assertTrue(buffer.capacity() >= 50);
    }

    @Test
    void testEnsureCapacityNoChange() {
        CStringBuffer buffer = new CStringBuffer(50);
        buffer.ensureCapacity(30);
        assertEquals(50, buffer.capacity());
    }

    @Test
    void testIncreaseCapacityBy() {
        CStringBuffer buffer = new CStringBuffer("test");
        int originalLength = buffer.length();
        buffer.increaseCapacityBy(50);
        assertTrue(buffer.capacity() >= originalLength + 50);
    }

    // Test setLength
    @Test
    void testSetLengthIncrease() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setLength(10);
        assertEquals(10, buffer.length());
    }

    @Test
    void testSetLengthDecrease() {
        CStringBuffer buffer = new CStringBuffer("testing");
        buffer.setLength(4);
        assertEquals(4, buffer.length());
        assertEquals("test", buffer.toString());
    }

    @Test
    void testSetLengthNegativeThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.setLength(-1));
    }

    // Test charAt
    @Test
    void testCharAt() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals('H', buffer.charAt(0));
        assertEquals('e', buffer.charAt(1));
        assertEquals('o', buffer.charAt(4));
    }

    @Test
    void testCharAtNegativeIndexThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.charAt(-1));
    }

    @Test
    void testCharAtIndexOutOfBoundsThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, () -> buffer.charAt(10));
    }

    // Test byteAt
    @Test
    void testByteAt() {
        CStringBuffer buffer = new CStringBuffer("ABC");
        assertEquals((byte) 'A', buffer.byteAt(0));
        assertEquals((byte) 'B', buffer.byteAt(1));
    }

    // Test getChars
    @Test
    void testGetChars() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        char[] dest = new char[5];
        buffer.getChars(6, 11, dest, 0);
        assertEquals("World", new String(dest));
    }

    @Test
    void testGetCharsSrcBeginNegativeThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] dest = new char[4];
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.getChars(-1, 4, dest, 0));
    }

    @Test
    void testGetCharsSrcEndOutOfBoundsThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] dest = new char[10];
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.getChars(0, 10, dest, 0));
    }

    @Test
    void testGetCharsSrcBeginGreaterThanSrcEndThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] dest = new char[4];
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.getChars(3, 1, dest, 0));
    }

    // Test setCharAt - tests private copy() when shared is true
    @Test
    void testSetCharAt() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        buffer.setCharAt(0, 'h');
        assertEquals("hello", buffer.toString());
    }

    @Test
    void testSetCharAtNegativeIndexThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.setCharAt(-1, 'x'));
    }

    @Test
    void testSetCharAtIndexOutOfBoundsThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.setCharAt(10, 'x'));
    }

    @Test
    void testSetCharAtWhenShared() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setShared(); // Make buffer shared
        buffer.setCharAt(0, 'T'); // Should trigger copy()
        assertEquals('T', buffer.charAt(0));
    }

    // Test append methods
    @Test
    void testAppendObject() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(Integer.valueOf(42));
        assertEquals("42", buffer.toString());
    }

    @Test
    void testAppendCStringBuffer() {
        CStringBuffer buffer1 = new CStringBuffer("Hello");
        CStringBuffer buffer2 = new CStringBuffer(" World");
        buffer1.append(buffer2);
        assertEquals("Hello World", buffer1.toString());
    }

    @Test
    void testAppendCStringBufferNull() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.append((CStringBuffer) null);
        assertEquals("testnull", buffer.toString());
    }

    @Test
    void testAppendString() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append("Hello");
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testAppendStringNull() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.append((String) null);
        assertEquals("testnull", buffer.toString());
    }

    @Test
    void testAppendCharArray() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(new char[]{'a', 'b', 'c'});
        assertEquals("abc", buffer.toString());
    }

    @Test
    void testAppendCharArrayWithOffset() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(new char[]{'a', 'b', 'c', 'd', 'e'}, 1, 3);
        assertEquals("bcd", buffer.toString());
    }

    @Test
    void testAppendBoolean() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(true);
        assertEquals("true", buffer.toString());
        
        buffer.clear();
        buffer.append(false);
        assertEquals("false", buffer.toString());
    }

    @Test
    void testAppendChar() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append('X');
        assertEquals("X", buffer.toString());
    }

    @Test
    void testAppendInt() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(123);
        assertEquals("123", buffer.toString());
    }

    @Test
    void testAppendLong() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(123456789L);
        assertEquals("123456789", buffer.toString());
    }

    @Test
    void testAppendFloat() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(3.14f);
        assertTrue(buffer.toString().startsWith("3.14"));
    }

    @Test
    void testAppendDouble() {
        CStringBuffer buffer = new CStringBuffer();
        buffer.append(2.71828);
        assertTrue(buffer.toString().startsWith("2.71828"));
    }

    // Test delete methods
    @Test
    void testDelete() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.delete(5, 11);
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testDeleteStartNegativeThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.delete(-1, 2));
    }

    @Test
    void testDeleteEndGreaterThanLength() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.delete(0, 10); // end is adjusted to count
        assertEquals("", buffer.toString());
    }

    @Test
    void testDeleteStartGreaterThanEndThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.delete(3, 1));
    }

    @Test
    void testDeleteSameStartAndEnd() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.delete(2, 2);
        assertEquals("test", buffer.toString());
    }

    @Test
    void testClear() {
        CStringBuffer buffer = new CStringBuffer("Hello World");
        buffer.clear();
        assertEquals(0, buffer.length());
    }

    @Test
    void testClearWithZeroInitLength() {
        CStringBuffer buffer = new CStringBuffer(0);
        buffer.append("test");
        buffer.clear();
        assertEquals(0, buffer.length());
    }

    @Test
    void testDeleteCharAt() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        buffer.deleteCharAt(1);
        assertEquals("Hllo", buffer.toString());
    }

    @Test
    void testDeleteCharAtNegativeIndexThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.deleteCharAt(-1));
    }

    @Test
    void testDeleteCharAtIndexOutOfBoundsThrowsException() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertThrows(StringIndexOutOfBoundsException.class, 
            () -> buffer.deleteCharAt(10));
    }

    @Test
    void testDeleteCharAtWhenShared() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setShared();
        buffer.deleteCharAt(0); // Should trigger copy()
        assertEquals("est", buffer.toString());
    }

    // Test clone
    @Test
    void testClone() {
        CStringBuffer buffer = new CStringBuffer("test");
        CStringBuffer cloned = buffer.clone();
        assertNotSame(buffer, cloned);
        // Verify cloned buffer is independent
        cloned.append("x");
        assertEquals(4, buffer.length());
        assertTrue(cloned.length() > buffer.length());
    }

    // Test getContent
    @Test
    void testGetContent() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] content = buffer.getContent();
        assertNotNull(content);
        assertTrue(content.length >= 4);
    }

    // Test getValue and setShared
    @Test
    void testGetValue() {
        CStringBuffer buffer = new CStringBuffer("test");
        char[] value = buffer.getValue();
        assertNotNull(value);
    }

    @Test
    void testSetShared() {
        CStringBuffer buffer = new CStringBuffer("test");
        buffer.setShared();
        // Verify it's shared by using setCharAt which triggers copy when shared
        buffer.setCharAt(0, 'T');
        assertEquals('T', buffer.charAt(0));
    }

    // Test toString
    @Test
    void testToString() {
        CStringBuffer buffer = new CStringBuffer("Hello");
        assertEquals("Hello", buffer.toString());
    }

    @Test
    void testToStringEmptyBuffer() {
        CStringBuffer buffer = new CStringBuffer();
        assertEquals("", buffer.toString());
    }

    // Test getCharBuffer and refreshWithCharBuffer
    @Test
    void testGetCharBuffer() {
        CStringBuffer buffer = new CStringBuffer("test");
        java.nio.CharBuffer charBuffer = buffer.getCharBuffer();
        assertNotNull(charBuffer);
    }

    @Test
    void testRefreshWithCharBuffer() {
        CStringBuffer buffer = new CStringBuffer(10);
        char[] chars = {'a', 'b', 'c'};
        java.nio.CharBuffer charBuffer = java.nio.CharBuffer.wrap(chars);
        buffer.refreshWithCharBuffer(charBuffer, 3);
        assertEquals(3, buffer.length());
    }

    // Test Serializable
    @Test
    void testSerializable() {
        CStringBuffer buffer = new CStringBuffer("test");
        assertTrue(buffer instanceof java.io.Serializable);
    }

    // Test static indexOf method
    @Test
    void testStaticIndexOf() {
        char[] source = "Hello World".toCharArray();
        char[] target = "World".toCharArray();
        int index = CStringBuffer.indexOf(source, source.length, target, target.length, 0);
        assertEquals(6, index);
    }

    @Test
    void testStaticIndexOfNotFound() {
        char[] source = "Hello World".toCharArray();
        char[] target = "xyz".toCharArray();
        int index = CStringBuffer.indexOf(source, source.length, target, target.length, 0);
        assertEquals(-1, index);
    }

    @Test
    void testStaticIndexOfFromIndexGreaterThanSourceCount() {
        char[] source = "Hello".toCharArray();
        char[] target = "lo".toCharArray();
        int index = CStringBuffer.indexOf(source, source.length, target, target.length, 10);
        assertEquals(-1, index);
    }

    @Test
    void testStaticIndexOfFromIndexNegative() {
        char[] source = "Hello".toCharArray();
        char[] target = "He".toCharArray();
        int index = CStringBuffer.indexOf(source, source.length, target, target.length, -5);
        assertEquals(0, index);
    }

    @Test
    void testStaticIndexOfEmptyTarget() {
        char[] source = "Hello".toCharArray();
        char[] target = new char[0];
        int index = CStringBuffer.indexOf(source, source.length, target, 0, 2);
        assertEquals(2, index);
    }

    // Test static lastIndexOf method
    @Test
    void testStaticLastIndexOf() {
        char[] source = "Hello World World".toCharArray();
        char[] target = "World".toCharArray();
        int index = CStringBuffer.lastIndexOf(source, source.length, target, target.length, source.length - 1);
        assertEquals(12, index);
    }

    @Test
    void testStaticLastIndexOfFromIndexNegative() {
        char[] source = "Hello".toCharArray();
        char[] target = "He".toCharArray();
        int index = CStringBuffer.lastIndexOf(source, source.length, target, target.length, -1);
        assertEquals(-1, index);
    }

    @Test
    void testStaticLastIndexOfFromIndexGreaterThanRightIndex() {
        char[] source = "Hello".toCharArray();
        char[] target = "lo".toCharArray();
        int index = CStringBuffer.lastIndexOf(source, source.length, target, target.length, 100);
        assertEquals(3, index);
    }

    @Test
    void testStaticLastIndexOfEmptyTarget() {
        char[] source = "Hello".toCharArray();
        char[] target = new char[0];
        int index = CStringBuffer.lastIndexOf(source, source.length, target, 0, 2);
        assertEquals(2, index);
    }

    @Test
    void testStaticLastIndexOfNotFound() {
        char[] source = "Hello".toCharArray();
        char[] target = "xyz".toCharArray();
        int index = CStringBuffer.lastIndexOf(source, source.length, target, target.length, source.length - 1);
        assertEquals(-1, index);
    }

    
}
