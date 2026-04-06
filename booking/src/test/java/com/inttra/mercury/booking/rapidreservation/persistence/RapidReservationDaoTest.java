package com.inttra.mercury.booking.rapidreservation.persistence;

import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
public class RapidReservationDaoTest {

    DatabaseRepository<RapidReservation, DefaultCompositeKey<String, String>> repository;
    RapidReservationDao rapidReservationDao;

    @BeforeEach
    public void setUp() throws Exception {

        repository = mock(DatabaseRepository.class);

        when(repository.query(any(DefaultQuerySpec.class)))
            .thenReturn(Collections.singletonList(getRapidReservation()));
        when(repository.findById(any(DefaultCompositeKey.class)))
            .thenReturn(Optional.of(getRapidReservation()));
        when(repository.save(any(RapidReservation.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        when(repository.update(any(RapidReservation.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        rapidReservationDao = new RapidReservationDao(repository);
    }
    
    @Test
    public void testFindByInttraCompanyId() {
        String inttraCompanyId = "inttraCompanyId";
        List<RapidReservation> result = rapidReservationDao.findByInttraCompanyId(inttraCompanyId);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("inttraCompanyId", result.get(0).getInttraCompanyId());
    }
    
    @Test
    public void testFindByInttraCompanyId_Name() {
        String inttraCompanyId = "inttraCompanyId";
        String name = "name";
        assertDoesNotThrow(() -> {
           rapidReservationDao.findByInttraCompanyId_Name(inttraCompanyId, name).orElse(null);
        });
       
    }
    
    @Test
    public void testUpdateRapidReservation() {
        RapidReservation rapidReservation = getRapidReservation();
        assertDoesNotThrow(() -> {
            rapidReservationDao.update(rapidReservation);
        });
    }

    private RapidReservation getRapidReservation() {
        RapidReservation rapidReservation = new RapidReservation();
        rapidReservation.setInttraCompanyId("inttraCompanyId");
        rapidReservation.setName("name");
        
        return rapidReservation;
    }
}
