package com.inttra.mercury.booking.outbound.model;

import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import org.testng.annotations.Test;

import java.util.Optional;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Unit tests for {@link EnrichedAttributes#getLocationAdditionalInfoForLocation(Location)}.
 *
 * <p>Focus areas:
 * <ul>
 *   <li>Location matching when booking location has <em>only</em> a country name (no country code value).</li>
 *   <li>Location matching when booking location has a country code value but the stored
 *       {@link LocationAdditionalInfo#getCountryIdentifierValue()} is {@code null} — the old
 *       country-code guard was removed to fix this scenario.</li>
 *   <li>Negative cases ensuring that differing identifier values or location types prevent matching.</li>
 * </ul>
 */
public class EnrichedAttributesTest {

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private Location buildLocation(LocationType locationType,
                                   LocationIdentifierType identifierType,
                                   String identifierValue,
                                   Country country) {
        return Location.builder()
                .locationType(locationType)
                .identifierType(identifierType)
                .identifierValue(identifierValue)
                .country(country)
                .build();
    }

    private LocationAdditionalInfo buildLocationAdditionalInfo(LocationType locationType,
                                                               LocationIdentifierType identifierType,
                                                               String identifierValue,
                                                               String countryIdentifierValue) {
        return LocationAdditionalInfo.builder()
                .locationType(locationType)
                .locationIdentifierType(identifierType)
                .identifierValue(identifierValue)
                .countryIdentifierValue(countryIdentifierValue)
                .build();
    }

    private EnrichedAttributes enrichedAttributesWith(LocationAdditionalInfo info) {
        EnrichedAttributes ea = new EnrichedAttributes();
        ea.addTransactionLocationInfo(info);
        return ea;
    }

    // -----------------------------------------------------------------------
    // Happy-path: location has ONLY country name (no country code value)
    // -----------------------------------------------------------------------

    /**
     * When the incoming booking carries a location whose {@code country} object contains only a
     * {@code countryName} with no {@code countryCodeValue}, the match should succeed on
     * locationType + identifierType + identifierValue alone.
     *
     * <p>This replicates the PlaceOfLoad scenario from the sample booking JSON where Denmark is
     * provided as {@code "countryName": "DENMARK"} without a country code.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenCountryNameOnlyProvided_ShouldMatch() {
        Country countryWithNameOnly = Country.builder()
                .countryName("DENMARK")
                .build(); // countryCodeValue is null

        Location placeOfLoad = buildLocation(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DK2NK",
                countryWithNameOnly);

        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DK2NK",
                null); // countryIdentifierValue not populated

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(placeOfLoad);

        assertTrue(result.isPresent(),
                "Expected a match on identifier fields when location has country name only (no country code value)");
    }

    /**
     * Mirror of the previous test using {@code PlaceOfReceipt} with an alias identifier, matching
     * the second scenario in the sample booking JSON where Switzerland is given only by name.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenCountryNameOnlyWithAliasIdentifier_ShouldMatch() {
        Country countryWithNameOnly = Country.builder()
                .countryName("Switzerland")
                .build();

        Location placeOfReceipt = buildLocation(
                LocationType.PlaceOfReceipt,
                LocationIdentifierType.PartnerAlias,
                "obalias_swiitzerland",
                countryWithNameOnly);

        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfReceipt,
                LocationIdentifierType.PartnerAlias,
                "obalias_swiitzerland",
                null);

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(placeOfReceipt);

        assertTrue(result.isPresent(),
                "Expected a match for PartnerAlias location when country has name only");
    }

    /**
     * When the country field has explicitly-null values for both type and code (as in the sample
     * JSON {@code "countryCodeType":null, "countryCodeValue":null, "countryName":"Switzerland"}),
     * the match must still succeed on identifier fields.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenCountryFieldsExplicitlyNull_ShouldMatch() {
        Country countryWithExplicitNulls = Country.builder()
                .countryCodeType(null)
                .countryCodeValue(null)
                .countryName("Switzerland")
                .build();

        Location location = buildLocation(
                LocationType.PlaceOfReceipt,
                LocationIdentifierType.PartnerAlias,
                "obalias_swiitzerland",
                countryWithExplicitNulls);

        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfReceipt,
                LocationIdentifierType.PartnerAlias,
                "obalias_swiitzerland",
                null);

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(location);

        assertTrue(result.isPresent(),
                "Expected a match when country fields are explicitly null and country name is provided");
    }

    // -----------------------------------------------------------------------
    // Key fix: countryCodeValue present in location but absent in stored info
    // -----------------------------------------------------------------------

    /**
     * This test captures the core defect that was fixed by removing the country-code guard.
     *
     * <p>Before the fix the guard:
     * <pre>
     *   if (result && location.getCountry() != null
     *              && location.getCountry().getCountryCodeValue() != null) {
     *       result = result &amp;&amp; countryCodeValue.equals(countryIdentifierValue);
     *   }
     * </pre>
     * would be entered when the booking location carried a non-null {@code countryCodeValue}
     * (e.g. {@code "AU"}) while the stored {@link LocationAdditionalInfo#getCountryIdentifierValue()}
     * was {@code null}, causing the comparison to return {@code false} and the location to go
     * unmatched — breaking both alias resolution in location enrichment and subscription evaluation
     * for PORT_OF_LOAD (and other location types).
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenCountryCodeInLocationButNullInAdditionalInfo_ShouldMatch() {
        Country countryWithCode = Country.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue("AU")
                .countryName("AUSTRALIA")
                .build();

        Location placeOfDelivery = buildLocation(
                LocationType.PlaceOfDelivery,
                LocationIdentifierType.UNLOC,
                "AUWFD",
                countryWithCode);

        // Simulate stored info where countryIdentifierValue is null
        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfDelivery,
                LocationIdentifierType.UNLOC,
                "AUWFD",
                null); // was causing mismatch under the old guard

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(placeOfDelivery);

        assertTrue(result.isPresent(),
                "Expected a match even when countryCodeValue is in the location but countryIdentifierValue is null in stored info");
    }

    /**
     * Same scenario as above but with a different country code in the stored info to ensure
     * matching is now purely identifier-based regardless of divergent country codes.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenCountryCodesMismatch_ShouldMatchOnIdentifiersOnly() {
        Country countryInBooking = Country.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue("DK")
                .countryName("DENMARK")
                .build();

        Location placeOfLoad = buildLocation(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DK2NK",
                countryInBooking);

        // stored info has a different countryIdentifierValue (e.g. ISO 3-letter or from a legacy format)
        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DK2NK",
                "DNK"); // differs from "DK" in booking

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(placeOfLoad);

        assertTrue(result.isPresent(),
                "Expected a match on identifier fields only; country code differences should not prevent matching");
    }

    // -----------------------------------------------------------------------
    // Negative cases – ensure identifier-level matching is still enforced
    // -----------------------------------------------------------------------

    /**
     * When the identifier value in the booking location differs from the stored info, there must
     * be no match.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenIdentifierValueDiffers_ShouldNotMatch() {
        Location location = buildLocation(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DK2NK",
                null);

        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DEHAM", // different identifier value
                null);

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(location);

        assertFalse(result.isPresent(),
                "Expected no match when identifier values differ");
    }

    /**
     * When the location type in the booking differs from the stored info, there must be no match.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenLocationTypeDiffers_ShouldNotMatch() {
        Location location = buildLocation(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DK2NK",
                null);

        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfDischarge, // different type
                LocationIdentifierType.UNLOC,
                "DK2NK",
                null);

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(location);

        assertFalse(result.isPresent(),
                "Expected no match when location types differ");
    }

    /**
     * When the identifier type in the booking differs from the stored info, there must be no match.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenIdentifierTypeDiffers_ShouldNotMatch() {
        Location location = buildLocation(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.PartnerAlias,
                "DK2NK",
                null);

        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC, // different type
                "DK2NK",
                null);

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(location);

        assertFalse(result.isPresent(),
                "Expected no match when identifier types differ");
    }

    /**
     * Passing a null location must return an empty Optional and must not throw.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenLocationIsNull_ShouldReturnEmpty() {
        LocationAdditionalInfo info = buildLocationAdditionalInfo(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DK2NK",
                null);

        EnrichedAttributes ea = enrichedAttributesWith(info);

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(null);

        assertFalse(result.isPresent(),
                "Expected empty Optional when location is null");
    }

    /**
     * When the stored list is empty the method must return an empty Optional without exceptions.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WhenInfoListIsEmpty_ShouldReturnEmpty() {
        Location location = buildLocation(
                LocationType.PlaceOfLoad,
                LocationIdentifierType.UNLOC,
                "DK2NK",
                null);

        EnrichedAttributes ea = new EnrichedAttributes(); // empty list

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(location);

        assertFalse(result.isPresent(),
                "Expected empty Optional when transactionLocationInfoList is empty");
    }

    /**
     * When multiple infos exist only the one whose identifier fields match the location is returned.
     */
    @Test
    public void getLocationAdditionalInfoForLocation_WithMultipleEntries_ShouldReturnCorrectOne() {
        LocationAdditionalInfo polInfo = buildLocationAdditionalInfo(
                LocationType.PlaceOfLoad, LocationIdentifierType.UNLOC, "DK2NK", null);
        LocationAdditionalInfo podInfo = buildLocationAdditionalInfo(
                LocationType.PlaceOfDischarge, LocationIdentifierType.UNLOC, "AUWFD", null);

        EnrichedAttributes ea = new EnrichedAttributes();
        ea.addTransactionLocationInfo(polInfo);
        ea.addTransactionLocationInfo(podInfo);

        Location polLocation = buildLocation(
                LocationType.PlaceOfLoad, LocationIdentifierType.UNLOC, "DK2NK",
                Country.builder().countryName("DENMARK").build());

        Optional<LocationAdditionalInfo> result = ea.getLocationAdditionalInfoForLocation(polLocation);

        assertTrue(result.isPresent(), "Expected a match to be found");
        assertTrue(result.get() == polInfo,
                "Expected the PlaceOfLoad info to be returned, not PlaceOfDischarge info");
    }
}
