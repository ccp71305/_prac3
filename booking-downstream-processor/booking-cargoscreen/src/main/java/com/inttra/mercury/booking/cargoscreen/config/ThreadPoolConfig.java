package com.inttra.mercury.booking.cargoscreen.config;

import lombok.Data;

@Data
public class ThreadPoolConfig {
    int threads;
    int maximumTasks;
}
