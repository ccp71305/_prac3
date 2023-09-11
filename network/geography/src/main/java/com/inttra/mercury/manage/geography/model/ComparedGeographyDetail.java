package com.inttra.mercury.manage.geography.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComparedGeographyDetail {

    private GeographyStagingDetail stagingDetail;

    private GeographyStagingDetail masterDetail;
}
