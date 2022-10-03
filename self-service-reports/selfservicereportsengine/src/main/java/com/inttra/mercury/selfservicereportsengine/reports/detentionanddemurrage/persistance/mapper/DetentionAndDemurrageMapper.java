package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.model.DetentionDemurrage;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

/**
 * Mapper class for db-pojo
 */
public interface DetentionAndDemurrageMapper {

    @SelectProvider(type = DetentionAndDemurrageSqlBuilder.class, method = "buildDnDSqlQuery")
    @Results(id = "dndDetails", value = {
            @Result(property = "equipmentId", column = "container_number"),
            @Result(property = "equipmentSizeType", column = "container_type"),
            @Result(property = "carrierName", column = "carrier_name"),
            @Result(property = "bookingNumber", column = "booking_number"),
            @Result(property = "currentEvent", column = "current_event_typedesc"),
            @Result(property = "currentEventLocation", column = "current_event_location"),
            @Result(property = "currentEventDate", column = "current_event_date"),
            @Result(property = "category", column = "category"),
            @Result(property = "startEvent", column = "start_event"),
            @Result(property = "startEventLocation", column = "start_event_location"),
            @Result(property = "startEventDate", column = "start_event_date"),
            @Result(property = "endEvent", column = "end_event"),
            @Result(property = "endEventLocation", column = "end_event_location"),
            @Result(property = "endEventDate", column = "end_event_date")
    })
    List<DetentionDemurrage> getDetentionDemurrageDetails(RequestParameters requestParameters,List<LocationCode> locationCodes,long requestId,boolean isDemurrage);
}
