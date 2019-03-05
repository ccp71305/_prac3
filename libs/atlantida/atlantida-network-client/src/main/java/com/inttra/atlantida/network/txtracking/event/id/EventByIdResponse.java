package com.inttra.atlantida.network.txtracking.event.id;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.atlantida.network.txtracking.SimpleEvent;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
class EventByIdResponse {
    private SimpleEvent event;
}
