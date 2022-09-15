package com.inttra.mercury.oceanschedules.process.common.threading.model;

import lombok.Data;

@Data
public class ThreadPoolConfig {
    int threadCount;
    int maximumTasks;
    long keepThreadAliveAfterExecutionInSeconds;
}
