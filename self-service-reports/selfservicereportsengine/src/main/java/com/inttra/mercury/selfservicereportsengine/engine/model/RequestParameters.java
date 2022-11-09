package com.inttra.mercury.selfservicereportsengine.engine.model;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.DEFAULT_PARAM_DATE_ONLY_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAM_DATE_TIME_FORMAT;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Slf4j
@Data
public class RequestParameters {


    private static final DateTimeFormatter PARAM_DATE_TIME_FORMATTER = DateTimeFormat.forPattern(PARAM_DATE_TIME_FORMAT);
    private static final DateTimeFormatter DEFAULT_PARAM_DATE_ONLY_FORMATTER = DateTimeFormat.forPattern(DEFAULT_PARAM_DATE_ONLY_FORMAT);

    private List<RequestParameter> requestParameterList;

    private String reportName;

    private String reportShortName;

    private String reportDescription;

    private Long requestId;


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
        validate();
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

    public DateRange getDateRange(DateRangeName dateRangeName) {
        return DateRange.builder()
                .startDate(getDateTime(dateRangeName.getStartName()))
                .endDate(getDateTime(dateRangeName.getEndName()))
                .build();
    }

    private DateTime getDateTime(String key) {
        return getDateTime(key, DateTime.now().minusYears(4));
    }

    private DateTime getDateTime(String key, DateTime defaultValue) {
        String dateTimeStr = getString(key);
        if (Strings.isNullOrEmpty(dateTimeStr)) {
            return defaultValue;
            //FOR ION-2051 End date Issue in SSR Templates
        } else if(dateTimeStr.equalsIgnoreCase(Parameter.PARAM_VALUE_ANY)){
            return DateTime.now();
        }

        return dateTimeStr.contains(":") ? PARAM_DATE_TIME_FORMATTER.parseDateTime(dateTimeStr)
                : DEFAULT_PARAM_DATE_ONLY_FORMATTER.parseDateTime(dateTimeStr);
    }

    public List<String> getStringCollection(String key) {
       validate();
        List<String> collection =  this.requestParameterList.stream()
                .filter(requestParam -> key.equalsIgnoreCase(requestParam.getName()))
                .filter(Objects::nonNull)
                .map(RequestParameter::getValue)
                .filter(val -> !Strings.isNullOrEmpty(val))
                .collect(Collectors.toList());
        return collection.size() == 1 && collection.contains(Parameter.PARAM_VALUE_ANY) ? Collections.emptyList() : collection;
    }

    public List<Long> getLongCollection(String key) {
        validate();
        return getStringCollection(key)
                .stream()
                .map(val -> Long.valueOf(val))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<Integer> getIntegerCollection(String key) {
        validate();
        return getStringCollection(key)
                .stream()
                .map(val -> Integer.valueOf(val))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private void validate() {
        if(this.requestParameterList == null) {
            throw new IllegalStateException("Request parameters are not yet fetched.");
        }
    }

    public String getStringDate(String key){
            String val = getString(key, null);
            if(StringUtils.isNotBlank(val) && Parameter.PARAM_VALUE_ANY.equals(val)){
                val = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            }
            return val;
    }
}
