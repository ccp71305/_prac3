package com.inttra.mercury.manage.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class GeographyFileDetail {

    private Integer totalCount;

    private Integer resultsCount;

    List<GeographyFileDetails> results;
}
