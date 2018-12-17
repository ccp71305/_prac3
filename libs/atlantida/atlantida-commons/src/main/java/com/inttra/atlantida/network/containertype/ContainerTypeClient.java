package com.inttra.atlantida.network.containertype;

public interface ContainerTypeClient {

    ContainerType getContainerType(String code) throws ContainerTypeNotFoundException;
}
