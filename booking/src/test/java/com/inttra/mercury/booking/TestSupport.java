package com.inttra.mercury.booking;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.HumidityPercentage;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AirFlowType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HumidityPercentageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.structuralvalidator.common.exceptions.EdiValidationException;
import com.inttra.mercury.structuralvalidator.common.structuralvalidation.StructuralValidator;
import com.inttra.mercury.transformer.transformer.TransformationProcessor;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.core.SearchResult;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class TestSupport {

    private static final String CURRENT_DATE_TEMPLATE = "${currentdate}";
    private static final String FUTURE_DATE_TEMPLATE = "${futuredate}";

	public static final Map<String, String> LATIN_1_ACCENTED = CollectionSupport.map(
			"\u00C0","A",
			"\u00C1","A",
			"\u00C2","A",
			"\u00C3","A",
			"\u00C4","A",
			"\u00C5","A",
			"\u00C6","AE",
			"\u00C7","C",
			"\u00C8","E",
			"\u00C9","E",
			"\u00CA","E",
			"\u00CB","E",
			"\u00CC","I",
			"\u00CD","I",
			"\u00CE","I",
			"\u00CF","I",
			"\u00D1","N",
			"\u00D2","O",
			"\u00D3","O",
			"\u00D4","O",
			"\u00D5","O",
			"\u00D6","O",
			"\u00D8","O",
			"\u00D9","U",
			"\u00DA","U",
			"\u00DB","U",
			"\u00DC","U",
			"\u00DD","Y",
			"\u00DF","SS",
			"\u00E0","a",
			"\u00E1","a",
			"\u00E2","a",
			"\u00E3","a",
			"\u00E4","a",
			"\u00E5","a",
			"\u00E6","a",
			"\u00E7","c",
			"\u00E8","e",
			"\u00E9","e",
			"\u00EA","e",
			"\u00EB","e",
			"\u00EC","i",
			"\u00ED","i",
			"\u00EE","i",
			"\u00EF","i",
			"\u00F0","o",
			"\u00F1","n",
			"\u00F2","o",
			"\u00F3","o",
			"\u00F4","o",
			"\u00F5","o",
			"\u00F6","o",
			"\u00F8","o",
			"\u00F9","u",
			"\u00FA","u",
			"\u00FB","u",
			"\u00FC","u",
			"\u00FD","y",
			"\u00FF","y");
    
	public static final String ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
	
	public static final String ALPHABET_WITH_LATIN_1_ACCENTED = ALPHABET + 
    		LATIN_1_ACCENTED.keySet().stream().collect(Collectors.joining());
	
    private static final Random random = new Random();
    
    private static final String DATE_FORMAT = "uuuuMMdd";
    private static final String DATE_FORMAT_DISPLAY = "dd-MMM-yyyy";

    public static final String genRandomString(String prefix) {
        return genRandomString(prefix, 5 + random.nextInt(5));
    }
    
    public static final String genRandomString(String prefix, int numChars) {
    	return genRandomString(prefix, numChars, ALPHABET);
    }

    public static final String genRandomString(String prefix, int numChars, String alphabet) {
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = 0, alen = alphabet.length(); i < numChars; i++) {
            sb.append(alphabet.charAt(random.nextInt(alen)));
        }
        return sb.toString();
    }

    /** Generate a string of random words separated by a space. */
    public static final String genRandomSentence() {
        StringBuilder sb = new StringBuilder();
        int numWords = 5 + random.nextInt(25);
        for (int i = 0; i < numWords; i++) {
            sb.append(genRandomString(""));
            if (i < numWords - 1) {
                sb.append(" ");
            } else {
                sb.append(". ");
            }
        }
        return sb.toString();
    }
    
    public static final int genRandomInt(int min, int max) {
    	return random.nextInt((max - min) + 1) + min;
    }
    
    public static final String genRandomNumericString(int min, int max) {
    	return String.valueOf(genRandomInt(min, max));
    }
    
    public static final double genRandomDouble() {
    	return random.nextDouble();
    }

    public static final InputStream getResource(String resource) {
        return TestSupport.class.getClassLoader().getResourceAsStream(resource);
    }

	public static final String getResourceAsString(String resource) throws IOException {
		return getResourceAsString(resource, Charset.defaultCharset());
	}
	
	@SuppressWarnings("resource")
	public static final String getResourceAsString(String resource, Charset charset) throws IOException {
		try (InputStream inputStream = TestSupport.class.getClassLoader().getResourceAsStream(resource); 
				Scanner scanner = new Scanner(inputStream, charset.name()).useDelimiter("\\A")) {
			return scanner.hasNext() ? scanner.next() : "";
		}
	}

    public static final <E> E getJsonResource(String resource, Class<E> clazz) {
        try {
            return JsonSupport.OBJECT_MAPPER.readValue(getResource(resource), clazz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public static final <E> E getJsonResource(String resource, TypeReference<E> typeReference) {
        try {
            return JsonSupport.OBJECT_MAPPER.readValue(getResource(resource), typeReference);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static final <E extends Contract> E getEdiContractResource(String resource, Class<E> clazz) throws Exception {
    	return getEdiContractResource(resource, clazz, Charset.defaultCharset());
    }
    
    public static final <E extends Contract> E getEdiContractResource(String resource, Class<E> clazz, Charset charset) throws Exception {
    	String json = getEdiContractResourceAsString(resource, clazz, charset);
    	return JsonSupport.OBJECT_MAPPER.readValue(json, clazz);
    }
    
    public static final <E extends Contract> String calcTransformName(Class<E> clazz) {
    	if (clazz.equals(BookingRequestContract.class) || clazz.equals(CancelMessage.class)) {
    		return "IFTMBF_D99B_IN_V1";
    	}
    	else if (clazz.equals(ConfirmPendingMessage.class) || clazz.equals(DeclineMessage.class) || clazz.equals(DeclineReplaceMessage.class)) {
    		return "IFTMBC_D99B_IN_V1";
    	}
    	else {
    		throw new IllegalArgumentException(String.format("Unsupported class %s", clazz));
    	}
    }
    
    public static final <E extends Contract> String getEdiContractResourceAsString(String resource, Class<E> clazz, Charset charset) throws Exception {
    	String inputEdi = getResourceAsString(resource, charset).replaceAll("(\r|\n)+", "").trim();
    	String json = new TransformationProcessor(null).transform(calcTransformName(clazz), new String[] { inputEdi } );
    	return json;
    }
    
    public static final <E extends Contract> MultivaluedHashMap<String, String> doStructuralValidation(String resource, Class<E> clazz, Charset charset) throws Exception {
    	String inputEdi = getResourceAsString(resource, charset).replaceAll("(\r|\n)+", "").trim();
    	String transformName = calcTransformName(clazz);
    	String transformed = new TransformationProcessor(null).transform(transformName + "_STRUCT", new String[] { inputEdi });
    	StructuralValidator structuralValidator = new StructuralValidator();
    	String result = structuralValidator.validation(transformName, transformed);
        MultivaluedHashMap<String, String> errors = new MultivaluedHashMap<>();
    	if (StringUtils.isBlank(result)) {
    		for (EdiValidationException error : structuralValidator.customEdiValidations(transformName, transformed)) {
    			errors.add(error.getCode(), error.getMessage());
    		}
    	}
    	return errors;
    }

    public static <E> E getRandomEnumValue(Class<E> enumObj) {
        return enumObj.getEnumConstants()[new Random().nextInt(enumObj.getEnumConstants().length)];
    }

    public static final Integer getRandomNumber() {
        return new Random().nextInt(10000);
    }

    public static final Double getRandomDoubleValue() {
        return new Random().nextDouble() * 1000;
    }

    public static final Weight genRandomWeight() {
        return new Weight(
            getRandomEnumValue(WeightType.class),
            TestSupport.getRandomDoubleValue().toString());
    }

    public static final Volume genRandomVolume() {
        return new Volume(
            getRandomEnumValue(VolumeType.class),
                TestSupport.getRandomDoubleValue().toString());
    }

    public static final Temperature genRandomTemperature() {
        return new Temperature(
            getRandomEnumValue(TemperatureType.class),
                TestSupport.genRandomString(""));
    }

    public static final AirFlow genRandomAirFlowValue() {
        return new AirFlow(
            getRandomEnumValue(AirFlowType.class),
                TestSupport.getRandomDoubleValue());
    }

    public static final HumidityPercentage genRandomHumidityPercentage() {
        return new HumidityPercentage(
            getRandomEnumValue(HumidityPercentageType.class),
                TestSupport.getRandomDoubleValue());
    }

    /** Generate a Object for a given class */
    public static Object getObject(Class objectClass) throws Exception {

        Method setMethod;
        String setMethodName;
        Object resultObj = null;
        Object object = null;
        String fieldName = "";

        try {
            if (isClassPrimitiveOrEnum(objectClass) ) {
                resultObj = getData(objectClass, "");
                return resultObj;
            } else {
                object = objectClass.getConstructor().newInstance();
                List<Field> allFields = new ArrayList<Field>();
                for (Field field : getAllFields(allFields, objectClass)) {
                    setMethodName = getSetMethodName(field.getName());
                    setMethod = objectClass.getMethod(setMethodName, field.getType());
                    fieldName = field.getName();

                    try {
                        if (isClassPrimitiveOrEnum(field.getType())) {
                            resultObj = getData(field.getType(), field.getName());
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
        } catch (Exception ex) {
            System.out.println("Error2: " + fieldName + " : " + ex.getMessage());
        }

        return object;
    }

    private static boolean isClassPrimitiveOrEnum(Class className){
        return (className.isPrimitive() || className.isEnum()
            || className.getTypeName().equalsIgnoreCase(Integer.class.getTypeName())
            || className.getTypeName().equalsIgnoreCase(String.class.getTypeName())
            || className.getTypeName().equalsIgnoreCase(BigDecimal.class.getTypeName())
            || className.getTypeName().equalsIgnoreCase(BigInteger.class.getTypeName())
            || className.getTypeName().equalsIgnoreCase(Double.class.getTypeName())
            || className.getTypeName().equalsIgnoreCase(Boolean.class.getTypeName()));
    }



    private static List<Field> getAllFields(List<Field> fields, Class<?> type) {
        fields.addAll(Arrays.asList(type.getDeclaredFields()));

        if (type.getSuperclass() != null) {
            getAllFields(fields, type.getSuperclass());
        }

        return fields;
    }

    private static Object getData(Class classObject, String fieldName) {
        Object resultObj = null;
        if (classObject.equals(String.class)) {
            if (fieldName.toLowerCase().contains("datevalue")) {
                DateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
                java.util.Date date = new Date();
                resultObj = dateFormat.format(date).toString();
            } else {
                resultObj = TestSupport.genRandomString(fieldName.toUpperCase() + "_");
            }
        } else if (classObject.isEnum()) {
            resultObj = TestSupport.getRandomEnumValue(classObject);
        } else if (classObject.getTypeName().equalsIgnoreCase(String.class.getTypeName())) {
            resultObj = TestSupport.getRandomNumber();
        } else if (classObject.getTypeName().equalsIgnoreCase(BigInteger.class.getTypeName())) {
            resultObj = BigInteger.valueOf(TestSupport.getRandomNumber());
        } else if (classObject.getTypeName().equalsIgnoreCase(BigDecimal.class.getTypeName())) {
            resultObj = BigDecimal.valueOf(TestSupport.getRandomDoubleValue());
        } else if (classObject.getTypeName().equalsIgnoreCase(Long.class.getSimpleName())) {
            resultObj = Long.valueOf(TestSupport.getRandomNumber());
        } else if (classObject.getTypeName().equalsIgnoreCase(Double.class.getSimpleName())) {
            resultObj = TestSupport.getRandomDoubleValue();
        } else if (classObject.getTypeName().equalsIgnoreCase(Boolean.class.getSimpleName())) {
        resultObj = true;
        } else if (classObject.equals(List.class)) {
            resultObj = null;
        } else if (classObject.getName().contains("com.inttra.mercury.booking.model")) {
            resultObj = null;
        }

        return resultObj;
    }

    private static Object getListObject(Field field) throws Exception {
        ParameterizedType pt = (ParameterizedType) field.getGenericType();
        Type type = pt.getActualTypeArguments()[0];
        Class clazz = Class.forName("java.util.ArrayList");
        Object result = clazz.newInstance();
        Method addMethod = result.getClass().getMethod("add", Object.class);

        addMethod.invoke(result, getObject(Class.forName(type.getTypeName())));
        addMethod.invoke(result, getObject(Class.forName(type.getTypeName())));

        return result;
    }

    private static String getSetMethodName(String fieldName) {
        return "set"
            + fieldName.substring(0, 1).toUpperCase()
            + fieldName.substring(1, fieldName.length());
    }

	public static final List<String> genRandomStrings(String prefix, int num) {
		return IntStream.range(0, num).mapToObj(x -> genRandomString(prefix)).collect(Collectors.toList());
	}

    public static final List<String> genRandomStringsWithMaxLength(String prefix, int num, int maxLength) {
        return IntStream.range(0, num).mapToObj(x -> genRandomString(prefix, maxLength)).collect(Collectors.toList());
    }

	public static final User genRandomUser(int companyId, String... role) {
		User user = new User();
		user.setUserId(genRandomInt(1500,30000));
		user.setCompanyId(companyId);
		user.setFirstName(genRandomString("FIRST_"));
		user.setSurName(genRandomString("LAST_"));
		user.setUserId(genRandomInt(10000,20000));
		user.setId(String.valueOf(user.getUserId()));
		user.setLoginName(TestSupport.genRandomString("USER_"));
		user.setRoles(Arrays.stream(role).collect(Collectors.toSet()));
		user.setChannel(String.valueOf(Channel.WEB));
		return user;
	}
	
	public static final Client genRandomClient(int companyId, String... role) {
		Client client = new Client();
		client.setClientId(genRandomString("CLIENT_"));
		client.setClientName(client.getClientId());
		client.setId(client.getClientId());
		client.setRoles(Arrays.stream(role).collect(Collectors.toSet()));
		client.setCompanyId(companyId);
		return client;
	}
	
    public static final Geography genRandomGeography(String prefix) {
    	Geography geography = new Geography();
    	geography.setCountryId(TestSupport.genRandomInt(10000,20000));
    	geography.setCountryName(TestSupport.genRandomString(prefix + "COUNTRY_"));
    	geography.setLocationId(TestSupport.genRandomInt(30000,40000));
    	geography.setLocationName(TestSupport.genRandomString(prefix + "LOCATION_"));
    	geography.setSubdivisionName(TestSupport.genRandomString(prefix + "SUBDIVISION_"));
    	geography.setUnLocode(TestSupport.genRandomString(prefix + "UNLOCODE_"));
    	return geography;
    }
    
    public static final Country genRandomCountry(String prefix, Geography geography) {
    	Country country = new Country();
    	country.setId(TestSupport.genRandomInt(50000,60000));
    	List<CountryIdentifier> identifiers = new ArrayList<CountryIdentifier>();
    	identifiers.add(new CountryIdentifier(TestSupport.genRandomInt(70000, 80000),
    			TestSupport.genRandomString(prefix + "_COUNTRY_IDENTIFIER_"), 
    			CountryIdentifierType.ISOAlpha2));
    	country.setIdentifiers(identifiers);
    	country.setStandardName(TestSupport.genRandomString(prefix + "_STANDARD_NAME_"));
    	country.setStatus("ACTIVE");
    	return country;
    }

    public static final Country genRandomCountry() {
        Country country = new Country();
        country.setId(TestSupport.genRandomInt(50000,60000));
        List<CountryIdentifier> identifiers = new ArrayList<CountryIdentifier>();
        identifiers.add(new CountryIdentifier(TestSupport.genRandomInt(70000, 80000),
            TestSupport.genRandomString(TestSupport.genRandomString("ID_", 2)),
            CountryIdentifierType.ISOAlpha2));
        country.setIdentifiers(identifiers);
        country.setStandardName(TestSupport.genRandomString("NAME_"));
        country.setStatus("ACTIVE");
        return country;
    }

    public static final Location genRandomLocation(LocationType locationType) {
        return Location.builder().identifierValue(genRandomString("ID_")).identifierType(LocationIdentifierType.UNLOC)
            .country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
                .countryCodeType(CountryCodeType.ISO).countryCodeValue("US").build())
            .locationType(locationType).city(genRandomString("CITY_")).build();
    }

    public static final LocationAdditionalInfo genRandomEnrichedLocation(LocationType locationType, String identifierValue) {
    	LocationAdditionalInfo location = new LocationAdditionalInfo();
    	location.setIdentifierValue(identifierValue);
    	location.setLocationType(locationType);
    	Geography geography = genRandomGeography(identifierValue + "_GEOGRAPHY_");
    	location.setGeography(geography);
    	Country country = genRandomCountry(identifierValue + "_LOCATION_", geography);
    	location.setCountry(country);
    	location.setCountryIdentifierValue(country.getIdentifiers().get(0).getValue());
    	return location;
    }

    public static String getSystemDate(){
        return LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT));
    }

    public static String getFormattedSystemDate(){
        return LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT_DISPLAY));
    }

    public static String getFutureDate(){
        return LocalDate.now().plusDays(410).format(DateTimeFormatter.ofPattern(DATE_FORMAT));
    }

    public static String formatDate(LocalDate localDate) {
        return localDate.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
    }

    public static String getPastDate(){
        return LocalDate.now().minusDays(410).format(DateTimeFormatter.ofPattern(DATE_FORMAT));
    }

    public static final LocationDate genRandomLocationDate(com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType locationDateType, 
    		com.inttra.mercury.booking.model.Common.Types.DateFormat dateFormat) {
    	LocalDateTime localDateTime = LocalDateTime.now().plusDays(TestSupport.genRandomInt(-30, 30));
    	return new LocationDate(locationDateType, dateFormat.toString(localDateTime), dateFormat);
    }

    public static TransactionParty getTestTransactionParty() {
        return TransactionParty.builder()
            .partyINTTRACompanyId(TestSupport.genRandomString("ID_"))
            .partyRole(PartyRole.values()[0].toString())
            .partyName1(TestSupport.genRandomString("PN_"))
            .build();
    }
    
    public static TransactionParty getTransactionParty(PartyRole role){
        return TransactionParty.builder()
            .partyINTTRACompanyId(String.format("%06d", TestSupport.genRandomInt(800000, 899999)))
            .partyRole(role.toString())
            .partyName1(TestSupport.genRandomString(String.format("PARTY-%s-", role), 5, TestSupport.ALPHABET))
            .build();
    }
    
    public static TransactionParty getNonCodedTransactionParty(PartyRole role){
        return TransactionParty.builder()
            .partyINTTRACompanyId(null)
            .partyRole(role.toString())
            .partyName1(TestSupport.genRandomString(String.format("PARTY-%s-", role), 5, TestSupport.ALPHABET))
            .build();
    }

    public static Equipment getTestEquipment(){
        EquipmentSizeCode equipmentSizeCode = EquipmentSizeCode.builder().sizeCodeType(EquipmentSizeCodeType.ISO.toString())
            .sizeCodeValue("22BO").build();
        return Equipment.builder().equipmentSizeCode(equipmentSizeCode).identifierValue("HLCU7645231").count(1).build();
    }
    
    public static final Audit genRandomAudit(OffsetDateTime now) {
        Audit a = new Audit();
        a.setCreatedById(TestSupport.genRandomString("CREATED_BY_ID_"));
        a.setCreatedBy(TestSupport.genRandomString("CREATED_BY_"));
        a.setCreatedDateUtc(now);
        return a;
    }

    public static  Long genRandomLong(long seed) {
        return seed + (long) (Math.random() * (Long.MAX_VALUE - seed));
    }

    public static final SearchResult getBookingSummarySearchResult() {
        return getJsonResource("elasticsearch/bookingsummaryresponse.json", SearchResult.class);
    }

    public static <E extends Contract> E getBookingContractFromResource(String resource, Class<E> clazz) {
        Contract contract = getJsonResource(resource, clazz);
        setDates(contract);
        return (E) contract;
    }

    public static void setDates(Contract inputContract) {
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHMM"));
        String futureTime = LocalDateTime.now().plusDays(50).format(DateTimeFormatter.ofPattern("yyyyMMddHHMM"));

        if (inputContract.getCreationDate() != null) {
            inputContract.getCreationDate().setDateFormat(com.inttra.mercury.booking.model.Common.Types.DateFormat.CCYYMMDDHHMM);
            inputContract.getCreationDate().setDateValue(currentTime);
        }

        if (inputContract.getMessageDate() != null) {
            inputContract.getMessageDate().setDateFormat(com.inttra.mercury.booking.model.Common.Types.DateFormat.CCYYMMDDHHMM);
            inputContract.getMessageDate().setDateValue(currentTime);
        }

        if (inputContract.calcSiDueDate()!= null) {
            inputContract.calcSiDueDate().setDateFormat(com.inttra.mercury.booking.model.Common.Types.DateFormat.CCYYMMDDHHMM);
            inputContract.calcSiDueDate().setDateValue(currentTime);
        }

        if (inputContract.getTransactionLocations() != null) {
            inputContract.getTransactionLocations().stream().map(Location::getLocationDates).filter(Objects::nonNull)
                    .flatMap(List::stream).filter(Objects::nonNull).forEach(locationDate -> {
                locationDate.setDateFormat(com.inttra.mercury.booking.model.Common.Types.DateFormat.CCYYMMDDHHMM);
                if (LocationDateType.LatestDeliveryDate.equals(locationDate.getType())) {
                    locationDate.setDateValue(futureTime);
                } else {
                    locationDate.setDateValue(currentTime);
                }
            });
        }

        if (inputContract.calcEquipment() != null) {
            inputContract.calcEquipment().stream().map(Equipment::getHaulage).filter(Objects::nonNull)
                    .map(EquipmentHaulage::getPoints).filter(Objects::nonNull).flatMap(List::stream)
                    .filter(Objects::nonNull)
                    .map(HaulagePoint::getDates).filter(Objects::nonNull).flatMap(List::stream)
                    .filter(Objects::nonNull)
                    .forEach(haulageDate -> {
                        haulageDate.setDateFormat(com.inttra.mercury.booking.model.Common.Types.DateFormat.CCYYMMDDHHMM);
                        haulageDate.setDateValue(currentTime);
                    });
        }

        if (inputContract.calcTrasnportLegs() != null) {
            inputContract.calcTrasnportLegs().stream().filter(Objects::nonNull).forEach(transportLeg -> {
                if (transportLeg.getStartLocation() != null && transportLeg.getStartLocation().getLocationDates() != null) {
                    transportLeg.getStartLocation().getLocationDates().stream().filter(Objects::nonNull)
                            .forEach(locationDate -> {
                                locationDate.setDateFormat(com.inttra.mercury.booking.model.Common.Types.DateFormat.CCYYMMDDHHMM);
                                locationDate.setDateValue(currentTime);
                            });
                }

                if (transportLeg.getEndLocation() != null && transportLeg.getEndLocation().getLocationDates() != null) {
                    transportLeg.getEndLocation().getLocationDates().stream().filter(Objects::nonNull)
                            .forEach(locationDate -> {
                                locationDate.setDateFormat(com.inttra.mercury.booking.model.Common.Types.DateFormat.CCYYMMDDHHMM);
                                locationDate.setDateValue(futureTime);
                            });
                }
            });
        }
    }
}
