package com.inttra.mercury.watermill.booking.util;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

public class ContractDeserializer extends JsonDeserializer<Contract> {
    @Override
    public Contract deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        ObjectMapper mapper = (ObjectMapper) jsonParser.getCodec();
        ObjectNode root = mapper.readTree(jsonParser);
        Class<? extends Contract> instanceClass = null;
        String state = root.get("bookingState").textValue();
        if(StringUtils.equalsAnyIgnoreCase(state, "Request","Amend","Cancel")) {
            instanceClass = BookingRequestContract.class;
        } else {
            instanceClass = ConfirmPendingMessage.class;
        }
        if (instanceClass == null){
            return null;
        }
        return mapper.readValue(root.toString(), instanceClass );
    }

}