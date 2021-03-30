package com.inttra.mercury.visibility.persistence.mapper;

import org.apache.ibatis.annotations.Select;

public interface ContainerEventOutboundThresholdMapper {
    // Execute stored function from Select statement
    @Select({
            "SELECT ContainerEvent.incrementOutboundThreshold(#{integrationProfileFormatId});",
    })
    Integer incrementOutboundThreshold(Integer integrationProfileFormatId);
}
