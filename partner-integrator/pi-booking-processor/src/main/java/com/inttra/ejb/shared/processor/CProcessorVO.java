/**
 * 
 */
package com.inttra.ejb.shared.processor;

import com.inttra.shared.ilog.NDataFeedSubType;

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
