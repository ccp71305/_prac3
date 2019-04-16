package com.inttra.mercury.common.ilog;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.ERuntime;


// TODO: Auto-generated Javadoc

/**
 * The Enum NDataFeedType.
 *
 * @author RVK002
 */

public enum NDataFeedSubType {

    /**
     * The Status Events.
     */
    SE(1),
    /**
     * The Shipping Instruction.
     */
    SI(2),
    /**
     * The BOOKING Request.
     */
    BOOKING_CUSTOMER(3),

    /**
     * The BOOKING CONFIRM.
     */
    BOOKING_CARRIER(4),

    /**
     * The MASTER data.
     */
    GEOGRAPHY(5),

    /**
     * The ALERT.
     */
    BKNTR18(6),

    /**
     * The BUSINES s_ partnership.
     */
    BUSINESS_PARTNERSHIP(7),

    /**
     * The USER.
     */
    USER(8),

    /**
     * The COMPANY.
     */

    COMPANY(9),

    /**
     * The SO Request.
     */
    SO_CUSTOMER(10);


    /**
     * The _id.
     */
    private int _id;


    /**
     * Instantiates a new n data feed type.
     *
     * @param id the id
     */
    NDataFeedSubType(int id) {
        _id = id;
    }

    /**
     * Resolve.
     *
     * @param code the code
     * @return the n data feed type
     */
    public static NDataFeedSubType resolve(int code) {
        NDataFeedSubType[] st = NDataFeedSubType.values();
        for (NDataFeedSubType type : st) {
            if (type.getCode() == code)
                return type;
        }

        throw new ERuntime("not valid data Feed Type : " + code);

    }

    /**
     * Resolve.
     *
     * @param dataFeedType the data feed type
     * @return the n data feed type
     * @throws EException the e exception
     */
    public static NDataFeedSubType resolve(String dataFeedType) throws EException {
        NDataFeedSubType f = valueOf(NDataFeedSubType.class, dataFeedType);
        if (f == null)
            throw new EException("not a valid data Feed Type string " + dataFeedType);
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