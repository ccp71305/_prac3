package com.inttra.mercury.rates.api.application.queries.getsearchhistory;

import com.inttra.mercury.rates.api.infrastructure.application.Query;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetSearchHistoryQuery implements Query<SearchHistoryDto> {
    private RateOwnerContext rateOwnerContext;
}
