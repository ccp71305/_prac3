package com.inttra.mercury.message.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.message.model.Format;
import lombok.extern.java.Log;

import java.util.List;

@Log
public class FormatDao {

    @Inject
    private FormatMapper formatMapper;
    
    public Format getFormatById(final int id) {
        return formatMapper.selectById(id);
    }

    public List<Format> getFormat() {
        return formatMapper.selectAll();
    }

    public List<Format> getOutboundFormat() {
        return formatMapper.selectAllOutbound();
    }

    public List<Format> getInboundFormat() {
        return formatMapper.selectAllInbound();
    }

}
