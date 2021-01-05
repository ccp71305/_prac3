package com.inttra.mercury.visibility.config;

import lombok.Data;

@Data
public class ThreadPoolConfig {
    int threads;
    int maximumTasks;
}
