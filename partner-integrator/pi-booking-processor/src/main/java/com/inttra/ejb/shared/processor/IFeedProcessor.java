package com.inttra.ejb.shared.processor;

import com.inttra.common.EException;

// TODO: Auto-generated Javadoc
/**
 * The Interface IFeedProcessor.
 * @author rvk002
 */
public interface IFeedProcessor {

	public CProcessorVO process(CProcessorVO processorVO) throws EException;
	
}
