package com.inttra.mercury.vas.model.hapaglloyd;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.joda.time.DateTime;

/**
 * A Routing of shipment represents all parameters of a container based cargo transport in terms of locations (start, end) and time. Mandatory fields are placeOfCarrierReceipt, placeOfCarrierDelivery and one of earliestDepartureDate, latestDeliveryDate and voyageNumber.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "A Routing of shipment represents all parameters of a container based cargo transport in terms of locations (start, end) and time. Mandatory fields are placeOfCarrierReceipt, placeOfCarrierDelivery and one of earliestDepartureDate, latestDeliveryDate and voyageNumber.")
public class RoutingOfShipment {
  private String placeOfCarrierReceipt;

  private DateTime earliestDepartureDate;

  private String placeOfCarrierDelivery;

  private DateTime latestDeliveryDate;

  private String voyageNumber;

  private String vesselName;
}

