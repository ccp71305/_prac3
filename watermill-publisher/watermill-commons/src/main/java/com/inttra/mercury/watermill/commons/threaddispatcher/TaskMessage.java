package com.inttra.mercury.watermill.commons.threaddispatcher;

import com.amazonaws.services.sqs.model.Message;

public class TaskMessage {
    private Message message = null;
    private String url = null;

    public TaskMessage(Message message, String url) {
        this.message = message;
        this.url = url;
    }

    public Message getMessage() {
        return message;
    }

    public void setMessage(Message message) {
        this.message = message;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
