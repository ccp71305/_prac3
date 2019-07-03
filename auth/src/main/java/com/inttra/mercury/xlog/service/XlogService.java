package com.inttra.mercury.xlog.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.XlogConfig;
import com.inttra.mercury.users.model.ValidateEmailAddressResponse;
import com.inttra.mercury.utils.misc.ResourceHelper;
import com.inttra.mercury.xlog.model.ResponseStatusTypeValues;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.w3c.dom.NodeList;

import javax.xml.soap.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

@Slf4j
public class XlogService {

    private XlogConfig xlogConfig;

    private final String REGISTRATION_XLOG_SOAP_REQUEST = "Registration_Soap_CreateLogEntryRequest.xml";
    private final String XLOG_RES_PATH_FRMT = "xlog/%s";
    private final String REGISTRATION_CREATELOG_KEY = "Registration_CreateLog";
    private final String SOAP_ACTION_DO_CREATE = "doCreateLogEntry";

    @Inject
    public XlogService(AuthServiceConfig authServiceConfig) {
        this.xlogConfig = authServiceConfig.getXlogConfig();
    }

    public ValidateEmailAddressResponse createLogEntry(String requestMessageKey, Map<String, String> params) {
        try
        {
            addXlogProperties(params);
            String requestMessage = buildMessage(requestMessageKey, params);
            return getResponse(makeSoapCall(requestMessage, SOAP_ACTION_DO_CREATE));
        }
        catch (Exception ex) {
            String errorText = "Error occured during XlogService createlog : " + ex.getMessage();
            log.warn(errorText);
            return ValidateEmailAddressResponse.builder().responseStatusType(ResponseStatusTypeValues.XlogFailure)
                    .errorText(errorText).build();
        }
    }

    private void addXlogProperties(Map<String, String> params) {
        if(params == null) {
            params = new HashMap<>();
        }

        params.put("${APP_SECURITY_KEY}", xlogConfig.getAppSecurityKey());
        params.put("${APP_GUID}", xlogConfig.getAppGuid());
        params.put("${WEBSERVICEID}", xlogConfig.getWebServiceID());
        params.put("${EVENT_START_DATETIME}", DateTime.now().toString());
        params.put("${EVENT_END_DATETIME}", DateTime.now().toString());
        params.put("${REQUEST_DATETIME}", DateTime.now().toString());
    }

    private String buildMessage(String requestMessageKey, Map<String, String> params) {
        String requestMessage = getXlogSoapRequest(requestMessageKey);
        if(params != null) {
            for (var entry : params.entrySet()) {
                requestMessage = requestMessage.replace(entry.getKey(), entry.getValue());
            }
        }
        return requestMessage;
    }

    private SOAPMessage makeSoapCall(String requestMessage, String soapAction) {
        SOAPConnection soapConnection = null;
        try {
            InputStream requestStream = new ByteArrayInputStream(requestMessage.getBytes());
            MimeHeaders mimeHeaders = new MimeHeaders();
            mimeHeaders.addHeader("SOAPAction", soapAction);
            mimeHeaders.addHeader("Operation", soapAction);
            mimeHeaders.addHeader("Style", "Document");
            mimeHeaders.addHeader("Type", "Request-Response");

            SOAPMessage soapRequest = MessageFactory.newInstance().createMessage(mimeHeaders, requestStream);

            soapConnection = SOAPConnectionFactory.newInstance().createConnection();

            return soapConnection.call(soapRequest, xlogConfig.getXlogServiceUrl());
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
        finally {
            if(soapConnection != null) {
                try {
                    soapConnection.close();
                } catch (SOAPException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private String getXlogSoapRequest(String requestKey) {
        switch (requestKey) {
            case REGISTRATION_CREATELOG_KEY:
                return getResourceAsString(String.format(XLOG_RES_PATH_FRMT, REGISTRATION_XLOG_SOAP_REQUEST));

            default:
                return null;
        }
    }

    public String getRegistrationCreateLogKey() {
        return this.REGISTRATION_CREATELOG_KEY;
    }

    private ValidateEmailAddressResponse getResponse(SOAPMessage responseMessage) throws SOAPException {
        if(responseMessage != null && responseMessage.getSOAPBody() != null) {
            var faultNode = responseMessage.getSOAPBody().getFault();
            if(faultNode != null) {
                return ValidateEmailAddressResponse.builder().responseStatusType(ResponseStatusTypeValues.XlogFailure)
                        .errorText(faultNode.getFaultString()).build();
            }
            else {

                /*
                * <env:Body>
                      <ns3:CreateLogEntryResponse xmlns:ns2="http://xml.inttra.com/log/services/02" xmlns:ns3="http://xml.inttra.com/log/services/01">
                         <ResponseHeader>
                            <SenderId>XLog</SenderId>
                            <ReceiverId>VALIDATEUSERWS</ReceiverId>
                            <CorrelationId>urn:uuid:64C687E889F7DE1E0F1257922391411</CorrelationId>
                            <ResponseDateTimeStamp>2019-07-02T19:52:28.217Z</ResponseDateTimeStamp>
                            <ResponseMessageVersion>1.0</ResponseMessageVersion>
                            <ResponseStatus>ProcessingCompleted</ResponseStatus>
                            <ResponseId>urn:uuid:F9676BF29A7CB8ADC11562097148266</ResponseId>
                         </ResponseHeader>
                         <Results>
                            <LogEntryID>9000000000000000000221887237</LogEntryID>
                         </Results>
                      </ns3:CreateLogEntryResponse>
                   </env:Body>
                * */
                var childNodeList = getListOfNodes(responseMessage.getSOAPBody().getChildNodes());
                ResponseStatusTypeValues responseStatus = childNodeList.stream().filter(Objects::nonNull)
                        .filter(xNode ->  "ResponseStatus".equalsIgnoreCase(xNode.getLocalName()))
                        .map(xNode -> ResponseStatusTypeValues.valueOf(xNode.getValue()))
                        .findFirst().orElse(ResponseStatusTypeValues.XlogFailure);
                 String xLogId = childNodeList.stream().filter(Objects::nonNull)
                         .filter(xNode ->  "LogEntryID".equalsIgnoreCase(xNode.getLocalName()))
                         .map(Node::getValue).findFirst().orElse(null);

                return ValidateEmailAddressResponse.builder().responseStatusType(responseStatus).xLogId(xLogId).build();

            }
        }
        return null;
    }

    public List<Node> getListOfNodes(NodeList nodeList) {
        List<Node> listOfNode = new ArrayList<>();
        for (int index=0; index < nodeList.getLength(); index++) {
            Node namedNode = (Node) nodeList.item(index);
            if(Node.ELEMENT_NODE == namedNode.getNodeType() && namedNode.getChildNodes().getLength() > 0 ) {
                if(Strings.isNullOrEmpty(namedNode.getValue())) {
                    listOfNode.addAll(getListOfNodes(namedNode.getChildNodes()));
                }
                else {
                    listOfNode.add(namedNode);
                }
            }

        }
        return listOfNode;
    }

    private String getResourceAsString(String resourceFileName) {

        try {
            return ResourceHelper.getResourceAsString(resourceFileName);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}
