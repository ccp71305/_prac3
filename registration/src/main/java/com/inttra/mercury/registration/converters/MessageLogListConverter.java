package com.inttra.mercury.registration.converters;

import com.inttra.mercury.registration.model.MessageLog;

public class MessageLogListConverter extends JacksonListConverter<MessageLog>{
    public MessageLogListConverter() {
        super(MessageLog.class);
    }
}

