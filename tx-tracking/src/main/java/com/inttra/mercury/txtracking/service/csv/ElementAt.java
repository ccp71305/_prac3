package com.inttra.mercury.txtracking.service.csv;

import org.supercsv.cellprocessor.CellProcessorAdaptor;
import org.supercsv.cellprocessor.ift.CellProcessor;
import org.supercsv.util.CsvContext;
import java.util.List;

public class ElementAt extends CellProcessorAdaptor {

    private final int index;


    public ElementAt(int index, CellProcessor next) {
        super(next);
        this.index = index;
    }


    public Object execute(Object value, CsvContext context) {
        validateInputNotNull(value, context);
        Object element = ((List<?>) value).get(index);
        return next.execute(element, context);
    }

}
