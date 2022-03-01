package com.inttra.mercury.txtracking.service.csv;

import com.inttra.mercury.txtracking.model.VisibilityOutbound;
import org.supercsv.cellprocessor.CellProcessorAdaptor;
import org.supercsv.util.CsvContext;

public class ParseContainerEventCreationDatetime extends CellProcessorAdaptor {

    @Override
    public Object execute(Object value, CsvContext csvContext) {
        validateInputNotNull(value, csvContext);
        return ((VisibilityOutbound) value).getContainerEventOutboundCreateDate();
    }
}
