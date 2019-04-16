package com.inttra.mercury.common.ilog;


/**
 * The Enum NDataFeedType.
 *
 * @author RVK002
 */

public enum NDataFeedType {


    /**
     * The BOOKING.
     */
    BOOKING(1),

    /**
     * The SI.
     */

    SI(2),

    /**
     * The SE.
     */
    SE(3),

    /**
     * The MASTER data.
     */
    MASTER_DATA(4),

    /**
     * The ALERT.
     */
    ALERT(5);


    /**
     * The _id.
     */
    private int _id;


    /**
     * Instantiates a new n data feed type.
     *
     * @param id the id
     */
    NDataFeedType(int id) {
        _id = id;
    }

    /**
     * Resolve.
     *
     * @param code the code
     * @return the n data feed type
     */
    public static NDataFeedType resolve(int code) {
        NDataFeedType[] st = NDataFeedType.values();
        for (NDataFeedType type : st) {
            if (type.getCode() == code)
                return type;
        }

        throw new RuntimeException("not valid data Feed Type : " + code);

    }

    /**
     * Resolve.
     *
     * @param dataFeedType the data feed type
     * @return the n data feed type
     * @throws RuntimeException the e exception
     */
    public static NDataFeedType resolve(String dataFeedType) {
        NDataFeedType f = valueOf(NDataFeedType.class, dataFeedType);
        if (f == null)
            throw new RuntimeException("not a valid data Feed Type string " + dataFeedType);
        return f;
    }

    /**
     * Gets the code.
     *
     * @return the code
     */
    public int getCode() {
        return _id;
    }

}
