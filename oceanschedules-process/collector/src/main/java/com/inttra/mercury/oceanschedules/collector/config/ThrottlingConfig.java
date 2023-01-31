package com.inttra.mercury.oceanschedules.collector.config;


import lombok.Data;

@Data
public class ThrottlingConfig {


     private int tokenCount;
     private String timeUnit;
     private int interval;



}
