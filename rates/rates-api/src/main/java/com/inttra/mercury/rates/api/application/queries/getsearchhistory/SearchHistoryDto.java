package com.inttra.mercury.rates.api.application.queries.getsearchhistory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SearchHistoryDto {
    private Integer globalParticipantId;
    private Integer userId;
    private List<SearchQueryDto> queries;
}
