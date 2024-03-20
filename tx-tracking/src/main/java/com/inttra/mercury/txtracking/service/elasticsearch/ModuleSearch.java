package com.inttra.mercury.txtracking.service.elasticsearch;

import com.inttra.mercury.txtracking.model.GetWorkflowsResult;

import jakarta.ws.rs.core.MultivaluedMap;

public interface ModuleSearch {
    GetWorkflowsResult getSearchResults(MultivaluedMap<String, String> queryParams);
}
