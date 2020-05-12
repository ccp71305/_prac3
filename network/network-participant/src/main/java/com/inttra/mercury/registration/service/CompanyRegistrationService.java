package com.inttra.mercury.registration.service;


import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.registration.model.AggregatedValidationException;
import com.inttra.mercury.registration.model.ApproveAccountResponse;
import com.inttra.mercury.registration.model.RegistrationRequestType;
import com.inttra.mercury.registration.model.RegistrationResponseType;
import com.inttra.mercury.registration.model.ReqAccessCompany;
import com.inttra.mercury.registration.model.ReqAccessResult;
import com.inttra.mercury.registration.model.RequestHeaderType;
import com.inttra.mercury.registration.model.ResponseHeaderType;
import com.inttra.mercury.registration.model.ResponsePayload;
import com.inttra.mercury.registration.model.ResponseStatusValue;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;

import javax.validation.ValidationException;
import java.util.HashSet;
import java.util.Set;


@Slf4j
public class CompanyRegistrationService {

    private InttraCompanyService inttraCompanyService;
    private MercuryCompanyAdapter mercuryCompanyAdapter;

    @Inject
    public CompanyRegistrationService(InttraCompanyService inttraCompanyService, MercuryCompanyAdapter mercuryCompanyAdapter) {
        this.inttraCompanyService = inttraCompanyService;
        this.mercuryCompanyAdapter = mercuryCompanyAdapter;
    }

    public ApproveAccountResponse approveAccount(InttraPrincipal loggedInUser, RegistrationRequestType registrationRequest) {
        log.debug("Approve Company request received: " + JsonSupport.toJson(registrationRequest));
        validateRegistrationRequest(registrationRequest);
        ApproveAccountResponse approveAccountResponse = createResponseObject(registrationRequest);
        for (ReqAccessCompany request : registrationRequest.getRequestPayload().getPartyGroup()) {
            ReqAccessResult reqAccessResult = inttraCompanyService.createAccount(request);
            if (responseHasNoErrors(reqAccessResult) && !Strings.isNullOrEmpty(reqAccessResult.getCompanyINTTRAID())) {
                mercuryCompanyAdapter.createAccount(loggedInUser, reqAccessResult.getCompanyINTTRAID());
            }
            approveAccountResponse.getRegistrationResponse().getResponsePayload()
                    .getReqAccessResult().add(reqAccessResult);
        }
        log.debug("Approve company response sent: " + JsonSupport.toJson(approveAccountResponse));
        return approveAccountResponse;
    }

    public String getServiceStatus() {
        return "OK";
    }

    private boolean responseHasNoErrors(ReqAccessResult reqAccessResult) {
        return reqAccessResult.getExceptionBlock() == null ||
                reqAccessResult.getExceptionBlock().getException() == null ||
                reqAccessResult.getExceptionBlock().getException().isEmpty();
    }


    private ApproveAccountResponse createResponseObject(RegistrationRequestType registrationRequest) {
        ApproveAccountResponse approveAccountResponse = new ApproveAccountResponse();
        approveAccountResponse.setRegistrationResponse(new RegistrationResponseType());
        approveAccountResponse.getRegistrationResponse().setResponseHeader(getResponseHeader(registrationRequest.getRequestHeader()));
        approveAccountResponse.getRegistrationResponse().setResponsePayload(new ResponsePayload());
        return approveAccountResponse;
    }

    private ResponseHeaderType getResponseHeader(RequestHeaderType requestHeaderType) {
        return ResponseHeaderType.builder()
                .senderId(requestHeaderType.getSenderId())
                .receiverId(requestHeaderType.getReceiverId())
                .responseDateTimeStamp(DateTime.now())
                .responseMessageVersion(requestHeaderType.getRequestMessageVersion())
                .responseId(requestHeaderType.getRequestId())
                .requestXlogID(requestHeaderType.getRequestXlogID())
                .responseStatus(ResponseStatusValue.PROCESSING_COMPLETED)
                .build();
    }

    private void validateRegistrationRequest(RegistrationRequestType registrationRequestType) {
        AggregatedValidationException aggregatedValidationException = null;
        Set<ValidationException> validationExceptionSet = new HashSet<>();
        validationExceptionSet.addAll(ValidationSupport.validateFields(registrationRequestType));

        if(!validationExceptionSet.isEmpty()) {
            aggregatedValidationException = new AggregatedValidationException(validationExceptionSet);
            log.error("Error while validating reqistration:  " , aggregatedValidationException);
           throw aggregatedValidationException;
        }
        else {
            validationExceptionSet.addAll(ValidationSupport.validateFields(registrationRequestType.getRequestPayload()));
            if(!validationExceptionSet.isEmpty()) {
                aggregatedValidationException = new AggregatedValidationException(validationExceptionSet);
                log.error("Error while validating reqistration:  " , aggregatedValidationException);
                throw aggregatedValidationException;
            }
        }
    }
}
