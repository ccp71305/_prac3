package com.inttra.mercury.txtracking.resources;

import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.GetWorkflowDetailsRequest;
import com.inttra.mercury.txtracking.service.TxTrackingService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.PathSegment;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class TxTrackingResourceTest {
    @Mock
    private TxTrackingService service;
    @InjectMocks
    private TxTrackingResource resource;

    @Test
    public void shouldInvokeServiceOnGetWorkflowDetails() {
        resource.getWorkflowDetails("test");
        Mockito.verify(service).getWorkflowDetails(any(GetWorkflowDetailsRequest.class));
    }

    @Test(expected = TxTrackingException.class)
    public void invalidModuleType() {
        resource.searchByModuleType("test", null);
    }

    @Test
    public void validModuleType() {
        MultivaluedHashMap<String, String> queryParams = new MultivaluedHashMap<>();
        UriInfo uriInfo = new UriInfo() {
            @Override
            public String getPath() {
                return null;
            }

            @Override
            public String getPath(boolean b) {
                return null;
            }

            @Override
            public List<PathSegment> getPathSegments() {
                return null;
            }

            @Override
            public List<PathSegment> getPathSegments(boolean b) {
                return null;
            }

            @Override
            public URI getRequestUri() {
                return null;
            }

            @Override
            public UriBuilder getRequestUriBuilder() {
                return null;
            }

            @Override
            public URI getAbsolutePath() {
                return null;
            }

            @Override
            public UriBuilder getAbsolutePathBuilder() {
                return null;
            }

            @Override
            public URI getBaseUri() {
                return null;
            }

            @Override
            public UriBuilder getBaseUriBuilder() {
                return null;
            }

            @Override
            public MultivaluedMap<String, String> getPathParameters() {
                return null;
            }

            @Override
            public MultivaluedMap<String, String> getPathParameters(boolean b) {
                return null;
            }

            @Override
            public MultivaluedMap<String, String> getQueryParameters() {
                return queryParams;
            }

            @Override
            public MultivaluedMap<String, String> getQueryParameters(boolean b) {
                return queryParams;
            }

            @Override
            public List<String> getMatchedURIs() {
                return null;
            }

            @Override
            public List<String> getMatchedURIs(boolean b) {
                return null;
            }

            @Override
            public List<Object> getMatchedResources() {
                return null;
            }

            @Override
            public URI resolve(URI uri) {
                return null;
            }

            @Override
            public URI relativize(URI uri) {
                return null;
            }
        };
        ModuleType moduleType = ModuleType.ContainerEvent;
        resource.searchByModuleType(moduleType.getCode(), uriInfo);
        Mockito.verify(service).performModuleSearch(moduleType, queryParams);
    }
}

