package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

public class ComponentComparator implements Comparator<Component> {
    @Override
    public int compare(Component component1, Component component2) {
        if (component1.getStartTimestamp() == null || component2.getStartTimestamp() == null) {
            return 0;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
        LocalDateTime dateTime1 = LocalDateTime.parse(component1.getStartTimestamp(), formatter);
        LocalDateTime dateTime2 = LocalDateTime.parse(component2.getStartTimestamp(), formatter);
        return dateTime1.compareTo(dateTime2);
    }
}
