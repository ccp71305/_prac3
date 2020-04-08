package com.inttra.mercury.registration.service;


import com.google.inject.Inject;
import com.inttra.mercury.registration.model.ApproveAccountResponse;
import com.inttra.mercury.registration.model.RegistrationRequestType;
import com.inttra.mercury.registration.model.RegistrationResponseType;
import com.inttra.mercury.registration.model.ReqAccessCompany;
import com.inttra.mercury.registration.model.RequestHeaderType;
import com.inttra.mercury.registration.model.ResponseHeaderType;
import com.inttra.mercury.registration.model.ResponsePayload;
import com.inttra.mercury.registration.model.ResponseStatusValue;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;


@Slf4j
public class CompanyRegistrationService {

    private InttraCompanyService inttraCompanyService;

    @Inject
    public CompanyRegistrationService(InttraCompanyService inttraCompanyService) {
        this.inttraCompanyService = inttraCompanyService;
    }

    public ApproveAccountResponse approveAmount(RegistrationRequestType registrationRequest) {
        ApproveAccountResponse approveAccountResponse = createResponseObject(registrationRequest);
        for (ReqAccessCompany request : registrationRequest.getRequestPayload().getPartyGroup()) {
            approveAccountResponse.getRegistrationResponse().getResponsePayload()
                    .getReqAccessResult().add(inttraCompanyService.createAccount(request));
        }
        return approveAccountResponse;
    }

    public String getServiceStatus() {
        return "OK";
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

}
