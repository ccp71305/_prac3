package com.inttra.mercury.sifeed.builder;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CSIFeedUtilTest {

    @Test
    public void testSubString_WithNullSource_ReturnsNull() {
        // Given
        String source = null;
        int n = 5;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isNull();
    }

    @Test
    public void testSubString_WithValidSourceAndSmallerN_ReturnsSubstring() {
        // Given
        String source = "HelloWorld";
        int n = 5;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void testSubString_WithValidSourceAndLargerN_ReturnsFullString() {
        // Given
        String source = "Hello";
        int n = 10;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void testSubString_WithValidSourceAndEqualN_ReturnsFullString() {
        // Given
        String source = "Hello";
        int n = 5;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("Hello");
    }

    @Test
    public void testSubString_WithEmptyString_ReturnsEmptyString() {
        // Given
        String source = "";
        int n = 5;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("");
    }

    @Test
    public void testSubString_WithZeroN_ReturnsEmptyString() {
        // Given
        String source = "Hello";
        int n = 0;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("");
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testSubString_WithNegativeN_ThrowsException() {
        // Given
        String source = "Hello";
        int n = -1;

        // When
        CSIFeedUtil.subString(source, n);

        // Then - exception expected
    }

    @Test
    public void testSubString_WithSingleCharacterAndN1_ReturnsSingleChar() {
        // Given
        String source = "A";
        int n = 1;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("A");
    }

    @Test
    public void testSubString_WithLongStringAndSmallN_ReturnsCorrectSubstring() {
        // Given
        String source = "This is a long string for testing purposes";
        int n = 7;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("This is");
    }

    @Test
    public void testSubString_WithSpecialCharacters_ReturnsCorrectSubstring() {
        // Given
        String source = "!@#$%^&*()";
        int n = 5;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("!@#$%");
    }

    @Test
    public void testSubString_WithUnicodeCharacters_ReturnsCorrectSubstring() {
        // Given
        String source = "Hello\u4E16\u754C";  // Hello世界
        int n = 7;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("Hello\u4E16\u754C");
    }

    @Test
    public void testSubString_WithWhitespaceString_ReturnsCorrectSubstring() {
        // Given
        String source = "     ";
        int n = 3;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("   ");
    }

    @Test
    public void testSubString_WithNullAndZeroN_ReturnsNull() {
        // Given
        String source = null;
        int n = 0;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isNull();
    }

    @Test
    public void testSubString_WithOneCharacterAndLargerN_ReturnsFullString() {
        // Given
        String source = "X";
        int n = 100;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("X");
    }

    @Test
    public void testSubString_WithMixedContent_ReturnsCorrectSubstring() {
        // Given
        String source = "ABC123XYZ";
        int n = 6;

        // When
        String result = CSIFeedUtil.subString(source, n);

        // Then
        assertThat(result).isEqualTo("ABC123");
    }
}
