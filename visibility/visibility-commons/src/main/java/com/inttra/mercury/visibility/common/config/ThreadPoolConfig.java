package com.inttra.mercury.visibility.common.config;

import lombok.Data;

@Data
public class ThreadPoolConfig {
    int threads;
    int maximumTasks;
}
