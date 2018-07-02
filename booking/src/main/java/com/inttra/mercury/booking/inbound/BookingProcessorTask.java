package com.inttra.mercury.booking.inbound;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.ws.rs.core.MultivaluedHashMap;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.inbound.confirmation.validation.EnumDeserializer;
import com.inttra.mercury.booking.inbound.confirmation.validation.NumberDeserializer;
import org.apache.commons.lang3.StringUtils;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.CodedException;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;

import lombok.extern.slf4j.Slf4j;

/**
 * Processes the message, gets the file from S3 and maps it to Canonical Schedule Object POJO
 */
@Singleton
@Slf4j
public class BookingProcessorTask {
    protected static final String RAC = "requestBooking";
    protected static final String CPD = "confirmBooking";
    protected static final String EDI_CLIENT = "BOOKING_ADMIN";
    private static final String INTTRA_ID = "1000";

    private S3WorkspaceService s3WorkspaceService;
    private BookingService bookingService;
    private PartyLocator partyLocator;
    private OutboundService outboundService;
    private EventLogger eventLogger;

    @Inject
    public BookingProcessorTask(S3WorkspaceService s3WorkspaceService, BookingService bookingService,
                                PartyLocator partyLocator, OutboundService outboundService, EventLogger eventLogger) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.bookingService = bookingService;
        this.partyLocator = partyLocator;
        this.outboundService = outboundService;
        this.eventLogger = eventLogger;
    }

    public boolean process(List<Message> messages) {
        log.debug("Processing Messages: ");
        if (messages != null && !messages.isEmpty()) {
            for (Message message : messages) {
                MetaData metaData = null;
                try {
                    metaData = Json.fromJsonString(message.getBody(), MetaData.class);
                    String bucketName = metaData.getBucket();
                    String fileName = metaData.getFileName();
                    String responseString = s3WorkspaceService.getContent(bucketName, fileName);

                    log.debug("ResponseString" + responseString);

                    log.debug("Metadata: " + Json.toJsonString(metaData));
                    String contextCode = metaData.getProjections().get(MetaData.Projection.CONTEXT_CODE);
                    log.debug("ContextCode: " + contextCode);
                    
                    /**
                     * The below code relies on the fact that Cancel/Decline are subsets of BookingRequestContract/PendingConfirmContract
                     * respectively. If this is no longer the case this should be reworked to catch
                     * parse exception thrown from Json.fromJsonString method and then serialize Cancel/Decline
                     */
                    List<ValidationError> errors;
                    switch (contextCode) {
                        case RAC:
                            errors = new ArrayList<>();
                            BookingRequestContract customerRequest = convertFromJson(responseString, BookingRequestContract.class);
                            if (!errors.isEmpty()) {
                                throw new BookingValidationException(responseString, errors, null, null);
                            }
                            // exit for legacy bookings
                            if (customerRequest.getInttraReference() != null && customerRequest.getInttraReference().length() < 14) {
                                return true;
                            }
                            switch (customerRequest.getBookingStateValue()) {
                                case REQUEST:
                                    applyService(customerRequest, PartyRole.Booker, bookingService::request, BookingState.REQUEST, metaData);
                                    break;
                                case AMEND:
                                    applyService(customerRequest, PartyRole.Booker, bookingService::amend, BookingState.AMEND, metaData);
                                    break;
                                case CANCEL:
                                    CancelMessage cancelMessage = convertFromJson(responseString, CancelMessage.class);
                                    applyService(cancelMessage, PartyRole.Booker, bookingService::cancel, BookingState.CANCEL, metaData);
                                    break;
                                default:
                                    throw new InternalException("In context: " + contextCode +
                                            ", unrecognized message: " + responseString);
                            }
                            break;
                        case CPD:
                            errors = new ArrayList<>();
                            responseString = "{\"bookingState\":\"CONFIRM\",\"senderID\":\"SENDERID_QzDswVXl\",\"messageDate\":{\"dateValue\":\"20180126\",\"dateFormat\":\"CCYYMMDD\"},\"creationDate\":{\"dateValue\":\"20180126000000\",\"dateFormat\":\"CCYYMMDDHHMMSS\"},\"inttraReference\":\"30320304337921\",\"bookingResponseType\":\"ConditionallyAcceptedU\",\"carrierReferenceNumber\":\"CARRIERREFERENCENUMBER_QGQjpmJMj\",\"siDueDate\":{\"dateValue\":\"20180126\",\"dateFormat\":\"CCYYMMDD\"},\"transportLegs\":[{\"sequenceNumber\":\"1\",\"stage\":\"PreCarriage\",\"vesselName\":\"TUGBOAT\",\"startLocation\":{\"locationDate\":{\"type\":\"EstimatedDepartureDate\",\"dateValue\":\"20180425012345\",\"dateFormat\":\"CCYYMMDDHHMMSS\"},\"locationType\":\"PlaceOfReceipt\",\"identifierType\":\"UNLOC\",\"identifierValue\":\"CNDAL\",\"city\":\"Dailan\",\"subdivision\":\"Dailan\",\"country\":{\"countryCodeType\":\"ISO\",\"countryCodeValue\":\"CN\",\"countryName\":\"China\"},\"locationSystemLiteral\":\"confirm.json/transportLegs[0]\"},\"endLocation\":{\"locationDate\":{\"type\":\"EstimatedArrivalDate\",\"dateValue\":\"20180426184300\",\"dateFormat\":\"CCYYMMDDHHMMSS\"},\"locationType\":\"PlaceOfLoad\",\"identifierType\":\"UNLOC\",\"identifierValue\":\"CNSHA\",\"city\":\"Shanghai\",\"subdivision\":\"Shanghai\",\"country\":{\"countryCodeType\":\"ISO\",\"countryCodeValue\":\"CN\",\"countryName\":\"China\"},\"locationSystemLiteral\":\"confirm.json/transportLegs[0]\"}},{\"sequenceNumber\":\"2\",\"stage\":\"MainCarriage\",\"vesselName\":\"CLEVEL\",\"startLocation\":{\"locationDate\":{\"type\":\"EstimatedDepartureDate\",\"dateValue\":\"20180429033000\",\"dateFormat\":\"CCYYMMDDHHMMSS\"},\"locationType\":\"PlaceOfLoad\",\"identifierType\":\"UNLOC\",\"identifierValue\":\"CNSHA\",\"city\":\"Shanghai\",\"subdivision\":\"Shanghai\",\"country\":{\"countryCodeType\":\"ISO\",\"countryCodeValue\":\"CN\",\"countryName\":\"China\"},\"locationSystemLiteral\":\"confirm.json\"},\"endLocation\":{\"locationDate\":{\"type\":\"EstimatedArrivalDate\",\"dateValue\":\"20180518143000\",\"dateFormat\":\"CCYYMMDDHHMMSS\"},\"locationType\":\"PlaceOfDischarge\",\"identifierType\":\"UNLOC\",\"identifierValue\":\"USSAV\",\"city\":\"Savannah\",\"subdivision\":\"GA\",\"country\":{\"countryCodeType\":\"ISO\",\"countryCodeValue\":\"US\",\"countryName\":\"USA\"},\"locationSystemLiteral\":\"confirm.json/transportLegs[1]\"}}],\"transactionContact\":{\"name\":\"NAME_DXWG4jO\",\"contactType\":\"ConfirmedWith\",\"phones\":[\"_lqxUU\",\"_yud9MJP\"],\"faxes\":[\"_lfaZKHA9\",\"_Woh3bbM5H\"],\"emails\":[\"_gj0QyGQ59\",\"_akFW2ZyxF\"]},\"cargoHazardousIndicator\":false,\"cargoControlledEnvironmentIndicator\":false,\"cargoEnvironmentalPollutantIndicator\":false,\"cargoOutofGaugeIndicator\":false,\"moveType\":\"DoorToPort\",\"pendingDescription\":\"PENDINGDESCRIPTION_oulBS6s\",\"complianceDetails\":{\"filer\":\"NotCarrier\",\"filerID\":\"FILERID_XUKHS\"},\"generalComments\":[\"_Hac1T\",\"_Og6ngzAbv\"],\"carrierCommoditySummary\":[\"_1qi8MEX\",\"_azeTSn2\"],\"carrierHazardousSummary\":[\"_E8rzi9bP\",\"_DdmYUu\"],\"vesselRateOfExchange\":[\"_D96N5kZRa\",\"_lxkQKxY9\"],\"carrierTermsAndConditions\":[\"_mFOfgv\",\"_zQS7cB\"],\"carrierReasonForChange\":[\"_T6xN2\",\"_dumTY\"],\"transactionLocations\":[{\"identifierType\":\"UNLOC\",\"identifierValue\":\"ADESC\",\"city\":\"CITY_fa9JXZazH\",\"subdivision\":\"SUBDIVISION_DBcvtcCJ4\",\"country\":{\"countryCodeType\":\"ISO\",\"countryCodeValue\":\"AD\",\"countryName\":\"TEST_CNTRY_NAME\"},\"locationSystemLiteral\":\"LOCATIONSYSTEMLITERAL_HvbnvTex\",\"locationType\":\"FirstForeignPortOfAcceptance\",\"locationDates\":[{\"dateValue\":\"201801260000\",\"dateFormat\":\"CCYYMMDDHHMM\",\"type\":\"EstimatedArrivalDate\"}]},{\"identifierType\":\"UNLOC\",\"identifierValue\":\"ADEAC\",\"city\":\"CITY_bZkBMiBly\",\"subdivision\":\"SUBDIVISION_rEL2l0Hi\",\"country\":{\"countryCodeType\":\"ISO\",\"countryCodeValue\":\"AD\",\"countryName\":\"TEST_CNTRY_NAME\"},\"locationSystemLiteral\":\"LOCATIONSYSTEMLITERAL_07aZ7\",\"locationType\":\"FinalPortForAMSDocumentation\",\"locationDates\":[{\"dateValue\":\"20180126\",\"dateFormat\":\"CCYYMMDD\",\"type\":\"EstimatedArrivalDate\"}]}],\"acknowledgedCharges\":[{\"chargeType\":\"Additional\",\"chargeNote\":\"CHARGENOTE_2pz1Rm\"},{\"chargeType\":\"OceanFreight\",\"chargeNote\":\"CHARGENOTE_gv2nJV4I\"}],\"references\":[{\"referenceType\":\"BookingNumber\",\"referenceValue\":\"ExportLicenseNumber_12345_conf\",\"dateFormat\":\"CCYYMMDD\",\"issueDate\":\"ISSUEDATE_k46UN\",\"expiryDate\":\"EXPIRYDATE_MOjBoFxDw\"},{\"referenceType\":\"VehicleIdentificationNumber\",\"referenceValue\":\"Number_12345_conf\",\"dateFormat\":\"CCYYMMDDHHMM\",\"issueDate\":\"ISSUEDATE_fgD4DR4HY\",\"expiryDate\":\"EXPIRYDATE_W1WYq\"},{\"referenceType\":\"ShipperReferenceNumber\",\"referenceValue\":\"ShipperReferenceNumber_12345_conf\",\"dateFormat\":\"CCYYMMDD\",\"issueDate\":\"ISSUEDATE_TT21Y\",\"expiryDate\":\"EXPIRYDATE_Ufxux7\"},{\"referenceType\":\"FreightTariffNumber\",\"referenceValue\":\"Number_12345_conf\",\"dateFormat\":\"CCYYMMDD\",\"issueDate\":\"ISSUEDATE_rZ9RG0LT\",\"expiryDate\":\"EXPIRYDATE_n6zxn\"},{\"referenceType\":\"PurchaseOrderNumber\",\"referenceValue\":\"Number_12345_conf\",\"dateFormat\":\"CCYYMMDD\",\"issueDate\":\"ISSUEDATE_rZ9RG0LT\",\"expiryDate\":\"EXPIRYDATE_n6zxn\"},{\"referenceType\":\"BillOfLadingNumber\",\"referenceValue\":\"LadingNumber_12345_conf\",\"dateFormat\":\"CCYYMMDD\",\"issueDate\":\"ISSUEDATE_rZ9RG0LT\",\"expiryDate\":\"EXPIRYDATE_n6zxn\"},{\"referenceType\":\"FreightForwarderRefNumber\",\"referenceValue\":\"Number_12345_conf\",\"dateFormat\":\"CCYYMMDD\",\"issueDate\":\"ISSUEDATE_rZ9RG0LT\",\"expiryDate\":\"EXPIRYDATE_n6zxn\"},{\"referenceType\":\"ConsigneeReferenceNumber\",\"referenceValue\":\"ConsigneeReferenceNumber_12345_conf\",\"dateFormat\":\"CCYYMMDD\",\"issueDate\":\"ISSUEDATE_rZ9RG0LT\",\"expiryDate\":\"EXPIRYDATE_n6zxn\"},{\"referenceType\":\"ContractPartyReferenceNumber\",\"referenceValue\":\"ReferenceNumber_12345_conf\",\"dateFormat\":\"CCYYMMDD\",\"issueDate\":\"ISSUEDATE_rZ9RG0LT\",\"expiryDate\":\"EXPIRYDATE_n6zxn\"}],\"parties\":[{\"partyINTTRACompanyId\":\"666666\",\"partyName\":\"PARTYNAME_6ne1E18nD\",\"dunsNumber\":\"DUNSNUMBER_0krZqCW\",\"passThroughCode\":\"PASSTHROUGHCODE_l9BC1vs\",\"address\":{\"unstructuredAddress01\":\"UNSTRUCTUREDADDRESS01_EBUVMG\",\"unstructuredAddress02\":\"UNSTRUCTUREDADDRESS02_0FC1Dditj\",\"unstructuredAddress03\":\"UNSTRUCTUREDADDRESS03_HypIfY\",\"unstructuredAddress04\":\"UNSTRUCTUREDADDRESS04_YcVt1FAsh\",\"street01\":\"STREET01_9u6I3I\",\"street02\":\"STREET02_wbPdxiA4m\",\"city\":\"CITY_jADDuSuAH\",\"state\":\"STATE_yZh5UMgd\",\"postalCode\":\"POSTALCODE_x\",\"country\":{\"countryCodeType\":\"ISO\",\"countryCodeValue\":\"DE\",\"countryName\":\"TEST_CNTRY_NAME\"}},\"contacts\":[{\"name\":\"NAME_lMQPiu\",\"contactType\":\"NotificationContact\",\"phones\":[\"_EkkBr817\",\"_SK5Pv6\"],\"faxes\":[\"_mwP37\",\"_iSDZx0pv\"],\"emails\":[\"_IzMg8b\",\"_NMHRNpyb\"]},{\"name\":\"NAME_ID34fro\",\"contactType\":\"InformationContact\",\"phones\":[\"_GAdHD\",\"_GqAk2Si\"],\"faxes\":[\"_iHoi4FaEB\",\"_QCmLd\"],\"emails\":[\"_DSz7ftdu3\",\"_1EuVkiGK\"]}],\"role\":\"Booker\"},{\"partyINTTRACompanyId\":\"888999\",\"partyName\":\"PARTYNAME_Lr2CwD\",\"dunsNumber\":\"DUNSNUMBER_mHgYNwN1\",\"passThroughCode\":\"PASSTHROUGHCODE_iTdnhq\",\"address\":{\"unstructuredAddress01\":\"UNSTRUCTUREDADDRESS01_9S6jf\",\"unstructuredAddress02\":\"UNSTRUCTUREDADDRESS02_LHcqXdchZ\",\"unstructuredAddress03\":\"UNSTRUCTUREDADDRESS03_uXKgcfTDQ\",\"unstructuredAddress04\":\"UNSTRUCTUREDADDRESS04_gGWldpB\",\"street01\":\"STREET01_RGyQ3S\",\"street02\":\"STREET02_QoQvkPN\",\"city\":\"CITY_oDE6tBVC\",\"state\":\"STATE_Pg3Ho\",\"postalCode\":\"POSTALCODE_NU\",\"country\":{\"countryCodeType\":\"ISO\",\"countryCodeValue\":\"DE\",\"countryName\":\"TEST_CNTRY_NAME\"}},\"contacts\":[{\"name\":\"NAME_JsWyzX3\",\"contactType\":\"NotificationContact\",\"phones\":[\"_BZ0DnG\",\"_rXfulC6dh\"],\"faxes\":[\"_Mb8hhV\",\"_PT3e5V5I2\"],\"emails\":[\"_sFCRf3\",\"_uUM7t\"]},{\"name\":\"NAME_qPdD7KC3\",\"contactType\":\"AlternateContact\",\"phones\":[\"_f5Bevn2\",\"_bJ9OeX\"],\"faxes\":[\"_4JKN1bk\",\"_GmdbjL\"],\"emails\":[\"_uDemWA\",\"_5zgkU\"]}],\"role\":\"Carrier\"}],\"cargoLines\":[{\"lineNumber\":3927,\"outerPackage\":{\"packageDetails\":{\"count\":1,\"typeCode\":\"ShortName\",\"typeValue\":\"TYPEVALUE_1qZavEOX\",\"typeDescription\":\"TYPEVALUE_Sy12345\",\"goodsDescription\":\"GOODSDESCRIPTION_8ZiaCfL\",\"goodsClassificationType\":\"SchedB\",\"goodsClassificationValue\":\"GOODSCLASSIFICATIONVALUE_DVKJcnoK4\",\"goodsGrossWeight\":{\"weightType\":\"LBR\",\"weightValue\":598.796},\"goodsGrossVolume\":{\"volumeType\":\"FTQ\",\"volumeValue\":655.608},\"goodsReferences\":[{\"type\":\"UniqueConsignmentNumber\",\"dateFormat\":\"CCYYMMDD\",\"value\":\"VALUE_phwxt1jrw\",\"issueDate\":\"ISSUEDATE_gUWa8d\",\"expiryDate\":\"EXPIRYDATE_JXp6UjdiE\"},{\"type\":\"VehicleIdentificationNumber\",\"dateFormat\":\"CCYYMMDD\",\"value\":\"VALUE_MzCte4p\",\"issueDate\":\"ISSUEDATE_utjLTU7Rg\",\"expiryDate\":\"EXPIRYDATE_liydUt\"}],\"marks\":[\"_EHMhlXiy\",\"_xIDJEMa\"],\"outOfGaugeDetails\":{\"length\":{\"type\":\"Meter\",\"value\":407.815},\"width\":{\"type\":\"Meter\",\"value\":702.324},\"height\":{\"type\":\"Meter\",\"value\":392.165}},\"splitGoodsDetailsList\":[{\"equipmentIdentifier\":\"EQUIPMENTIDENTIFIER_T02PLiadp\",\"packageCount\":1,\"grossWeight\":{\"weightType\":\"LBR\",\"weightValue\":76.334},\"grossVolume\":{\"volumeType\":\"FTQ\",\"volumeValue\":905.831}},{\"equipmentIdentifier\":\"EQUIPMENTIDENTIFIER_rFvz6Ilf\",\"packageCount\":1,\"grossWeight\":{\"weightType\":\"LBR\",\"weightValue\":101.212},\"grossVolume\":{\"volumeType\":\"FTQ\",\"volumeValue\":140.138}}]}}},{\"lineNumber\":3862,\"outerPackage\":{\"packageDetails\":{\"count\":1,\"typeCode\":\"TYPECODE_KLiZN\",\"typeValue\":\"TYPEVALUE_rRSGD\",\"typeDescription\":\"TYPEVALUE_Sy12345\",\"goodsDescription\":\"GOODSDESCRIPTION_w0llbu9O\",\"goodsClassificationType\":\"SchedB\",\"goodsClassificationValue\":\"GOODSCLASSIFICATIONVALUE_2Qdwm3FYs\",\"goodsGrossWeight\":{\"weightType\":\"LBR\",\"weightValue\":317.001},\"goodsGrossVolume\":{\"volumeType\":\"FTQ\",\"volumeValue\":368.204},\"goodsReferences\":[{\"type\":\"UniqueConsignmentNumber\",\"dateFormat\":\"CCYYMMDDHHMM\",\"value\":\"VALUE_EhEWDrH\",\"issueDate\":\"ISSUEDATE_MDrjN3D8\",\"expiryDate\":\"EXPIRYDATE_DwYerzo\"},{\"type\":\"UniqueConsignmentNumber\",\"dateFormat\":\"CCYYMMDD\",\"value\":\"VALUE_Gzndnui\",\"issueDate\":\"ISSUEDATE_oi0YDf7Za\",\"expiryDate\":\"EXPIRYDATE_8fvMnvH\"}],\"marks\":[\"_0ACfFgLr\",\"_G63D6No8\"],\"outOfGaugeDetails\":{\"length\":{\"type\":\"Feet\",\"value\":264.526},\"width\":{\"type\":\"Feet\",\"value\":521.498},\"height\":{\"type\":\"Meter\",\"value\":229.276}},\"splitGoodsDetailsList\":[{\"equipmentIdentifier\":\"EQUIPMENTIDENTIFIER_xji6H3pLD\",\"packageCount\":1,\"grossWeight\":{\"weightType\":\"KGM\",\"weightValue\":30.03},\"grossVolume\":{\"volumeType\":\"MTQ\",\"volumeValue\":940.293}},{\"equipmentIdentifier\":\"EQUIPMENTIDENTIFIER_0KjIvW\",\"packageCount\":1,\"grossWeight\":{\"weightType\":\"LBR\",\"weightValue\":805.689},\"grossVolume\":{\"volumeType\":\"MTQ\",\"volumeValue\":470.73}}]}}}]}";
                            ConfirmPendingMessage carrierRequest = customDeserialize(ConfirmPendingMessage.class, responseString, errors);
                            if (!errors.isEmpty()) {
                                throw new BookingValidationException(responseString, errors, carrierRequest, null);
                            }
                            // exit for legacy bookings
                            if (carrierRequest.getInttraReference() != null && carrierRequest.getInttraReference().length() < 14) {
                                return true;
                            }
                            if (carrierRequest.getBookingState() != null) {
                                switch (carrierRequest.getBookingState()) {
                                    case CONFIRM:
                                        applyService(carrierRequest, PartyRole.Carrier, bookingService::confirm, BookingState.CONFIRM, metaData);
                                        break;
                                    case PENDING:
                                        applyService(carrierRequest, PartyRole.Carrier, bookingService::pending, BookingState.PENDING, metaData);
                                        break;
                                    case REPLACE:
                                        applyService(carrierRequest, PartyRole.Carrier, bookingService::replace, BookingState.REPLACE, metaData);
                                        break;
                                    case DECLINE:
                                        DeclineMessage declineMessage = customDeserialize(DeclineMessage.class, responseString, errors);
                                        applyService(declineMessage, PartyRole.Carrier, bookingService::decline, BookingState.DECLINE, metaData);
                                        break;
                                    default:
                                        throw new InternalException("In context: " + contextCode +
                                                ", unrecognized message: " + responseString);
                                }
                            }
                            break;
                        default:
                            throw new InternalException(("Unrecognized context code: " + responseString));
                    }
                } catch (AuthorizationException e) {
                    log.error("Authorization Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
                } catch (BookingNotFoundException e) {
                    log.error("Booking Not Found Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
                } catch (ResolutionException e) {
                    log.error("Authorization Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
                } catch (BookingValidationException e) {
                    log.error("Validation Exception occurred in processing message: ", e);
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(),
                            validationErrorsToResponse(e.getErrors()), metaData);
                } catch (StateTransitionException e) {
                    log.error(e.getMessage());
                    outboundService.processBusinessErrors(e.getContract(), e.getEnrichedAttributes(), codedToResponse(e), metaData);
                } catch (InternalException e) {
                    log.error(e.getMessage());
                    outboundService.processInternalError(e.getContract(), e, metaData);
                } catch (Exception e) {
                    log.error("Unexpected exception occurred", e);
                    InternalException internalException = new InternalException("Unexpected exception occurred.", e);
                    outboundService.processInternalError(null, internalException, metaData);
                }
            }
        }
        return true;
    }

    private <T extends Contract> void applyService(T message, PartyRole role,
                                                   BookingServiceFunction<T> service, BookingState validState, MetaData metaData) {
        Client principal = Client.builder().clientId(EDI_CLIENT).build();

        if (message.getTransactionContact() != null) {
            if (message.getTransactionContact().getEmails() != null
                && message.getTransactionContact().getEmails().size() > 0) {
                principal.setCreatedBy(message.getTransactionContact().getEmails().get(0));
            }
            principal.setClientName(message.getTransactionContact().getName());
        }
        
        Party party = partyLocator.resolveParty(message.getParty(role), INTTRA_ID);
        if (party == null || StringUtils.isBlank(party.getPartyId())) {
            log.error("No submitter found.");
            throw new RuntimeException("No submitter found.");
        }
        principal.setCompanyId(Integer.parseInt(party.getPartyId()));
        principal.setCompanyName(party.getPartyName());
        final BookingResult result = service.accept(principal, message, Channel.EDI, metaData);

    }

    protected <T> T convertFromJson(String json, Class<T> type) {
        return Json.fromJsonString(json, type);
    }

    @FunctionalInterface
    public interface BookingServiceFunction<T extends Contract> {
        BookingResult accept(InttraPrincipal t, T u, Channel v, MetaData m);
    }

    private <T extends CodedException> MultivaluedHashMap<String, String> codedToResponse(CodedException coded) {
        MultivaluedHashMap<String, String> errors = new MultivaluedHashMap<>(1);

        errors.putSingle(coded.getCode(), coded.getMessage());
        return errors;
    }

    private MultivaluedHashMap<String, String> validationErrorsToResponse(List<ValidationError> validationErrors) {
        MultivaluedHashMap<String, String> errors = new MultivaluedHashMap<>();
        for (ValidationError error: validationErrors) {
            errors.add(error.getCode(), error.getMessage());
        }
        return errors;
    }

    private <T> T customDeserialize(Class<T> contractType, String responseString, List<ValidationError> errors) throws IOException {
        // TODO : Optimize object mapper instantiation since it is a heavy object
        JsonFactory factory = new JsonFactory();
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule simpleModule = new SimpleModule();
        simpleModule.setDeserializerModifier(new BeanDeserializerModifier() {
            @Override
            public JsonDeserializer<?> modifyEnumDeserializer(DeserializationConfig config,
                                                              JavaType type,
                                                              BeanDescription beanDescription,
                                                              JsonDeserializer<?> deserializer) {
                return new EnumDeserializer(beanDescription.getBeanClass(), errors);
            }

            @Override
            public JsonDeserializer<?> modifyDeserializer(DeserializationConfig config,
                                                          BeanDescription beanDescription,
                                                          JsonDeserializer<?> deserializer) {
                if (beanDescription.getBeanClass() == Integer.class
                        || beanDescription.getBeanClass() == Double.class
                        || beanDescription.getBeanClass() == Long.class) {
                    return new NumberDeserializer(beanDescription.getBeanClass(), errors);
                }
                return deserializer;
            }
        });
        mapper.registerModule(simpleModule);
        JsonParser parser = factory.createParser(responseString);
        return mapper.readValue(parser, contractType);
    }

}

