package com.inttra.mercury.reportbridge.booking.services;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.dynamodb.BookingStateConverter;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Contract;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Deserializer for BookingDetail.Payload(Contract)
 */
@Slf4j
public class ContractDeserializer extends StdDeserializer<Contract> {

    private static final ObjectMapper om = new ObjectMapper();
    private static final String BOOKING_STATE_NODE_NAME = "bookingState";
    private static final Map<BookingState, Class<? extends Contract>> stateContractClassMap;


    public ContractDeserializer() {
        this(null);
    }

    public ContractDeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public Contract deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        JsonNode jsonNode = jsonParser.getCodec().readTree(jsonParser);
        return om.convertValue(jsonNode, getMappedClass(jsonNode));
    }

    static {
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        om.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(BookingState.class, new BookingStateConverter());
        om.registerModule(module);

        stateContractClassMap = new HashMap<>();
        stateContractClassMap.put(BookingState.REQUEST, BookingRequestContract.class);
        stateContractClassMap.put(BookingState.AMEND, BookingRequestContract.class);
        stateContractClassMap.put(BookingState.CONFIRM, ConfirmPendingMessage.class);
        stateContractClassMap.put(BookingState.PENDING, ConfirmPendingMessage.class);
        stateContractClassMap.put(BookingState.CANCEL, CancelMessage.class);
        stateContractClassMap.put(BookingState.DECLINE, DeclineReplaceMessage.class);
        stateContractClassMap.put(BookingState.REPLACE, DeclineReplaceMessage.class);
    }

    /**
     * Fetch Class to Deserialize.
     *      Contract class is fetched based on the BookingState value.
     * @param dataNode (Booking Payload JsonNode)
     * @return Contract class.
     * @throws IOException
     */
    private Class<? extends Contract> getMappedClass(JsonNode dataNode) throws IOException {
        Class<? extends Contract> classZ = null;
        if (dataNode != null) {
            JsonNode stateNode =  dataNode.findValue(BOOKING_STATE_NODE_NAME) ;
            if (stateNode != null && !Strings.isNullOrEmpty(stateNode.asText())) {
                BookingState bkState = BookingState.valueOf(stateNode.asText());
                classZ = stateContractClassMap.getOrDefault(bkState, null);
            }
        }
        if (classZ == null) {
            throw new IllegalArgumentException("Missing or Invalid state value.");
        }
        return classZ;
    }
}
