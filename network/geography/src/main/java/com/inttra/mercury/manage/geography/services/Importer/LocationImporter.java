package com.inttra.mercury.manage.geography.services.Importer;

import com.google.inject.Inject;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;

public class LocationImporter {
    private final String LOCATION_SERVICE_NAME = "/reference/location";
    private final String CREATE_LOCATION_SERVICE_PATH = "";
    private final String UPDATE_LOCATION_SERVICE_PATH = "/{id}";
    private final String DELETE_LOCATION_SERVICE_PATH = "/{id}";

    private final ServiceClient serviceClient;
    private final ServiceDefinition serviceDefinition;


    @Inject
    LocationImporter(ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.serviceDefinition = serviceDefinition;
        this.serviceClient = serviceClient;
    }

    /**
     * To import geography file details.
     *
     * @param detail
     * @return boolean
     * */
    public boolean importGeographyStagingDetail(GeographyStagingDetail detail) {
        /*
         * write switch case for GeographyActionType ADD, UPDATE, DELETE
         * call relevant method
         * */

        return false;
    }


    /**
     * To create location
     *
     * @param location
     * @return
     * */
    private void createLocation(Location location) {
        /*
         * call service api to create location
         * */
    }

    /**
     * To update location
     *
     * @param location
     * @return
     * */
    private void UpdateLocation(Location location) {
        /*
         * call service api to update location
         * */
    }


    /**
     * To delete location
     *
     * @param location
     * @return
     * */
    private void deleteLocation(Location location) {
        /*
         * call service api to delete location
         * */
    }
}
