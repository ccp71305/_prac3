package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

public class ComponentComparator implements Comparator{
    @Override
    public int compare(Object o1, Object o2) {
        Component component1 = (Component)o1;
        Component component2 = (Component)o1;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
        LocalDateTime dateTime1 = LocalDateTime.parse(component1.getStartTimestamp(), formatter);
        LocalDateTime dateTime2 = LocalDateTime.parse(component2.getStartTimestamp(), formatter);
        return dateTime1.compareTo(dateTime2);
    }
}
