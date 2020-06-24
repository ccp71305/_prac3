package com.inttra.mercury.reportbridge.common;

import com.amazonaws.services.sqs.model.Message;

import java.util.List;
import java.util.concurrent.Future;
import java.util.function.Consumer;

public interface FeedProcessorTask {
    Future<?> process(List<Message> messages, Consumer<Message> successCallback);

    String getName();
}
