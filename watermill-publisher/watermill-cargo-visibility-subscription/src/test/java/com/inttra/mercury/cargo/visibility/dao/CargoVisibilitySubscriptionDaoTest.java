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
}
