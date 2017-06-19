package com.inttra.mercury.txtracking.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Created by jva001 on 6/17/2017.
 */
public class Test {

    public  static void main(String[] args){
        String str = "2017-06-16 05:58:31.86";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
        LocalDateTime dateTime = LocalDateTime.parse(str, formatter);

        String str1 = "2017-06-16 05:55:10.15";
        DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
        LocalDateTime dateTime1 = LocalDateTime.parse(str, formatter);

        System.out.println(dateTime.compareTo(dateTime1));
    }
}
