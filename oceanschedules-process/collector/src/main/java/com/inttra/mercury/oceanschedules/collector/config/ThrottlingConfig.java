package com.inttra.mercury.oceanschedules.collector.config;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ThrottlingConfig {


     private int tokenCount;
     private String timeUnit;
     private int interval;



}
