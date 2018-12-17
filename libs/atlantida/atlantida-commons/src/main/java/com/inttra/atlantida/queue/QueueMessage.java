package com.inttra.atlantida.queue;

import org.immutables.value.Value;

import javax.annotation.Nullable;

@Value.Modifiable
@Value.Immutable
public interface QueueMessage {
    String getBody();

    @Nullable
    String getReceiptHandle();
}
