package com.inttra.mercury.common.ilog;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.exception.ERuntime;

// TODO: Auto-generated Javadoc

/**
 * The Enum NIEventType.
 *
 * @author rvk002
 */
public enum NIEventType {

    /**
     * The EXTRACt_ generated.
     */
    EXTRACT_GENERATED(181),

    /**
     * The EXTRACt_ read.
     */
    EXTRACT_READ(182),

    /**
     * The EXTRACt_ transformed.
     */
    EXTRACT_TRANSFORMED(183),

    /**
     * The EXTRACt_ staged.
     */
    EXTRACT_STAGED(184),

    /**
     * The EXTRACt_ sent.
     */
    EXTRACT_SENT(185),

    /**
     * The EXTRAC t_ stag e_ ftp.
     */
    EXTRACT_STAGE_FTP(189),

    /**
     * The EXTRAC t_ rea d_ ftp.
     */
    EXTRACT_PROCESS_FTP(190),

    /**
     * The EXTRAC t_ sen t_ savi.
     */
    EXTRACT_SENT_SAVI(191);


    /**
     * The _id.
     */
    private int _id;

    /**
     * Instantiates a new nI event type.
     *
     * @param id the id
     */
    NIEventType(int id) {

        _id = id;
    }

    /**
     * Resolve.
     *
     * @param code the code
     * @return the nI event type
     */
    public static NIEventType resolve(int code) {

        NIEventType[] st = NIEventType.values();
        for (NIEventType type : st) {
            if (type.getCode() == code)
                return type;
        }

        throw new ERuntime("not valid ilog event type : " + code);

    }

    /**
     * Resolve.
     *
     * @param eventType the severity
     * @return the nI event type
     * @throws EException the e exception
     */
    public static NIEventType resolve(String eventType) throws EException {

        NIEventType f = valueOf(NIEventType.class, eventType);
        if (f == null)
            throw new EException("not a valid ilog Severity string " + eventType);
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
