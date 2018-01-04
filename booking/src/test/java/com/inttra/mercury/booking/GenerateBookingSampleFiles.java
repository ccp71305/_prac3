package com.inttra.mercury.booking;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.*;
import com.inttra.mercury.booking.model.Common.Types.*;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.*;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRReferenceType;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionLocationDateType;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionLocationType;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.*;
import com.inttra.mercury.booking.model.INTTRACommon.Types.*;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.SerializationConfig;
import org.codehaus.jackson.schema.JsonSchema;
import org.junit.Test;

import java.io.File;
import java.lang.invoke.WrongMethodTypeException;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Random;


public class GenerateBookingSampleFiles {


    public void generateSchema() throws Exception{
        org.codehaus.jackson.map.ObjectMapper mapper = new ObjectMapper();
        mapper.configure(SerializationConfig.Feature.WRITE_ENUMS_USING_TO_STRING, true);
        JsonSchema schema = mapper.generateJsonSchema(BookingRequestContract.class);
        String value = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(schema);;
        System.out.println(value);

        schema = mapper.generateJsonSchema(BookingConfirmContract.class);
        mapper.writerWithDefaultPrettyPrinter().writeValueAsString(schema);;
        System.out.println(value);
    }


    @Test
    public void generateBookingFiles() throws Exception{

        String filePath = System.getProperty("user.dir") + "\\BookingRequestSample.json";
        WriteToFile(getBookingMaxRequest2(),filePath);

        filePath = System.getProperty("user.dir") + "\\BookingConfirmSample.json";
        WriteToFile(getBookingMaxConfirm(),filePath);

    }

    private void WriteToFile(Contract contract, String filePath) throws Exception{
        com.fasterxml.jackson.databind.ObjectMapper mapper1 = new com.fasterxml.jackson.databind.ObjectMapper();
        mapper1.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        mapper1.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        File file = new File(filePath);
        if(file.exists()){
            file.delete();
        }
        mapper1.writerWithDefaultPrettyPrinter().writeValue(file,contract);
        System.out.println("File saved: " + filePath);
    }

    private BookingRequestContract getBookingMaxRequest2()throws  Exception{

        return (BookingRequestContract)getObject(BookingRequestContract.class);
    }

    private BookingConfirmContract getBookingMaxConfirm() throws  Exception{
        return (BookingConfirmContract)getObject(BookingConfirmContract.class);
    }

    private Object getObject(Class objectClass) throws Exception{

        Method setMethod;
        String setMethodName;
        Object resultObj = null;
        Object object = null;
        String fieldName = "";

        try {
            if (objectClass.equals(String.class) || objectClass.equals(Integer.class) || objectClass.isEnum() || objectClass.equals(BigInteger.class)
                    || objectClass.equals(BigDecimal.class) || objectClass.equals(Boolean.class)) {
                    resultObj = getData(objectClass,"");
                    return resultObj;
            } else {
                object = objectClass.getConstructor().newInstance();
                List<Field> allFields = new ArrayList<Field>();
                for (Field field : getAllFields(allFields,objectClass)) {
                    setMethodName = getSetMethodName(field.getName());
                    setMethod = objectClass.getMethod(setMethodName, field.getType());
                    fieldName = field.getName();

                    try {
                        if (field.getType().equals(String.class) ||
                                field.getType().isEnum() ||
                                field.getType().equals(Integer.class) ||
                                field.getType().equals(BigInteger.class) ||
                                field.getType().equals(BigDecimal.class) ||
                                field.getType().equals(Boolean.class) ) {
                            resultObj = getData(field.getType(),field.getName());
                        } else if (field.getType().equals(List.class)) {
                            resultObj = getListObject(field);
                        } else if (field.getType().getName().contains("com.inttra.mercury.booking.model")) {
                            resultObj = getObject(field.getType());
                        }

                    } catch (Exception ex) {
                        System.out.println("Error1: " + ex.getMessage());
                    }
                    setMethod.invoke(object, resultObj);

                }
            }
        }
        catch(Exception ex) {
            System.out.println("Error2: " + fieldName + " : " + ex.getMessage());
        }

        return object;
    }

    private List<Field> getAllFields(List<Field> fields, Class<?> type) {
        fields.addAll(Arrays.asList(type.getDeclaredFields()));

        if (type.getSuperclass() != null) {
            getAllFields(fields, type.getSuperclass());
        }

        return fields;
    }



    private Object getData(Class classObject, String fieldName){
        Object resultObj = null;
        if (classObject.equals(String.class)) {
            if(fieldName.toLowerCase().contains("datevalue")){
                DateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
                java.util.Date date = new Date();
                resultObj =  dateFormat.format(date).toString();
            }
            else {
                resultObj = TestSupport.genRandomString(fieldName.toUpperCase() + "_");
            }
        } else if (classObject.isEnum()) {
            resultObj = TestSupport.getRandomEnumValue(classObject);
        } else if(classObject.equals(Integer.class)){
            resultObj = TestSupport.getRandomNumber();
        } else if(classObject.equals(BigInteger.class)){
            resultObj = BigInteger.valueOf(TestSupport.getRandomNumber());
        } else if(classObject.equals(BigDecimal.class)){
            resultObj = BigDecimal.valueOf(TestSupport.getRandomDoubleValue());
        }else if(classObject.equals(Boolean.class)){
            resultObj = true;
        }else if(classObject.equals(List.class)){
            resultObj = null;
        }else if (classObject.getName().contains("com.inttra.mercury.booking.model")) {
            resultObj = null;
        }

        return resultObj;
    }

    private Object getListObject(Field field) throws Exception{
        ParameterizedType pt = (ParameterizedType) field.getGenericType();
        Type type =  pt.getActualTypeArguments()[0];
        Class clazz = Class.forName("java.util.ArrayList");
        Object result = clazz.newInstance();
        Method addMethod = result.getClass().getMethod("add",Object.class);

        addMethod.invoke(result,getObject(Class.forName(type.getTypeName())));
        addMethod.invoke(result,getObject(Class.forName(type.getTypeName())));

        return result;
    }

    private String getSetMethodName(String fieldName){
        return "set"+fieldName.substring(0,1).toUpperCase() + fieldName.substring(1,fieldName.length());
    }


    // region Obsolete methods
    /*
    private BookingRequestContract getBookingMaxRequest()throws  Exception{
        BookingRequestContract requestContract = new BookingRequestContract();
        requestContract.setBookingState(BookingRequestStateType.BookingRequest);

        BRProperties properties = new BRProperties();
        properties.setSenderID(TestSupport.genRandomString("SENDER_ID_"));
        properties.setPayloadID(TestSupport.genRandomString("PAYLOAD_ID_"));
        properties.setMessageDate(new Date("20171222", DateFormat.CCYYMMDD));
        properties.setCreationDate(new Date("20171222", DateFormat.CCYYMMDD));
        properties.setInttraReference(TestSupport.genRandomString("INTTRA_REFERENCE_ID_"));
        properties.setCurrentVersionIdentifier(TestSupport.genRandomString("CURR_VERS_IDENT_"));
        properties.setTransactionSequence(BigInteger.valueOf(TestSupport.getRandomNumber()));
        properties.setBookingId(TestSupport.genRandomString("BOOKING_ID_"));
        properties.setCarrierReferenceNumber(TestSupport.genRandomString("CAR_REF"));
        properties.setShipmentId(TestSupport.genRandomString("SHIPPMENT_ID_"));
        properties.setTransactionContact(getSampleContact("TRAN"));
        properties.setContractVersion(TestSupport.genRandomString("CONTRACTVERSION_"));

        // PartyIdentifiers
        properties.addPartyWithAccess(new PartyIdentifier(PartyIdentifierType.INTTRACompanyID,TestSupport.getRandomNumber().toString()));
        properties.addPartyWithAccess(new PartyIdentifier(PartyIdentifierType.INTTRACompanyID,TestSupport.getRandomNumber().toString()));

        properties.setTotalEquipmentCount(BigInteger.valueOf(TestSupport.getRandomNumber()));
        properties.setTotalPackageCount(BigInteger.valueOf(TestSupport.getRandomNumber()));
        properties.setTotalGrossWeight(TestSupport.genRandomWeight());
        properties.setTotalGrossVolume(TestSupport.genRandomVolume());
        properties.setCargoHazardousIndicator(false);
        properties.setCargoEnvironmentalPollutantIndicator(true);
        properties.setCargoControlledEnvironmentIndicator(false);
        properties.setCargoOutofGaugeIndicator(false);
        properties.setMoveType(TestSupport.getRandomEnumValue(MoveType.class));
        properties.setServiceType(TestSupport.getRandomEnumValue(ServiceType.class));
        properties.setComplianceDetails(new ManifestFiler());

        BRTransaction transaction = new BRTransaction();
        // General Comments
        transaction.addGeneralComment(TestSupport.genRandomSentence());
        transaction.addGeneralComment(TestSupport.genRandomSentence());

        // Routing Instruction
        transaction.addRoutingInstruction(TestSupport.genRandomSentence());
        transaction.addRoutingInstruction(TestSupport.genRandomSentence());


        // TransactionLocations
        transaction.addTransactionLocation(getTransactionLocation());
        transaction.addTransactionLocation(getTransactionLocation());
        transaction.addTransactionLocation(getTransactionLocation());

        // Charges
        transaction.addCharge(getCharge("CHARGE01"));
        transaction.addCharge(getCharge("CHARGE02"));
        transaction.addCharge(getCharge("CHARGE03"));
        transaction.addCharge(getCharge("CHARGE04"));

        // BRReferences
        transaction.addReference(getReference());
        transaction.addReference(getReference());
        transaction.addReference(getReference());
        transaction.addReference(getReference());

        // TransactionParties.
        transaction.addTransactionParty(getTransactionParty("TRAN_PARTY_1_"));
        transaction.addTransactionParty(getTransactionParty("TRAN_PARTY_2_"));
        transaction.addTransactionParty(getTransactionParty("TRAN_PARTY_3_"));
        transaction.addTransactionParty(getTransactionParty("TRAN_PARTY_4_"));


        // TransportLeg
        transaction.addTransportLeg(getLeg());
        transaction.addTransportLeg(getLeg());
        transaction.addTransportLeg(getLeg());


        requestContract.setProperties(properties);
        requestContract.setTransaction(transaction);

        return requestContract;

    }

    private BRLeg getLeg() throws Exception{
        BRLeg brLeg = new BRLeg();
        brLeg.setSequenceNumber(TestSupport.genRandomString("SEQ_NO_"));
        brLeg.setStage(TestSupport.getRandomEnumValue(TransportStageType.class));
        brLeg.setCarrierScac(TestSupport.genRandomString("CARRIER_SCAC_"));
        brLeg.setMode(TestSupport.getRandomEnumValue(TransportModeType.class));
        brLeg.setMeans(TestSupport.getRandomEnumValue(TransportMeansType.class));
        brLeg.setVesselName(TestSupport.genRandomString("VESSEL_NAME_"));
        brLeg.setLloydsCode(TestSupport.genRandomString("LLOYDS_CODE_"));
        brLeg.setVesselFlagCountry(new Country(CountryCodeType.ISO,"US"));
        brLeg.setServiceName(TestSupport.genRandomString("SERVICE_NAME_"));
        brLeg.setConveyanceNumber(TestSupport.genRandomString("CONVENCE_NO_"));

        TransportLocationDate date = new TransportLocationDate();
        date.setType(TestSupport.getRandomEnumValue(TransportLocationDateType.class));
        date.setDateFormat(DateFormat.CCYYMMDD);
        date.setDateValue("20180101");

        TransportLocation startLocation = getLocation(TransportLocation.class);
        startLocation.setLocationDate(date);

        brLeg.setStartLocation(startLocation);

        TransportLocation endLocation = getLocation(TransportLocation.class);
        endLocation.setLocationDate(date);

        brLeg.setEndLocation(endLocation);

        return brLeg;
    }

    private BREquipment getEquipment() throws  Exception{
        BREquipment equipment = new BREquipment();
        equipment.setCount(TestSupport.getRandomNumber());
        equipment.setIdentifierIsActual(true);
        equipment.setIdentifierValue(TestSupport.genRandomString("IDENTFIER_VAL_"));
        equipment.setEquipmentSizeCode(
                new EquipmentSizeCode(
                        TestSupport.getRandomEnumValue(EquipmentSizeCodeType.class),
                        BigDecimal.valueOf(TestSupport.getRandomDoubleValue()),
                        TestSupport.genRandomString("CODE_DESCRIP_")));

        equipment.setSupplierType(TestSupport.getRandomEnumValue(EquipmentSupplierType.class));
        equipment.setServiceType(TestSupport.getRandomEnumValue(ServiceType.class));
        equipment.setFullIndicator(true);
        equipment.setNetWeight(TestSupport.genRandomWeight());
        equipment.setNetVolume(TestSupport.genRandomVolume());

        equipment.addReference(new EquipmentReference(TestSupport.getRandomEnumValue(EquipmentReferenceType.class),TestSupport.genRandomString("REF_VALUE_")));
        equipment.addReference(new EquipmentReference(TestSupport.getRandomEnumValue(EquipmentReferenceType.class),TestSupport.genRandomString("REF_VALUE_")));
        equipment.addReference(new EquipmentReference(TestSupport.getRandomEnumValue(EquipmentReferenceType.class),TestSupport.genRandomString("REF_VALUE_")));

        equipment.addComment(TestSupport.genRandomSentence());
        equipment.addComment(TestSupport.genRandomSentence());

        ReeferDetails reeferDetails = new ReeferDetails();
        reeferDetails.setInactiveReeferIndicator(true);
        reeferDetails.setTemperature(TestSupport.genRandomTemperature());
        reeferDetails.setVentSetting(TestSupport.getRandomEnumValue(VentSettingType.class));
        reeferDetails.setAirFlow(TestSupport.genRandomAirFlowValue());
        reeferDetails.setHumidificationRequested(false);
        reeferDetails.setHumidityPercentage(TestSupport.genRandomHumidityPercentage());
        reeferDetails.setGensetRequested(true);







        return equipment;
    }

    private BRReference getReference(){
        BRReference reference = new BRReference();
        reference.setReferenceType(TestSupport.getRandomEnumValue(BRReferenceType.class));
        reference.setIssueDate("20171222");
        reference.setExpiryDate("20181222");
        reference.setDateFormat(DateFormat.CCYYMMDD);
        return reference;
    }

    private BRTransactionParty getTransactionParty(String prefix) throws  Exception{
        BRTransactionParty party = getParty(BRTransactionParty.class, BRTransactionPartyRole.class,prefix);
        party.addRequestedDocument(
                new Document( TestSupport.getRandomEnumValue(BillOfLadingType.class),
                        TestSupport.getRandomEnumValue(BillOfLadingStatusType.class),
                        TestSupport.getRandomNumber(),
                        TestSupport.genRandomString("HOUSEBILLNO_1_")));
        party.addRequestedDocument(
                new Document( TestSupport.getRandomEnumValue(BillOfLadingType.class),
                        TestSupport.getRandomEnumValue(BillOfLadingStatusType.class),
                        TestSupport.getRandomNumber(),
                        TestSupport.genRandomString("HOUSEBILLNO_2_")));

        return party;
    }

    private BRCharge getCharge(String prefix) throws Exception {
        BRCharge charge = new BRCharge();
        charge.setChargeType(TestSupport.getRandomEnumValue(ChargeType.class));
        charge.setPaymentTerm(TestSupport.getRandomEnumValue(PaymentTermType.class));

        // ChargeParty
        ChargeParty chargeParty = getParty(ChargeParty.class,ChargePartyRoleType.class,prefix);
        charge.setChargeParty(chargeParty);
        return charge;
    }

    private <E> E getLocation(Class<E> locationClass) throws  Exception{
        Object locationObject = locationClass.getConstructor().newInstance(); // use No arguments Contructor.
        Object methodParameter = null ;
        Method method = null;

        // location Identifier Type
        methodParameter = TestSupport.getRandomEnumValue(LocationIdentifierType.class);
        method = locationObject.getClass().getMethod("setIdentifierType",LocationIdentifierType.class);
        method.invoke(locationObject,methodParameter);

        // Location Identifier Value.
        methodParameter = TestSupport.genRandomString("LOCATION_IDENTIFIER_");
        method = locationObject.getClass().getMethod("setIdentifierValue",String.class);
        method.invoke(locationObject,methodParameter);


        // Set City
        methodParameter = "PARSIPPANY";
        method = locationObject.getClass().getMethod("setCity",String.class);
        method.invoke(locationObject,methodParameter);

        // Set SubDivision
        methodParameter = TestSupport.genRandomString("SUB_DIV_");
        method = locationObject.getClass().getMethod("setSubdivision",String.class);
        method.invoke(locationObject,methodParameter);

        // Set Country
        methodParameter = new Country(CountryCodeType.ISO,"US");
        method = locationObject.getClass().getMethod("setCountry",Country.class);
        method.invoke(locationObject,methodParameter);

        // Set SystemLiteral
        methodParameter = TestSupport.genRandomString("SYS_LITERAL_");
        method = locationObject.getClass().getMethod("setLocationSystemLiteral",String.class);
        method.invoke(locationObject,methodParameter);

        return (E) locationObject;
    }

    private <E> E getParty(Class<E> partyClass , Class classRoleEnums,String prefix) throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {

        Object partyObject = partyClass.getConstructor().newInstance(); // use No arguments Contructor.
        Object methodParameter = null ;
        Method method = null;

        // Set Role.
        methodParameter = TestSupport.getRandomEnumValue(classRoleEnums);
        method = partyObject.getClass().getMethod("setRole",classRoleEnums);
        method.invoke(partyObject,methodParameter);

        // set InttraCompanyID
        methodParameter = TestSupport.getRandomNumber().toString();
        method = partyObject.getClass().getMethod("setPartyINTTRACompanyId",String.class);
        method.invoke(partyObject,methodParameter);

        //set partyAlias
        methodParameter = TestSupport.genRandomString("ALIAS_");
        method = partyObject.getClass().getMethod("setPartyAlias",String.class);
        method.invoke(partyObject,methodParameter);

        // set PartyName
        methodParameter = TestSupport.genRandomString(prefix);
        method = partyObject.getClass().getMethod("setPartyName",String.class);
        method.invoke(partyObject,methodParameter);

        // setDunsNumber
        methodParameter = prefix + TestSupport.getRandomNumber().toString();
        method = partyObject.getClass().getMethod("setDunsNumber",String.class);
        method.invoke(partyObject,methodParameter);

        // setPassThroughCode
        methodParameter = prefix + TestSupport.genRandomString("PASSTHRU_");
        method = partyObject.getClass().getMethod("setPassThroughCode",String.class);
        method.invoke(partyObject,methodParameter);

        // set Address
        methodParameter = getAddress(true);
        method = partyObject.getClass().getMethod("setAddress",Address.class);
        method.invoke(partyObject,methodParameter);

        //Add Contact 1
        methodParameter = getSampleContact(prefix + "_CNCT01");
        method = partyObject.getClass().getMethod("addContact",Contact.class);
        method.invoke(partyObject,methodParameter);

        //Add Contact 2
        methodParameter = getSampleContact(prefix + "_CNCT02");
        method = partyObject.getClass().getMethod("addContact",Contact.class);
        method.invoke(partyObject,methodParameter);

        //Add Contact 3
        methodParameter = getSampleContact(prefix + "_CNCT03");
        method = partyObject.getClass().getMethod("addContact",Contact.class);
        method.invoke(partyObject,methodParameter);

        //Add Contact 4
        methodParameter = getSampleContact(prefix + "_CNCT04");
        method = partyObject.getClass().getMethod("addContact",Contact.class);
        method.invoke(partyObject,methodParameter);

        return  (E) partyObject;
    }

    private Address getAddress(boolean isStructural){
        Address address = new Address();
        if(!isStructural) {
            address.setUnstructuredAddress01(TestSupport.genRandomString("UNSTRUCTURED_ADD01_"));
            address.setUnstructuredAddress02(TestSupport.genRandomString("UNSTRUCTURED_ADD02_"));
            address.setUnstructuredAddress03(TestSupport.genRandomString("UNSTRUCTURED_ADD03_"));
            address.setUnstructuredAddress04(TestSupport.genRandomString("UNSTRUCTURED_ADD04_"));
        }
        else{
            address.setStreet01(TestSupport.genRandomString("STRUCTURED_ADD01_"));
            address.setStreet02(TestSupport.genRandomString("STRUCTURED_ADD02_"));
            address.setCity("PARSIPPANY");
            address.setState("NEWJERSEY");
            address.setPostalCode("07054");
            address.setCountry(new Country(CountryCodeType.ISO,"US"));
        }
        return address;
    }

    private BRTransactionLocation getTransactionLocation() throws Exception{
        BRTransactionLocation transactionLocation = getLocation(BRTransactionLocation.class);
        BRTransactionLocationDate date = new BRTransactionLocationDate();
        date.setType(TestSupport.getRandomEnumValue(BRTransactionLocationDateType.class));
        date.setDateValue("20171222");
        date.setDateFormat(DateFormat.CCYYMMDD);

        transactionLocation.setLocationType(TestSupport.getRandomEnumValue(BRTransactionLocationType.class));
        transactionLocation.setLocationDate(date);

        return transactionLocation;
    }

    private Contact getSampleContact(String prefix){
        Contact cntct = new Contact();
        cntct.setName(TestSupport.genRandomString(prefix+"_CNTCTNAME") );
        cntct.setContactType(TestSupport.getRandomEnumValue(ContactType.class));
        cntct.addEmail(prefix + "_Test1@Inttra.com");
        cntct.addEmail(prefix + "_Test2@Inttra.com");
        cntct.addFax(TestSupport.getRandomNumber().toString());
        cntct.addFax(TestSupport.getRandomNumber().toString());
        cntct.addPhone(TestSupport.getRandomNumber().toString());
        cntct.addPhone(TestSupport.getRandomNumber().toString());
        return  cntct;
    }

    */

    //endregion Obsolete methods
}
