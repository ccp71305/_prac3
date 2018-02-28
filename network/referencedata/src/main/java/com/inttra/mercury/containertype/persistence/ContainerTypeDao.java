package com.inttra.mercury.containertype.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.containertype.model.ContainerType;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;

import java.util.List;

public class ContainerTypeDao {

    @Inject
    private ContainerTypeMapper mapper;

    public List<ContainerType> getAllContainerTypes() {
        return mapper.selectAll();
    }
}
