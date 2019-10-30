package com.inttra.mercury.ums.misc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.model.attribute.AttributeSelection;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;

import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Helper class to  parse/fetch values from API requests.
 */
public class RequestHelper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Decode the Base64 encoded Selection Json string.
     * @param encodedSelectionsString
     * @return Selections object
     */
    public static Selections getPreviousSelectionsFromEncodedString(String encodedSelectionsString) {
        if (Strings.isNullOrEmpty(encodedSelectionsString)) {
            return null;
        }
        try {
            String jsonString = new String(Base64.getDecoder().decode(encodedSelectionsString.getBytes()));
            return objectMapper.readValue(jsonString, Selections.class);
        } catch (Exception ex) {
            throw new RuntimeException("Exception while reading enodedSelectedString : " + encodedSelectionsString, ex);
        }
    }

    public static Selection getAdminSelectionsFromEncodedString(String encodedSelectionsString) {
        if (Strings.isNullOrEmpty(encodedSelectionsString)) {
            return null;
        }
        try {
            String jsonString = new String(Base64.getDecoder().decode(encodedSelectionsString.getBytes()));
            return objectMapper.readValue(jsonString, Selection.class);
        } catch (Exception ex) {
            throw new RuntimeException("Exception while reading enodedSelectedString : " + encodedSelectionsString, ex);
        }
    }

    /**
     * Fetch the AttributeValues for the given AttributeID
     * @param selectionsObj
     * @param attributeIdValues
     * @return  Selection AttributeValues.
     */
    public static List<String> parseSelectionsForAttributeId(Selections selectionsObj, AttributeIdValues attributeIdValues) {
        if (selectionsObj != null) {
            return parseSelectionsForAttributeId(selectionsObj.getSelections(), attributeIdValues);
        }
        return Collections.emptyList();
    }

    /**
     * Get primaryCompanyid from Selections
     * @param selections
     * @return primarycompanyid
     */
    public static List<String> getSelectionValuesForPrimaryCompany(Selections selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.PrimaryCompany);
    }

    public static List<String> getSelectionValuesForPrimaryCompany(Collection<Selection> selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.PrimaryCompany);
    }

    public static List<String> getSelectionValuesForPrimaryCompany(Selection selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.PrimaryCompany);
    }

    public static String getFirstPrimaryCompanyFromSelections(Selections selections) {
        List<String> primaryCompanies = getSelectionValuesForPrimaryCompany(selections);
        return primaryCompanies != null && !primaryCompanies.isEmpty() ? primaryCompanies.get(0) : null;
    }

    public static String getFirstPrimaryCompanyFromSelections(Selection selections) {
        List<String> primaryCompanies = getSelectionValuesForPrimaryCompany(selections);
        return primaryCompanies != null && !primaryCompanies.isEmpty() ? primaryCompanies.get(0) : null;
    }

    /**
     * Get SecondaryCompanyIds from selections
     * @param selections
     * @return SecondaryCompanyIds
     */
    public static List<String> getSelectionValuesForSecondaryCompany(Selections selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.SecondaryCompany);
    }

    public static List<String> getSelectionValuesForSecondaryCompany(Collection<Selection> selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.SecondaryCompany);
    }

    public static List<String> getSelectionValuesForSecondaryCompany(Selection selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.SecondaryCompany);
    }

    /**
     * Get Roles from the selections
     * @param selections
     * @return Roles
     */
    public static List<String> getSelectionValuesForRoles(Selections selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.Role);
    }

    public static List<String> getSelectionValuesForRoles(Selection selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.Role);
    }

    public static List<String> getSelectionValuesForRoles(Collection<Selection> selections) {
        return parseSelectionsForAttributeId(selections, AttributeIdValues.Role);
    }

    private static List<String> parseSelectionsForAttributeId(Collection<Selection> selections, AttributeIdValues attributeIdValues) {
        if (attributeIdValues == null) {
            throw new RuntimeException("AttributeIdValues cannot be null");
        }
        if (selections != null && !selections.isEmpty()) {
            return selections
                    .stream()
                    .filter(Objects::nonNull)
                    .map(Selection::getAttributes)
                    .filter(Objects::nonNull)
                    .flatMap(Set::stream).filter(Objects::nonNull)
                    .filter((AttributeSelection attributeSelection) -> attributeIdValues.getIdValue().equalsIgnoreCase(attributeSelection.getAttributeId()))
                    .map(AttributeSelection::getOptions)
                    .filter(Objects::nonNull)
                    .flatMap(Set::stream)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private static List<String> parseSelectionsForAttributeId(Selection selections, AttributeIdValues attributeIdValues) {
        if (attributeIdValues == null) {
            throw new RuntimeException("AttributeIdValues cannot be null");
        }
        if (selections != null && selections.getAttributes() != null) {
            return selections
                    .getAttributes()
                    .stream()
                    .filter(Objects::nonNull)
                    .filter((AttributeSelection attributeSelection) -> attributeIdValues.getIdValue().equalsIgnoreCase(attributeSelection.getAttributeId()))
                    .map(AttributeSelection::getOptions)
                    .filter(Objects::nonNull)
                    .flatMap(Set::stream)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public static String getJsonString(Object object) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
