package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.persistence.userData.model.LocationSearch;
import com.inttra.mercury.oceanschedules.service.RecentSearchService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecentSearchResourceTest {

    @Mock
    private RecentSearchService recentSearchService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private User user;

    private RecentSearchResource recentSearchResource;

    @BeforeEach
    void setUp() {
        recentSearchResource = new RecentSearchResource(recentSearchService);
    }

    @Test
    void testGet_Success() throws IOException {
        Integer userId = 12345;
        List<LocationSearch> expectedList = new ArrayList<>();
        LocationSearch search1 = LocationSearch.builder()
                .originPort("USLAX")
                .destinationPort("CNSHA")
                .build();
        LocationSearch search2 = LocationSearch.builder()
                .originPort("USNYC")
                .destinationPort("NLRTM")
                .build();
        expectedList.add(search1);
        expectedList.add(search2);

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        when(recentSearchService.getRecentSearch(userId)).thenReturn(expectedList);

        Response response = recentSearchResource.get(securityContext);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        assertEquals(expectedList, response.getEntity());
    }

    @Test
    void testGet_EmptyList() throws IOException {
        Integer userId = 12345;
        List<LocationSearch> emptyList = new ArrayList<>();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        when(recentSearchService.getRecentSearch(userId)).thenReturn(emptyList);

        Response response = recentSearchResource.get(securityContext);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        assertTrue(((List<?>) response.getEntity()).isEmpty());
    }

    @Test
    void testGet_ThrowsIOException() throws IOException {
        Integer userId = 12345;

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        when(recentSearchService.getRecentSearch(userId)).thenThrow(new IOException("Test IO Exception"));

        assertThrows(MercuryOSServiceException.class, () -> recentSearchResource.get(securityContext));
    }

    @Test
    void testGet_VerifiesSecurityContext() throws IOException {
        Integer userId = 12345;

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        when(recentSearchService.getRecentSearch(userId)).thenReturn(new ArrayList<>());

        recentSearchResource.get(securityContext);

        verify(securityContext).getUserPrincipal();
        verify(user).getUserId();
    }

    @Test
    void testSave_Success() throws IOException {
        Integer userId = 12345;
        LocationSearch locationSearch = LocationSearch.builder()
                .originPort("USLAX")
                .destinationPort("CNSHA")
                .build();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(recentSearchService).saveRecentLocationSearch(any(LocationSearch.class), eq(userId));

        Response response = recentSearchResource.save(securityContext, locationSearch);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        ArgumentCaptor<LocationSearch> captor = ArgumentCaptor.forClass(LocationSearch.class);
        verify(recentSearchService).saveRecentLocationSearch(captor.capture(), eq(userId));
        assertNotNull(captor.getValue().getUpdateTimestamp());
    }

    @Test
    void testSave_SetsUpdateTimestamp() throws IOException {
        Integer userId = 12345;
        LocationSearch locationSearch = LocationSearch.builder()
                .originPort("USLAX")
                .destinationPort("CNSHA")
                .build();

        Date beforeCall = new Date();
        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(recentSearchService).saveRecentLocationSearch(any(LocationSearch.class), eq(userId));

        recentSearchResource.save(securityContext, locationSearch);
        Date afterCall = new Date();

        ArgumentCaptor<LocationSearch> captor = ArgumentCaptor.forClass(LocationSearch.class);
        verify(recentSearchService).saveRecentLocationSearch(captor.capture(), eq(userId));
        Date timestamp = captor.getValue().getUpdateTimestamp();
        assertNotNull(timestamp);
        assertTrue(timestamp.compareTo(beforeCall) >= 0 && timestamp.compareTo(afterCall) <= 0);
    }

    @Test
    void testSave_ThrowsIOException() throws IOException {
        Integer userId = 12345;
        LocationSearch locationSearch = LocationSearch.builder()
                .originPort("USLAX")
                .build();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doThrow(new IOException("Test IO Exception"))
                .when(recentSearchService).saveRecentLocationSearch(any(LocationSearch.class), eq(userId));

        assertThrows(MercuryOSServiceException.class,
                () -> recentSearchResource.save(securityContext, locationSearch));
    }

    @Test
    void testSave_VerifiesSecurityContext() throws IOException {
        Integer userId = 12345;
        LocationSearch locationSearch = LocationSearch.builder()
                .originPort("USLAX")
                .build();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(recentSearchService).saveRecentLocationSearch(any(LocationSearch.class), eq(userId));

        recentSearchResource.save(securityContext, locationSearch);

        verify(securityContext).getUserPrincipal();
        verify(user).getUserId();
    }

    @Test
    void testSave_WithCompleteLocationSearch() throws IOException {
        Integer userId = 12345;
        LocationSearch locationSearch = LocationSearch.builder()
                .originPort("USLAX")
                .destinationPort("CNSHA")
                .scacs(Set.of("MAEU", "MSCU"))
                .directOnly(true)
                .build();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(recentSearchService).saveRecentLocationSearch(any(LocationSearch.class), eq(userId));

        Response response = recentSearchResource.save(securityContext, locationSearch);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        ArgumentCaptor<LocationSearch> captor = ArgumentCaptor.forClass(LocationSearch.class);
        verify(recentSearchService).saveRecentLocationSearch(captor.capture(), eq(userId));
        assertEquals(Set.of("MAEU", "MSCU"), captor.getValue().getScacs());
    }

    @Test
    void testSave_UpdatesExistingTimestamp() throws IOException {
        Integer userId = 12345;
        Date oldTimestamp = new Date(System.currentTimeMillis() - 10000);
        LocationSearch locationSearch = LocationSearch.builder()
                .originPort("USLAX")
                .updateTimestamp(oldTimestamp)
                .build();

        when(securityContext.getUserPrincipal()).thenReturn(user);
        when(user.getUserId()).thenReturn(userId);
        doNothing().when(recentSearchService).saveRecentLocationSearch(any(LocationSearch.class), eq(userId));

        recentSearchResource.save(securityContext, locationSearch);

        ArgumentCaptor<LocationSearch> captor = ArgumentCaptor.forClass(LocationSearch.class);
        verify(recentSearchService).saveRecentLocationSearch(captor.capture(), eq(userId));
        Date newTimestamp = captor.getValue().getUpdateTimestamp();
        assertTrue(newTimestamp.after(oldTimestamp));
    }
}
