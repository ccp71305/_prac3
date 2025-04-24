package com.inttra.mercury.xlog.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.XlogConfig;
import com.inttra.mercury.util.ResourceHelper;
import com.inttra.mercury.xlog.model.CreateXlogEntryResponse;
import com.inttra.mercury.xlog.model.ResponseStatusTypeValues;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.w3c.dom.NodeList;

import javax.xml.soap.MessageFactory;
import javax.xml.soap.MimeHeaders;
import javax.xml.soap.Node;
import javax.xml.soap.SOAPConnection;
import javax.xml.soap.SOAPConnectionFactory;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPFault;
import javax.xml.soap.SOAPMessage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class XlogService {

    private XlogConfig xlogConfig;

    private final String REGISTRATION_XLOG_SOAP_REQUEST = "Registration_Soap_CreateLogEntryRequest.xml";
    private final String XLOG_RES_PATH_FORMAT = "xlog/%s";
    private final String REGISTRATION_CREATELOG_KEY = "Registration_CreateLog";
    private final String SOAP_ACTION_DO_CREATE = "doCreateLogEntry";

    private final String APP_SECURITY_KEY = "${APP_SECURITY_KEY}";
    private final String APP_GUID = "${APP_GUID}";
    private final String WEBSERVICE_ID = "${WEBSERVICEID}";
    private final String EVENT_START_DATE_TIME = "${EVENT_START_DATETIME}";
    private final String EVENT_END_DATE_TIME = "${EVENT_END_DATETIME}";
    private final String REQUEST_DATETIME = "${REQUEST_DATETIME}";

    private final String SOAP_HEADER_SOAPACTION = "SOAPAction";
    private final String SOAP_HEADER_OPERATION = "Operation";
    private final String SOAP_HEADER_TYPE = "Type";
    private final String SOAP_HEADER_STYLE = "Style";
    private final String SOAP_HEADER_VALUE_REQ_RES = "Request-Response";
    private final String SOAP_HEADER_VALUE_DOCUMENT = "Document";

    private final String NODE_NAME_LOGENTRYID = "LogEntryID";
    private final String NODE_NAME_RESPONSE_STATUS = "ResponseStatus";


    @Inject
    public XlogService(AuthServiceConfig authServiceConfig) {
        this.xlogConfig = authServiceConfig.getXlogConfig();
    }

    public CreateXlogEntryResponse createLogEntry(String requestMessageKey, Map<String, String> params) {
        try {
            addXlogProperties(params);
            String requestMessage = buildMessage(requestMessageKey, params);
            return getResponse(makeSoapCall(requestMessage, SOAP_ACTION_DO_CREATE));
        } catch (Exception ex) {
            String errorText = "Error occurred during XlogService createLog: " + ex.getMessage();
            log.warn(errorText);
            return CreateXlogEntryResponse.builder().responseStatus(ResponseStatusTypeValues.XlogFailure)
                    .errorText(errorText).build();
        }
    }

    private void addXlogProperties(Map<String, String> params) {
        if(params == null) {
            params = new HashMap<>();
        }

        params.put(APP_SECURITY_KEY, xlogConfig.getAppSecurityKey());
        params.put(APP_GUID, xlogConfig.getAppGuid());
        params.put(WEBSERVICE_ID, xlogConfig.getWebServiceID());
        params.put(EVENT_START_DATE_TIME, DateTime.now().toString());
        params.put(EVENT_END_DATE_TIME, DateTime.now().toString());
        params.put(REQUEST_DATETIME, DateTime.now().toString());
    }

    private String buildMessage(String requestMessageKey, Map<String, String> params) {
        String requestMessage = getXlogSoapRequest(requestMessageKey);
        if(params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                requestMessage = requestMessage.replace(entry.getKey(), entry.getValue());
            }
        }
        return requestMessage;
    }

    private SOAPMessage makeSoapCall(String requestMessage, String soapAction) {
        SOAPConnection soapConnection = null;
        try {
            soapConnection = SOAPConnectionFactory.newInstance().createConnection();
            SOAPMessage requestSoapMessage = getSoapRequestMessage(requestMessage, soapAction);
            return soapConnection.call(requestSoapMessage, xlogConfig.getXlogServiceUrl());
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
        finally {
            if(soapConnection != null) {
                try {
                    soapConnection.close();
                } catch (SOAPException e) {
                    log.error("Failed to close soapConnection with error message :"+e.getMessage());
                }
            }
        }
    }

    private SOAPMessage getSoapRequestMessage(String requestMessage, String soapAction) throws SOAPException, IOException {
        MimeHeaders mimeHeaders = new MimeHeaders();
        mimeHeaders.addHeader(SOAP_HEADER_SOAPACTION, soapAction);
        mimeHeaders.addHeader(SOAP_HEADER_OPERATION, soapAction);
        mimeHeaders.addHeader(SOAP_HEADER_STYLE, SOAP_HEADER_VALUE_DOCUMENT);
        mimeHeaders.addHeader(SOAP_HEADER_TYPE, SOAP_HEADER_VALUE_REQ_RES);
        return MessageFactory.newInstance().createMessage(mimeHeaders, new ByteArrayInputStream(requestMessage.getBytes()));
    }

    private String getXlogSoapRequest(String requestKey) {
        switch (requestKey) {
            case REGISTRATION_CREATELOG_KEY:
                return getResourceAsString(String.format(XLOG_RES_PATH_FORMAT, REGISTRATION_XLOG_SOAP_REQUEST));

            default:
                return null;
        }
    }

    public String getRegistrationCreateLogKey() {
        return this.REGISTRATION_CREATELOG_KEY;
    }

    private CreateXlogEntryResponse getResponse(SOAPMessage responseMessage) throws SOAPException {
        if(responseMessage != null && responseMessage.getSOAPBody() != null) {
            SOAPFault faultNode = responseMessage.getSOAPBody().getFault();
            if(faultNode != null) {
                return CreateXlogEntryResponse.builder().responseStatus(ResponseStatusTypeValues.XlogFailure)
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
                List<Node> childNodeList = getListOfNodes(responseMessage.getSOAPBody().getChildNodes());
                ResponseStatusTypeValues responseStatus = childNodeList.stream().filter(Objects::nonNull)
                        .filter(xNode ->  NODE_NAME_RESPONSE_STATUS.equalsIgnoreCase(xNode.getLocalName()))
                        .map(xNode -> ResponseStatusTypeValues.valueOf(xNode.getValue()))
                        .findFirst().orElse(ResponseStatusTypeValues.XlogFailure);
                 String xLogId = childNodeList.stream().filter(Objects::nonNull)
                         .filter(xNode ->  NODE_NAME_LOGENTRYID.equalsIgnoreCase(xNode.getLocalName()))
                         .map(Node::getValue).findFirst().orElse(null);

                return CreateXlogEntryResponse.builder().responseStatus(responseStatus).xlogId(xLogId).build();

            }
        }
        return null;
    }

    private List<Node> getListOfNodes(NodeList nodeList) {
        List<Node> listOfNode = new ArrayList<>();
        for (int index=0; index < nodeList.getLength(); index++) {
            Node namedNode = (Node) nodeList.item(index);
            if(Node.ELEMENT_NODE == namedNode.getNodeType() && namedNode.getChildNodes().getLength() > 0 ) {
                if(Strings.isNullOrEmpty(namedNode.getValue())) {
                    listOfNode.addAll(getListOfNodes(namedNode.getChildNodes()));
                } else {
                    listOfNode.add(namedNode);
                }
            }

        }
        return listOfNode;
    }

    private String getResourceAsString(String resourceFileName) {
        try {
            return ResourceHelper.getResourceAsString(resourceFileName);
        } catch (IOException e) {
            throw new InvalidParameterException("Invalid resource key: " + e.getMessage());
        }
    }


}
