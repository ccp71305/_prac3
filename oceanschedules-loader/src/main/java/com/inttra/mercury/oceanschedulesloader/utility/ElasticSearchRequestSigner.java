package com.inttra.mercury.oceanschedulesloader.utility;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSSessionCredentials;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.google.common.base.Charsets;
import com.google.common.base.Joiner;
import com.google.common.base.Optional;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.escape.Escaper;
import com.google.common.net.UrlEscapers;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.TreeMap;

import static com.amazonaws.auth.internal.SignerConstants.X_AMZ_SECURITY_TOKEN;

/**
 * handles signing of requests to elastic-search
 * TODO - MOVE TO OWN LIBRARY SO IT CAN BE SHARED WITH OTHER INTTRA SERVICES
 */
@Slf4j
public class ElasticSearchRequestSigner {

    //environment variables to be injecting based on environment
    private String awsAccessKeyId;
    private String awsSecretAccessKey;
    private final String awsElasticSearchService;
    private final String awsRegion;
    private AWSCredentials awsCredentials;

    private static final DateTimeFormatter ISO_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(TimeAttribute.ISO_DATE_TIME_FORMAT.getAttribute());
    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String FORWARD_SLASH = "/";
    private static final String X_AMZ_DATE = "x-amz-date";
    private static final String RETURN = "\n";
    private static final String AWS4_HMAC_SHA256 = "AWS4-HMAC-SHA256\n";
    private static final String AWS4_REQUEST = "aws4_request";
    private static final String AUTHORIZATION_HEADER_LEAD = "AWS4-HMAC-SHA256 Credential=";
    private static final String SIGNED_HEADERS = "SignedHeaders=";
    private static final String SIGNATURE = ", Signature=";
    private static final String PAYLOAD_DIGEST_ALGORITHM = "SHA-256";
    private static final String AWS4 = "AWS4";
    private static final String AWS_4_REQUEST = "aws4_request";
    private static final String SEMICOLON = ";";
    private static final String CONNECTION = "connection";
    private static final String ISO_TIME_IDENTIFIER = "T";
    private static final String ZERO = "0";
    private static final String AMPERSAND = "&";
    private static final String EQUALS = "=";
    private static final String POST = "POST";

    public ElasticSearchRequestSigner(String serviceName, String region) {
        this.awsElasticSearchService = serviceName;
        this.awsRegion = region;
        initializeEnvironment();
    }

    // TODO add region and service from injected environment
    private void initializeEnvironment() {
        AWSCredentialsProvider provider = new DefaultAWSCredentialsProviderChain();
        awsCredentials = provider.getCredentials();
        awsAccessKeyId = awsCredentials.getAWSAccessKeyId();
        awsSecretAccessKey = awsCredentials.getAWSSecretKey();
    }

    /**
     * This method will build signed headers
     * @param host - Host name of url
     * @param uri - Resource of url
     * @param method - HTTP Method
     * @param queryParams - Requested query parameters
     * @param headers - Requested headers
     * @param payload - HTTP body payload
     * @return Map of signed headers
     */
    public Map<String, Object> buildSignedHeaders(String host, String uri, String method, Map<String, String> queryParams, Map<String, Object> headers, byte[] payload)
            throws NoSuchAlgorithmException, InvalidKeyException {

        final StringBuilder headersString = new StringBuilder();
        String now = getCurrentTimeStamp();

        // Get required headers;
        Map<String, Object> requiredHeadersMap = buildRequiredHeadersMap(headers, host, now);

        // Create list of signed header keyes and append each header to headersString
        ImmutableList.Builder<String> signedHeaders = buildSignedHeadersPart(requiredHeadersMap, method, headersString);

        // Create list as semicolon separated string
        final String signedHeaderKeys = Joiner.on(SEMICOLON).join(signedHeaders.build());

        // Create complete HTTP request
        String canonicalRequest = buildCanonicalRequest(method, uri, queryParams, headersString, signedHeaderKeys, payload);

        // Combine request with hashed request
        final String stringToSign = createStringToSign(canonicalRequest, now);

        // Create Request signature
        final String signature = signStringToSign(stringToSign, now);

        // Add signature to required headers map
        addRequiredAuthorizationHeader(now, signedHeaderKeys, signature, canonicalRequest, requiredHeadersMap);

        // return required headers
        return ImmutableMap.copyOf(requiredHeadersMap);
    }

    private String getCurrentTimeStamp() {
        return ZonedDateTime.now(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())).format(ISO_DATE_TIME_FORMATTER);
    }

    private SortedMap<String, Object> buildRequiredHeadersMap(Map<String, Object> headers, String host, String now) {
        final SortedMap<String, Object> result = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        result.putAll(headers);
        result.put(HttpHeaderEnum.HOST.getAttribute(), host);

        if (!result.containsKey(HttpHeaderEnum.DATE.getAttribute())) {
            result.put(X_AMZ_DATE, now);
        }

        if (AWSSessionCredentials.class.isAssignableFrom(awsCredentials.getClass())) {
            result.put(X_AMZ_SECURITY_TOKEN, ((AWSSessionCredentials) awsCredentials).getSessionToken());
        }

        return result;
    }

    private ImmutableList.Builder<String> buildSignedHeadersPart(Map<String, Object> requiredHeadersMap, String method, final StringBuilder headersString) {
        final ImmutableList.Builder<String> signedHeaders = ImmutableList.builder();
        for(Entry<String, Object> entry :  requiredHeadersMap.entrySet() ) {
            final Optional<String> headerAsString = filterValidHeader(entry, method);
            if (headerAsString.isPresent()) {
                headersString.append(headerAsString.get()).append(RETURN);
                signedHeaders.add(entry.getKey().toLowerCase());
            }
        }
        return signedHeaders;
    }

    private String buildCanonicalRequest(String method, String uri, Map<String, String> queryParams, final StringBuilder headersString, final String signedHeaderKeys, byte[] payload) throws NoSuchAlgorithmException {
        String canonicalRequest = method + RETURN
                + uri + RETURN
                + buildQueryParamsString(queryParams) + RETURN
                + headersString.toString() + RETURN
                + signedHeaderKeys + RETURN;
        if (payload != null) {
            canonicalRequest = canonicalRequest + convertHexEncodedHash(new String(payload));
        }
        return canonicalRequest;
    }

    private String createStringToSign(String canonicalRequest, String now) throws NoSuchAlgorithmException {
        String stringToSign = AWS4_HMAC_SHA256
                + now + RETURN
                + getCredentialScope(now) + RETURN
                + convertHexEncodedHash(canonicalRequest);
        log.info("stringToSign = " + stringToSign);
        return stringToSign;
    }

    private String signStringToSign(String stringToSign, String now) throws InvalidKeyException, NoSuchAlgorithmException {
        return Hex.encodeHexString(hmacSHA256(stringToSign, buildAWSSignatureKey(now)));
    }

    private void addRequiredAuthorizationHeader(String now, final String signedHeaderKeys, final String signature, String canonicalRequest, Map<String, Object> requiredHeadersMap) {
        final String autorizationHeader = AUTHORIZATION_HEADER_LEAD + awsAccessKeyId + FORWARD_SLASH + getCredentialScope(now)
                + ", "
                + SIGNED_HEADERS + signedHeaderKeys
                + SIGNATURE + signature;
        log.info("canonicalRequest = " + canonicalRequest);
        requiredHeadersMap.put(HttpHeaderEnum.AUTHORIZATION.getAttribute(), autorizationHeader);
    }

    private String buildQueryParamsString(Map<String, String> queryParams) {
        final ImmutableList.Builder<String> result = ImmutableList.builder();
        SortedMap<String, String> treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        treeMap.putAll(queryParams);
        Escaper urlFormParameterEscaper = UrlEscapers.urlFormParameterEscaper();
        for (Entry<String, String> param : treeMap.entrySet()) {
            result.add(urlFormParameterEscaper.escape(param.getKey())
                    + EQUALS
                    + urlFormParameterEscaper.escape(param.getValue()));
        }
        return Joiner.on(AMPERSAND).join(result.build());
    }

    /*
     * this method filters out headers that, if signed, currently break elastic-search authorization signature resolution
     * remove the connection header
     * remove Content-Length for non post requests
     */
    private Optional<String> filterValidHeader(Entry<String, Object> header, String method) {
        if (header.getKey().equalsIgnoreCase(CONNECTION)) {
            return Optional.absent();
        }
        if (header.getKey().equalsIgnoreCase(HttpHeaderEnum.CONTENT_LENGTH.getAttribute())
                && header.getValue().equals(ZERO)
                && !method.equalsIgnoreCase(POST)) {
            return Optional.of(header.getKey().toLowerCase() + ":");
        }
        return Optional.of(header.getKey().toLowerCase() + ":" + header.getValue());
    }

    private String getCredentialScope(String now) {
        return now.split(ISO_TIME_IDENTIFIER)[0]
                + FORWARD_SLASH
                + awsRegion
                + FORWARD_SLASH
                + awsElasticSearchService
                + FORWARD_SLASH
                + AWS4_REQUEST;
    }

    private String convertHexEncodedHash(String canonicalRequest) throws NoSuchAlgorithmException {
        return new String(Hex.encodeHex(hash(canonicalRequest.getBytes(Charsets.UTF_8))));
    }

    private byte[] hash(byte[] payload) throws NoSuchAlgorithmException {
        try {
            final MessageDigest md = MessageDigest.getInstance(PAYLOAD_DIGEST_ALGORITHM);
            md.update(payload);
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            log.error("NoSuchAlgorithmException -> ", e);
            throw e;
        }
    }

    private byte[] buildAWSSignatureKey(String now) throws NoSuchAlgorithmException, InvalidKeyException {
        final byte[] keySecretPart = (AWS4 + awsSecretAccessKey).getBytes(Charsets.UTF_8);
        final byte[] keyDatePart = hmacSHA256(now.split(ISO_TIME_IDENTIFIER)[0], keySecretPart);
        final byte[] keyRegionPart = hmacSHA256(awsRegion, keyDatePart);
        final byte[] keyServicePart = hmacSHA256(awsElasticSearchService, keyRegionPart);
        return hmacSHA256(AWS_4_REQUEST, keyServicePart);
    }

    private byte[] hmacSHA256(String data, byte[] key) throws InvalidKeyException, NoSuchAlgorithmException {
        try {
            final Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(key, HMAC_SHA256));
            return mac.doFinal(data.getBytes(Charsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            log.error("NoSuchAlgorithmException -> ", e);
            throw e;
        } catch (InvalidKeyException ex) {
            log.error("InvalidKeyException -> ", ex);
            throw ex;

        }
    }
}
