package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.inttra.mercury.providers.common.model.status.Failure;
import com.inttra.mercury.providers.common.model.status.Success;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus.CONNECTED;
import static com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus.CONNECTION_REQUESTED;
import static com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus.ERROR;
import static com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus.NONE;
import static com.inttra.mercury.providers.ebl.wavebl.common.model.WaveBLInvocationStatus.REGISTRATION_SUBMITTED;

public class WaveBLTransitionMapping {

    public static final Map<Transition, TransitionResult> WAVEBL_TRANSITION_MAPPING;

    static {
        WAVEBL_TRANSITION_MAPPING = new HashMap<>();

        // NONE --> TO
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(NONE), NONE),new Success(NONE));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(NONE), REGISTRATION_SUBMITTED),new Success(REGISTRATION_SUBMITTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(NONE), ERROR),new Failure(NONE, ERROR));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(NONE), CONNECTION_REQUESTED),new Success(CONNECTION_REQUESTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(NONE), CONNECTED),new Failure(NONE, CONNECTED));

        // Registration Submitted --> TO
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(REGISTRATION_SUBMITTED) , NONE),new Failure(REGISTRATION_SUBMITTED, NONE));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(REGISTRATION_SUBMITTED) , REGISTRATION_SUBMITTED),new Failure(REGISTRATION_SUBMITTED, REGISTRATION_SUBMITTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(REGISTRATION_SUBMITTED) , ERROR),new Success(ERROR));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(REGISTRATION_SUBMITTED) , CONNECTION_REQUESTED),new Success(CONNECTION_REQUESTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(REGISTRATION_SUBMITTED) , CONNECTED),new Success(CONNECTED));

        //ERROR -> TO
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(ERROR) , NONE),new Failure(ERROR, NONE));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(ERROR) , REGISTRATION_SUBMITTED),new Success(REGISTRATION_SUBMITTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(ERROR) , ERROR),new Success(ERROR));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(ERROR) , CONNECTION_REQUESTED),new Success(CONNECTION_REQUESTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(ERROR) , CONNECTED),new Success(CONNECTED));

        // CONNECTION REQUESTED --> TO
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTION_REQUESTED) , NONE),new Failure(CONNECTION_REQUESTED, NONE));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTION_REQUESTED) , REGISTRATION_SUBMITTED),new Success(REGISTRATION_SUBMITTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTION_REQUESTED) , ERROR),new Success(ERROR));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTION_REQUESTED) , CONNECTION_REQUESTED),new Success(CONNECTION_REQUESTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTION_REQUESTED) , CONNECTED),new Success(CONNECTED));

        // CONNECTED --> TO
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTED) , NONE),new Failure(CONNECTED, NONE));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTED) , REGISTRATION_SUBMITTED),new Failure(CONNECTED, REGISTRATION_SUBMITTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTED) , ERROR),new Failure(CONNECTED, ERROR));

        // Once the previous status is connected. All new requests will be connected
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTED) , CONNECTION_REQUESTED),new Success(CONNECTED));
        WAVEBL_TRANSITION_MAPPING.put(new Transition(Optional.of(CONNECTED) , CONNECTED),new Success(CONNECTED));
    }

}
