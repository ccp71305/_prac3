package com.inttra.mercury.oceanschedules.controller;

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
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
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

/**
 * handles signing of requests to elastic-search TODO - MOVE TO OWN LIBRARY SO IT CAN BE SHARED WITH
 * OTHER INTTRA SERVICES
 */
@Slf4j
public class ElasticSearchRequestSigner {

    //environment variables to be injecting based on environment
    private AWSCredentials awsCredentials;
    private String awsAccessKeyId;
    private String awsSecretAccessKey;
    private final String awsElasticSearchService;
    private final String awsRegion;

    private static final DateTimeFormatter ISO_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(
            TimeAttribute.ISO_DATE_TIME_FORMAT.getAttribute());
    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String FORWARD_SLASH = "/";
    private static final String X_AMZ_DATE = "x-amz-date";
    private static final String X_AMZ_SECURITY_TOKEN = "x-amz-security-token";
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

    public Map<String, Object> buildSignedHeaders(String host, String uri, String method,
            Map<String, String> queryParams, Map<String, Object> headers, byte[] payload) throws
            UnsupportedEncodingException, URISyntaxException {
        String now = getCurrentTimeStamp();
        Map<String, Object> requiredHeadersMap = buildRequiredHeadersMap(headers, host, now);
        final StringBuilder headersString = new StringBuilder();
        ImmutableList.Builder<String> signedHeaders = buildSignedHeadersPart(requiredHeadersMap,
                method, headersString);
        final String signedHeaderKeys = Joiner.on(SEMICOLON).join(signedHeaders.build());
        String canonicalRequest = buildCanonicalRequest(method, uri, queryParams, headersString.
                toString(), signedHeaderKeys, payload);
        final String stringToSign = createStringToSign(canonicalRequest, now);
        final String signature = signStringToSign(stringToSign, now);
        addRequiredAuthorizationHeader(now, signedHeaderKeys, signature, canonicalRequest,
                requiredHeadersMap);
        return ImmutableMap.copyOf(requiredHeadersMap);
    }

    private String getCurrentTimeStamp() {
        return ZonedDateTime.now(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())).format(
                ISO_DATE_TIME_FORMATTER);
    }

    private SortedMap<String, Object> buildRequiredHeadersMap(Map<String, Object> headers,
            String host, String now) {
        final SortedMap<String, Object> sortedHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        sortedHeaders.putAll(headers);
        sortedHeaders.put(HttpHeaderEnum.HOST.getAttribute(), host);
        if (!sortedHeaders.containsKey(HttpHeaderEnum.DATE.getAttribute())) {
            sortedHeaders.put(X_AMZ_DATE, now);
        }
        if (AWSSessionCredentials.class.isAssignableFrom(awsCredentials.getClass())) {
            sortedHeaders.put(X_AMZ_SECURITY_TOKEN, ((AWSSessionCredentials) awsCredentials).
                    getSessionToken());
        }
        return sortedHeaders;
    }

    private ImmutableList.Builder<String> buildSignedHeadersPart(
            Map<String, Object> requiredHeadersMap, String method, final StringBuilder headersString) {
        final ImmutableList.Builder<String> signedHeaders = ImmutableList.builder();
        requiredHeadersMap.entrySet().forEach((Entry<String, Object> entry) -> {
            final Optional<String> headerAsString = filterValidHeader(entry, method);
            if (headerAsString.isPresent()) {
                headersString.append(headerAsString.get()).append(RETURN);
                signedHeaders.add(entry.getKey().toLowerCase());
            }
        });
        return signedHeaders;
    }

    private String buildCanonicalRequest(String method, String uri, Map<String, String> queryParams,
            String headersString, String signedHeaderKeys, byte[] payload) {
        String canonicalRequest = method + RETURN +
                 uri + RETURN +
                 buildQueryParamsString(queryParams) + RETURN +
                 headersString + RETURN +
                 signedHeaderKeys + RETURN;
        if (null != payload) {
            canonicalRequest = canonicalRequest + convertHexEncodedHash(new String(payload));
        }
        return canonicalRequest;
    }

    private String createStringToSign(String canonicalRequest, String now) {
        String stringToSign = AWS4_HMAC_SHA256 +
                 now + RETURN +
                 getCredentialScope(now) + RETURN +
                 convertHexEncodedHash(canonicalRequest);
        log.debug("stringToSign = " + stringToSign);
        return stringToSign;
    }

    private String signStringToSign(String stringToSign, String now) {
        return Hex.encodeHexString(hmacSHA256(stringToSign, buildAWSSignatureKey(now)));
    }

    private void addRequiredAuthorizationHeader(String now, final String signedHeaderKeys,
            final String signature, String canonicalRequest, Map<String, Object> requiredHeadersMap) {
        final String autorizationHeader =
                AUTHORIZATION_HEADER_LEAD + awsAccessKeyId + FORWARD_SLASH + getCredentialScope(now) +
                 ", " +
                 SIGNED_HEADERS + signedHeaderKeys +
                 SIGNATURE + signature;
        log.debug("canonicalRequest = " + canonicalRequest);
        requiredHeadersMap.put(HttpHeaderEnum.AUTHORIZATION.getAttribute(), autorizationHeader);
    }

    private String buildQueryParamsString(Map<String, String> queryParams) {
        final ImmutableList.Builder<String> result = ImmutableList.builder();
        SortedMap<String, String> treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        treeMap.putAll(queryParams);
        Escaper urlFormParameterEscaper = UrlEscapers.urlFormParameterEscaper();
        treeMap.entrySet().forEach((Entry<String, String> param) -> {
            result.add(urlFormParameterEscaper.escape(param.getKey()) +
                     EQUALS +
                     urlFormParameterEscaper.escape(param.getValue()));
        });

        return Joiner.on(AMPERSAND).join(result.build());
    }

    /*
     * this method filters out headers that, if signed, currently break elastic-search authorization signature resolution
     * remove the connection header
     * remove Content-Length value for non post requests
     */
    private Optional<String> filterValidHeader(Entry<String, Object> header, String method) {
        if (header == null || header.getKey().equalsIgnoreCase(CONNECTION)) {
            return Optional.absent();
        }
        if (header.getKey().equalsIgnoreCase(HttpHeaderEnum.CONTENT_LENGTH.getAttribute()) &&
                 header.getValue().equals(ZERO) &&
                 !POST.equalsIgnoreCase(method)) {
            return Optional.of(header.getKey().toLowerCase() + ":");
        }
        return Optional.of(header.getKey().toLowerCase() + ":" + header.getValue());
    }

    private String getCredentialScope(String now) {
        if (null == now) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_AUTHORIZATIONS_INVALID_ELASTIC_SCOPE_TIME);
        }
        return now.split(ISO_TIME_IDENTIFIER)[0] +
                 FORWARD_SLASH +
                 awsRegion +
                 FORWARD_SLASH +
                 awsElasticSearchService +
                 FORWARD_SLASH +
                 AWS4_REQUEST;
    }

    private String convertHexEncodedHash(String canonicalRequest) {
        return new String(Hex.encodeHex(hash(canonicalRequest.getBytes(Charsets.UTF_8))));
    }

    private byte[] hash(byte[] payload) {
        try {
            final MessageDigest md = MessageDigest.getInstance(PAYLOAD_DIGEST_ALGORITHM);
            md.update(payload);
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            log.error("NoSuchAlgorithmException -> ", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_AUTHORIZATIONS_INVALID_ALROGITHM);
        }
    }

    private byte[] buildAWSSignatureKey(String now) {
        final byte[] keySecretPart = (AWS4 + awsSecretAccessKey).getBytes(Charsets.UTF_8);
        final byte[] keyDatePart = hmacSHA256(now.split(ISO_TIME_IDENTIFIER)[0], keySecretPart);
        final byte[] keyRegionPart = hmacSHA256(awsRegion, keyDatePart);
        final byte[] keyServicePart = hmacSHA256(awsElasticSearchService, keyRegionPart);
        return hmacSHA256(AWS_4_REQUEST, keyServicePart);
    }

    private byte[] hmacSHA256(String data, byte[] key) {
        try {
            final Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(key, HMAC_SHA256));
            return mac.doFinal(data.getBytes(Charsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            log.error("NoSuchAlgorithmException -> ", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_AUTHORIZATIONS_INVALID_ALROGITHM);
        } catch (InvalidKeyException ex) {
            log.error("InvalidKeyException -> ", ex);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_AUTHORIZATIONS_INVALID_KEY_IN_KEYSPEC);
        }
    }
}
