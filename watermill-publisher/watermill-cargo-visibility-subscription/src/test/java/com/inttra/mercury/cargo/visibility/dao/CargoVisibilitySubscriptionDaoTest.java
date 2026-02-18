package com.inttra.mercury.cargo.visibility.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;


class CargoVisibilitySubscriptionDaoTest {
    @Mock
    private DynamoDBMapper dynamoDBMapper;
    @Mock
    private DynamoDBMapperConfig dynamoDBMapperConfig;

    @InjectMocks
    @Spy
    private CargoVisibilitySubscriptionDao dao;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findLatestSubscriptionByBookingNumber_returnsEmpty_whenBookingNumberIsNull() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber(null, "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBookingNumber_returnsEmpty_whenBookingNumberIsEmpty() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber("", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBookingNumber_returnsEmpty_whenIndexIsNull() {
        doReturn(null).when(dao).findByBookingNumberFromIndex("BN1", "CA20");
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber("BN1", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBookingNumber_returnsEmpty_whenIndexIsEmpty() {
        doReturn(Collections.emptyList()).when(dao).findByBookingNumberFromIndex("BN2", "CA20");
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber("BN2", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBookingNumber_returnsEmpty_whenNoFullObjectsLoaded() {
        CargoVisibilitySubscription keyObj = new CargoVisibilitySubscription();
        keyObj.setHashKey("hash1");
        doReturn(new java.util.ArrayList<>(List.of(keyObj))).when(dao).findByBookingNumberFromIndex("BN3", "CA20");
        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(null);
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber("BN3", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBookingNumber_returnsLatest_whenMultipleObjectsLoaded() {
        Date now = new Date();
        Date later = new Date(now.getTime() + 10000);
        CargoVisibilitySubscription keyObj1 = new CargoVisibilitySubscription();
        keyObj1.setHashKey("hash1");
        CargoVisibilitySubscription keyObj2 = new CargoVisibilitySubscription();
        keyObj2.setHashKey("hash2");
        doReturn(new java.util.ArrayList<>(List.of(keyObj1, keyObj2))).when(dao).findByBookingNumberFromIndex("BN4", "CA20");
        CargoVisibilitySubscription fullObj1 = new CargoVisibilitySubscription();
        fullObj1.setHashKey("hash1");
        fullObj1.setModifiedOn(now);
        CargoVisibilitySubscription fullObj2 = new CargoVisibilitySubscription();
        fullObj2.setHashKey("hash2");
        fullObj2.setModifiedOn(later);
        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(fullObj1);
        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash2")).thenReturn(fullObj2);
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber("BN4", "CA20");
        assertTrue(result.isPresent());
        assertEquals(fullObj2, result.get());
    }

    @Test
    void findLatestSubscriptionByBookingNumber_handlesNullModifiedOn() {
        CargoVisibilitySubscription keyObj1 = new CargoVisibilitySubscription();
        keyObj1.setHashKey("hash1");
        CargoVisibilitySubscription keyObj2 = new CargoVisibilitySubscription();
        keyObj2.setHashKey("hash2");
        doReturn(new java.util.ArrayList<>(List.of(keyObj1, keyObj2))).when(dao).findByBookingNumberFromIndex("BN5", "CA20");
        CargoVisibilitySubscription fullObj1 = new CargoVisibilitySubscription();
        fullObj1.setHashKey("hash1");
        fullObj1.setModifiedOn(null);
        CargoVisibilitySubscription fullObj2 = new CargoVisibilitySubscription();
        fullObj2.setHashKey("hash2");
        fullObj2.setModifiedOn(new Date());
        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(fullObj1);
        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash2")).thenReturn(fullObj2);
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber("BN5", "CA20");
        assertTrue(result.isPresent());
        assertEquals(fullObj2, result.get());
    }

    @Test
    void findByBookingNumberFromIndex_returnsEmptyList_whenBookingNumberIsNullOrEmpty() {
        assertTrue(dao.findByBookingNumberFromIndex(null,"CA20").isEmpty());
        assertTrue(dao.findByBookingNumberFromIndex("", "CA20").isEmpty());
    }

    @Test
    void findByBookingNumberFromIndex_returnsEmptyList_whenCarrierScacIsNull() {
        assertTrue(dao.findByBookingNumberFromIndex("BN123", null).isEmpty());
    }

    @Test
    void findByBookingNumberFromIndex_returnsEmptyList_whenCarrierScacIsEmpty() {
        assertTrue(dao.findByBookingNumberFromIndex("BN123", "").isEmpty());
    }

    @Test
    void findByBookingNumberFromIndex_returnsEmptyList_whenCarrierScacIsWhitespace() {
        assertTrue(dao.findByBookingNumberFromIndex("BN123", "   ").isEmpty());
    }

    @Test
    void findLatestSubscriptionByBookingNumber_returnsEmpty_whenCarrierScacIsNull() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber("BN123", null);
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBookingNumber_returnsEmpty_whenCarrierScacIsEmpty() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBookingNumber("BN123", "");
        assertTrue(result.isEmpty());
    }

    // Tests for findLatestSubscriptionByBillOfLading

    @Test
    void findLatestSubscriptionByBillOfLading_returnsEmpty_whenBillOfLadingIsNull() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBillOfLading(null, "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBillOfLading_returnsEmpty_whenBillOfLadingIsEmpty() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBillOfLading("", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBillOfLading_returnsEmpty_whenIndexIsNull() {
        doReturn(null).when(dao).findByBillOfLadingFromIndex("BL1", "CA20");
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBillOfLading("BL1", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBillOfLading_returnsEmpty_whenIndexIsEmpty() {
        doReturn(Collections.emptyList()).when(dao).findByBillOfLadingFromIndex("BL2", "CA20");
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBillOfLading("BL2", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBillOfLading_returnsEmpty_whenNoFullObjectsLoaded() {
        CargoVisibilitySubscription keyObj = new CargoVisibilitySubscription();
        keyObj.setHashKey("hash1");
        doReturn(new java.util.ArrayList<>(List.of(keyObj))).when(dao).findByBillOfLadingFromIndex("BL3", "CA20");
        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(null);
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBillOfLading("BL3", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBillOfLading_returnsLatest_whenMultipleObjectsLoaded() {
        Date now = new Date();
        Date later = new Date(now.getTime() + 10000);
        CargoVisibilitySubscription keyObj1 = new CargoVisibilitySubscription();
        keyObj1.setHashKey("hash1");
        CargoVisibilitySubscription keyObj2 = new CargoVisibilitySubscription();
        keyObj2.setHashKey("hash2");
        doReturn(new java.util.ArrayList<>(List.of(keyObj1, keyObj2))).when(dao).findByBillOfLadingFromIndex("BL4", "CA20");
        CargoVisibilitySubscription fullObj1 = new CargoVisibilitySubscription();
        fullObj1.setHashKey("hash1");
        fullObj1.setModifiedOn(now);
        CargoVisibilitySubscription fullObj2 = new CargoVisibilitySubscription();
        fullObj2.setHashKey("hash2");
        fullObj2.setModifiedOn(later);
        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash1")).thenReturn(fullObj1);
        when(dynamoDBMapper.load(CargoVisibilitySubscription.class, "hash2")).thenReturn(fullObj2);
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBillOfLading("BL4", "CA20");
        assertTrue(result.isPresent());
        assertEquals(fullObj2, result.get());
    }

    @Test
    void findLatestSubscriptionByBillOfLading_returnsEmpty_whenCarrierScacIsNull() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBillOfLading("BL123", null);
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscriptionByBillOfLading_returnsEmpty_whenCarrierScacIsEmpty() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscriptionByBillOfLading("BL123", "");
        assertTrue(result.isEmpty());
    }

    @Test
    void findByBillOfLadingFromIndex_returnsEmptyList_whenBillOfLadingIsNullOrEmpty() {
        assertTrue(dao.findByBillOfLadingFromIndex(null, "CA20").isEmpty());
        assertTrue(dao.findByBillOfLadingFromIndex("", "CA20").isEmpty());
    }

    @Test
    void findByBillOfLadingFromIndex_returnsEmptyList_whenCarrierScacIsNull() {
        assertTrue(dao.findByBillOfLadingFromIndex("BL123", null).isEmpty());
    }

    @Test
    void findByBillOfLadingFromIndex_returnsEmptyList_whenCarrierScacIsEmpty() {
        assertTrue(dao.findByBillOfLadingFromIndex("BL123", "").isEmpty());
    }

    @Test
    void findByBillOfLadingFromIndex_returnsEmptyList_whenCarrierScacIsWhitespace() {
        assertTrue(dao.findByBillOfLadingFromIndex("BL123", "   ").isEmpty());
    }

    // Tests for findLatestSubscription (wrapper method)

    @Test
    void findLatestSubscription_returnsEmpty_whenBothParametersAreNull() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription(null, null, "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscription_returnsEmpty_whenBothParametersAreEmpty() {
        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription("", "", "CA20");
        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscription_returnsBookingNumberResult_whenBookingNumberFound() {
        CargoVisibilitySubscription expected = new CargoVisibilitySubscription();
        expected.setHashKey("hash1");
        expected.setCarrierBookingNumber("BN123");

        doReturn(Optional.of(expected)).when(dao).findLatestSubscriptionByBookingNumber("BN123", "CA20");

        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription("BN123", "BL456", "CA20");

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    void findLatestSubscription_fallsBackToBillOfLading_whenBookingNumberNotFound() {
        CargoVisibilitySubscription expected = new CargoVisibilitySubscription();
        expected.setHashKey("hash2");
        expected.setBillOfLadingNumber("BL456");

        doReturn(Optional.empty()).when(dao).findLatestSubscriptionByBookingNumber("BN123", "CA20");
        doReturn(Optional.of(expected)).when(dao).findLatestSubscriptionByBillOfLading("BL456", "CA20");

        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription("BN123", "BL456", "CA20");

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    void findLatestSubscription_usesBillOfLading_whenBookingNumberIsNull() {
        CargoVisibilitySubscription expected = new CargoVisibilitySubscription();
        expected.setHashKey("hash2");
        expected.setBillOfLadingNumber("BL456");

        doReturn(Optional.of(expected)).when(dao).findLatestSubscriptionByBillOfLading("BL456", "CA20");

        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription(null, "BL456", "CA20");

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    void findLatestSubscription_usesBillOfLading_whenBookingNumberIsEmpty() {
        CargoVisibilitySubscription expected = new CargoVisibilitySubscription();
        expected.setHashKey("hash2");
        expected.setBillOfLadingNumber("BL456");

        doReturn(Optional.of(expected)).when(dao).findLatestSubscriptionByBillOfLading("BL456", "CA20");

        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription("", "BL456", "CA20");

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    void findLatestSubscription_returnsEmpty_whenBothSearchesFail() {
        doReturn(Optional.empty()).when(dao).findLatestSubscriptionByBookingNumber("BN123", "CA20");
        doReturn(Optional.empty()).when(dao).findLatestSubscriptionByBillOfLading("BL456", "CA20");

        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription("BN123", "BL456", "CA20");

        assertTrue(result.isEmpty());
    }

    @Test
    void findLatestSubscription_onlyUsesBookingNumber_whenBillOfLadingIsNull() {
        CargoVisibilitySubscription expected = new CargoVisibilitySubscription();
        expected.setHashKey("hash1");
        expected.setCarrierBookingNumber("BN123");

        doReturn(Optional.of(expected)).when(dao).findLatestSubscriptionByBookingNumber("BN123", "CA20");

        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription("BN123", null, "CA20");

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    void findLatestSubscription_onlyUsesBookingNumber_whenBillOfLadingIsEmpty() {
        CargoVisibilitySubscription expected = new CargoVisibilitySubscription();
        expected.setHashKey("hash1");
        expected.setCarrierBookingNumber("BN123");

        doReturn(Optional.of(expected)).when(dao).findLatestSubscriptionByBookingNumber("BN123", "CA20");

        Optional<CargoVisibilitySubscription> result = dao.findLatestSubscription("BN123", "", "CA20");

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }
}
