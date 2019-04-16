/**
 *
 */
package com.inttra.mercury.common.processor;

import com.inttra.mercury.common.ilog.NDataFeedSubType;

/**
 * @author ini002
 * Proceesor Value Object. Every Value Objects passed to the IFeedProcessor  should implement this class
 */
public class CProcessorVO {
    NDataFeedSubType proceesorType;

    public CProcessorVO(NDataFeedSubType proceesorType) {
        this.proceesorType = proceesorType;
    }

    public NDataFeedSubType getProceesorType() {
        return proceesorType;
    }
}
