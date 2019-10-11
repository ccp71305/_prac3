package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.glv.ExportAdapterForGLV;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ExportAdapterFactory  implements Serializable {

    private final Map<String, ExportAdapter> adapterMap;
    private final DefaultExportAdapter defaultExportAdapter;

    @Inject
    public ExportAdapterFactory(DefaultExportAdapter defaultExportAdapter,
                                ExportAdapterForAgility exportAdapterForAgility,
                                ExportAdapterForCng exportAdapterForCng,
                                ExportAdapterForGLV exportAdapterForGLV) {
        this.defaultExportAdapter = defaultExportAdapter;
        adapterMap = new HashMap<>();
        adapterMap.put("ExportAdapterForAgility".toLowerCase(), exportAdapterForAgility);
        adapterMap.put("ExportAdapterForCng".toLowerCase(), exportAdapterForCng);
        adapterMap.put("DefaultExportAdapter".toLowerCase(), defaultExportAdapter);
        adapterMap.put("ExportAdapterForGLV".toLowerCase(), exportAdapterForGLV);
    }

    public ExportAdapter getAdapter(String adapterClassName) {
        ExportAdapter adapter = null;
        if (adapterClassName != null) {
            adapter = adapterMap.get(adapterClassName.toLowerCase());
            if (adapter == null) {
                log.error("Unknown export adapter name was provided: {}. Using default adapter", adapterClassName);
            }
        }
        if (adapter == null) {
            adapter = this.defaultExportAdapter;
        }
        return adapter;
    }

    public boolean isValidAdapter(String adapterClassName) {
        return adapterClassName == null || adapterMap.containsKey(adapterClassName.toLowerCase());
    }
}
