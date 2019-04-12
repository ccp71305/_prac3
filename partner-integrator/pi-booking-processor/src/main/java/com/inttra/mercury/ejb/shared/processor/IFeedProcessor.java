package com.inttra.mercury.ejb.shared.processor;

import com.inttra.mercury.common.EException;

// TODO: Auto-generated Javadoc
/**
 * The Interface IFeedProcessor.
 * @author rvk002
 */
public interface IFeedProcessor {

	public CProcessorVO process(CProcessorVO processorVO) throws EException;
	
}
