package com.inttra.mercury.selfservicereportsengine.engine.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@AllArgsConstructor
@Builder
@Slf4j
@Data
public class RequestParameters {

    private List<RequestParameter> requestParameterList;

    private String reportName;

    private String reportShortName;

    private String reportDescription;


    private boolean string2Bool(String val)
    {
        return val.equalsIgnoreCase("true")
                || val.equalsIgnoreCase("y")
                || val.equalsIgnoreCase("1")
                || val.equalsIgnoreCase("t")
                || val.equalsIgnoreCase("yes");
    }

    public boolean getBool(String key, boolean defaultValue)
    {
        String val = getString(key);
        if (val == null)
            return defaultValue;
        else
            return string2Bool(val);
    }

    public boolean getBool(String key)
    {
        return getBool(key, false);
    }

    public boolean getBool(String key, String trueValue)
    {
        return getBool(key, trueValue, false);
    }

    public boolean getBool(String key, String trueValue, boolean defaultValue)
    {
        String val = getString(key);
        if (val == null)
            return defaultValue;
        else
            return val.equalsIgnoreCase(trueValue);
    }

    public Boolean getBool2(String key)
    {
        String val = getString(key);
        if (val != null)
            return string2Bool(val);
        return null;
    }

    public String getString(String key, String defaultValue)
    {
        if(this.requestParameterList == null) {
            throw new IllegalStateException("Request parameters are not yet fetched.");
        }

        RequestParameter requestParameter = this.requestParameterList.stream()
                .filter(requestParam -> key.equalsIgnoreCase(requestParam.getName()))
                .findFirst().orElse(null);
        if(requestParameter != null) {
            return requestParameter.getValue();
        }
        else
        {
            return defaultValue;
        }
    }

    public String getString(String key)
    {
        return getString(key, null);
    }
}
