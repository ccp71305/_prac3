package com.inttra.atlantida.network.geography;


public interface GeographyClient {

    Geography getByUnloCode(String unloCode) throws GeographyNotFoundException;
}
