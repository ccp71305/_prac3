package com.inttra.mercury.common.listener.mq;

public interface IJMSConstants {

    public static final int CORRELATION_ID_LENGTH = 24;

    public static final String TOPIC_NAME = "topic_name";
    public static final String CONN_TRANSACTED = "transacted";
    public static final String CONN_ACKNOWLEDGE = "acknowledge";
    public static final String CONN_BROKER = "broker_manager_name";
    public static final String CONN_NAME = "name";
    public static final String CONN_QMGR_NAME = "queue_manager_name";
    public static final String CONN_HOST = "host";
    public static final String CONN_PORT = "port";
    public static final String CONN_CHANNEL = "channel";
    public static final String CONN_CCID = "ccid";

    public static final int DEFAULT_BACKOUT_THRESHOLD = 3;
    public static final String DEFAULT_BACKOUT_QUEUE_NAME = "DEAD_LETTER_QUEUE";

    public static final int DEFAULT_WAIT_TIME = 20;

    public static final String Q_WAIT_TIME = "wait_time";

    public static final String M_CHARACTERSET = "character_set";
    public static final String M_ENCODING = "encoding";
    public static final String M_EXPIRY = "expiry";
    public static final String M_FORMAT = "format";
    public static final String M_FLAGS = "flags";
    public static final String M_TYPE = "type";
    public static final String M_PERSISTENCE = "persistence";
    public static final String M_PRIORITY = "priority";

    public static final String MESSAGE_SELECTOR = "message_selector";

}
