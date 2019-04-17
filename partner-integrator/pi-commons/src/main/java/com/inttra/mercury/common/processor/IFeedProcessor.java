package com.inttra.mercury.common.processor;

import com.inttra.mercury.common.exception.EException;

// TODO: Auto-generated Javadoc

/**
 * The Interface IFeedProcessor.
 *
 * @author rvk002
 */
public interface IFeedProcessor {

    public CProcessorVO process(CProcessorVO processorVO) throws EException;

}
