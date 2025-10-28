package com.inttra.mercury.geography.model;

import com.inttra.mercury.model.Aka;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;


public class CountryTest {

    /**
     * Test getSearchString with only the standard name set (single word).
     * Should only contain the original value, no whitespace-replaced variant.
     */
    @Test
    public void testGetSearchString_withStandardNameSingleWord() {
        Country country = Country.builder()
                .standardName("Afghanistan")
                .status("Active")
                .build();
        String searchString = country.getSearchString();
        assertTrue(searchString.contains("|AFGHANISTAN"));
        assertFalse(searchString.contains("|AFGHANISTAN|AFGHANISTAN"));
    }

    /**
     * Test getSearchString with a multi-word standard name.
     * Should contain both the original and the whitespace-replaced variant.
     */
    @Test
    public void testGetSearchString_withStandardNameMultiWord() {
        Country country = Country.builder()
                .standardName("United States")
                .status("Active")
                .build();
        String searchString = country.getSearchString();
        assertTrue(searchString.contains("|UNITED STATES|UNITED|STATES"));
    }

    /**
     * Test getSearchString with a single-word aka value.
     * Should only contain the original aka value, no whitespace-replaced variant.
     */
    @Test
    public void testGetSearchString_withAkaSingleWord() {
        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);
        List<Aka> akaList = Collections.singletonList(aka);
        Country country = Country.builder()
                .standardName("United States")
                .status("Active")
                .aka(akaList)
                .build();
        String searchString = country.getSearchString();
        assertTrue(searchString.contains("|USA"));
        assertFalse(searchString.contains("|USA|USA"));
    }

    /**
     * Test getSearchString with a multi-word aka value.
     * Should contain both the original and the whitespace-replaced variant.
     */
    @Test
    public void testGetSearchString_withAkaMultiWord() {
        Aka aka = new Aka();
        aka.setValue("KOREA, SOUTH");
        aka.setActive(true);
        List<Aka> akaList = Collections.singletonList(aka);
        Country country = Country.builder()
                .standardName("KOREA, REPUBLIC OF")
                .status("Active")
                .aka(akaList)
                .build();
        String searchString = country.getSearchString();
        assertTrue(searchString.contains("|KOREA, SOUTH|KOREA,|SOUTH"));
    }

    /**
     * Test getSearchString with a single-word identifier value.
     * Should only contain the original identifier, no whitespace-replaced variant.
     */
    @Test
    public void testGetSearchString_withIdentifiersSingleWord() {
        GeographyIdentifier<CountryIdentifierType> identifier = new GeographyIdentifier<>();
        identifier.setValue("AF");
        identifier.setType(CountryIdentifierType.ISOAlpha2);
        List<GeographyIdentifier<CountryIdentifierType>> identifiers = Collections.singletonList(identifier);
        Country country = Country.builder()
                .standardName("Afghanistan")
                .status("Active")
                .identifiers(identifiers)
                .build();
        String searchString = country.getSearchString();
        assertTrue(searchString.contains("|AF"));
        assertFalse(searchString.contains("|AF|AF"));
    }

    /**
     * Test getSearchString with a multi-word identifier value.
     * Should contain both the original and the whitespace-replaced variant.
     */
    @Test
    public void testGetSearchString_withIdentifiersMultiWord() {
        GeographyIdentifier<CountryIdentifierType> identifier = new GeographyIdentifier<>();
        identifier.setValue("US A");
        identifier.setType(CountryIdentifierType.ISOAlpha2);
        List<GeographyIdentifier<CountryIdentifierType>> identifiers = Collections.singletonList(identifier);
        Country country = Country.builder()
                .standardName("United States")
                .status("Active")
                .identifiers(identifiers)
                .build();
        String searchString = country.getSearchString();
        assertTrue(searchString.contains("|US A|US|A"));
    }

    /**
     * Test getSearchString with both multiple aka and multiple identifiers.
     * Verifies that all values and their whitespace-replaced versions are present.
     */
    @Test
    public void testGetSearchString_withMultipleAkaAndIdentifiers() {
        Aka aka1 = new Aka();
        aka1.setValue("KOREA, SOUTH");
        aka1.setActive(true);
        Aka aka2 = new Aka();
        aka2.setValue("SOUTH KOREA");
        aka2.setActive(true);
        List<Aka> akaList = List.of(aka1, aka2);
        GeographyIdentifier<CountryIdentifierType> id1 = new GeographyIdentifier<>();
        id1.setValue("KR");
        id1.setType(CountryIdentifierType.ISOAlpha2);
        GeographyIdentifier<CountryIdentifierType> id2 = new GeographyIdentifier<>();
        id2.setValue("410");
        id2.setType(CountryIdentifierType.ISONumericUNM49);
        List<GeographyIdentifier<CountryIdentifierType>> identifiers = List.of(id1, id2);
        Country country = Country.builder()
                .standardName("KOREA, REPUBLIC OF")
                .status("Active")
                .aka(akaList)
                .identifiers(identifiers)
                .build();
        String searchString = country.getSearchString();
        assertTrue(searchString.contains("|KOREA, SOUTH|KOREA,|SOUTH"));
        assertTrue(searchString.contains("|SOUTH KOREA|SOUTH|KOREA"));
        assertTrue(searchString.contains("|KR"));
        assertTrue(searchString.contains("|410"));
    }



    /**
     * Test getISOAlpha2Code when ISOAlpha2 identifier is present.
     */
    @Test
    public void testGetISOAlpha2Code_found() {
        GeographyIdentifier<CountryIdentifierType> identifier = new GeographyIdentifier<>();
        identifier.setValue("US");
        identifier.setType(CountryIdentifierType.ISOAlpha2);
        List<GeographyIdentifier<CountryIdentifierType>> identifiers = Collections.singletonList(identifier);
        Country country = Country.builder()
                .standardName("United States")
                .status("Active")
                .identifiers(identifiers)
                .build();
        assertEquals("US", country.getISOAlpha2Code());
    }

    /**
     * Test getISOAlpha2Code when ISOAlpha2 identifier is not present.
     * Should return null.
     */
    @Test
    public void testGetISOAlpha2Code_notFound() {
        GeographyIdentifier<CountryIdentifierType> identifier = new GeographyIdentifier<>();
        identifier.setValue("840");
        identifier.setType(CountryIdentifierType.ISONumericUNM49);
        List<GeographyIdentifier<CountryIdentifierType>> identifiers = Collections.singletonList(identifier);
        Country country = Country.builder()
                .standardName("United States")
                .status("Active")
                .identifiers(identifiers)
                .build();
        assertNull(country.getISOAlpha2Code());
    }

    /**
     * Test builderByName static method.
     * Verifies that the country is built with the correct standard name.
     */
    @Test
    public void testBuilderByName() {
        Country country = Country.builderByName("Canada")
                .status("Active")
                .build();
        assertEquals("Canada", country.getStandardName());
    }

    /**
     * Test builderByIdentifier static method.
     * Verifies that the country is built with the correct identifier.
     */
    @Test
    public void testBuilderByIdentifier() {
        GeographyIdentifier<CountryIdentifierType> identifier = new GeographyIdentifier<>();
        identifier.setValue("CA");
        identifier.setType(CountryIdentifierType.ISOAlpha2);
        Country country = Country.builderByIdentifier(identifier)
                .status("Active")
                .build();
        assertEquals("CA", country.getIdentifiers().get(0).getValue());
    }
}
