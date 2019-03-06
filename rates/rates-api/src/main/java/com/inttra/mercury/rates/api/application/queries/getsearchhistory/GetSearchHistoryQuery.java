package com.inttra.mercury.rates.api.application.queries.getsearchhistory;

import com.inttra.mercury.rates.api.infrastructure.application.Query;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GetSearchHistoryQuery implements Query<SearchHistoryDto> {
    private RateOwnerContext rateOwnerContext;
}
