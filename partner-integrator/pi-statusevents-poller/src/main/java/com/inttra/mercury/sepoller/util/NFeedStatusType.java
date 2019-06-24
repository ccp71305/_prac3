/**
 *
 */
package com.inttra.mercury.sepoller.util;

/**
 * @author ini002
 * FEED_STATUS_TYPE enum
 */
public enum NFeedStatusType {

    SUBMITTED(1),

    COMPLETED(2),

    ERROR(3),

    CANCELLED(4),

    IN_PROCESS(5),

    ON_HOLD(6);

    private int _status;

    private NFeedStatusType(int status) {
        this._status = status;
    }

    /**
     * Resolve using feed status type id.
     *
     * @param id the feed status type
     * @return feed status type enum
     */
    public static NFeedStatusType resolve(int id) {
        NFeedStatusType[] values = NFeedStatusType.values();
        for (NFeedStatusType type : values) {
            if (type.getStatusId() == id)
                return type;
        }

        throw new RuntimeException("not valid Feed Status Type : " + id);

    }

    /**
     * Resolve.
     *
     * @param feedStatusType the feed status type
     */
    public static NFeedStatusType resolve(String feedStatusType) throws Exception {
        NFeedStatusType type = valueOf(NFeedStatusType.class, feedStatusType);
        if (type == null)
            throw new Exception("not a valid Feed status Type string " + feedStatusType);
        return type;
    }

    public int getStatusId() {
        return _status;
    }
}
