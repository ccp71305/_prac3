package com.inttra.mercury.containertype.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.containertype.model.ContainerType;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.model.Status;

import java.util.List;

public class ContainerTypeDao {

    @Inject
    private ContainerTypeMapper mapper;

    public List<ContainerType> getContainerTypes(String typeCode, String groupCode, String typeCategory, String description, boolean displayFlag, Status statusCode) {
        return mapper.selectContainerTypes(ContainerType.builder().typeCode(typeCode).typeCategory(typeCategory).groupCode(groupCode).description(description).displayFlag(displayFlag).statusCode(statusCode).build());
    }
}
