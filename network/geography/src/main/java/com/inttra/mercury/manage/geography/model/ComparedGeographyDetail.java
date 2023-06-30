package com.inttra.mercury.manage.geography.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ComparedGeographyDetail {

    private GeographyStagingDetail stagingDetail;

    private GeographyStagingDetail masterDetail;
}
