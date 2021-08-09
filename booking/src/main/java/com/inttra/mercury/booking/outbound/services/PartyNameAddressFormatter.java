package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Splitter;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
public class PartyNameAddressFormatter {
    public static final String REGEX_WHITESPACE = " ";
    public static final int UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH = 35;
    public static final int GENERAL_COMMENTS_MAX_FIELD_LENGTH = 512;
    public static final int PARTY_NAME_PARTS_MAX_FIELD_LENGTH = 35;
    
    public void formatPartyAddressGeneralComments(Contract contract){
        try {
            // format header party names and address fields to prevent whole words from getting broken
            contract.getTransactionParties().stream()
                .filter(Objects::nonNull)            
                .forEach(element -> {
                    formatLongPartyNames(element);
                    if(element.getAddress() != null){                        
                        formatAddressField(element.getAddress());
                    }
                });

// // format haulage party names, address fields and equipment comments so they are not broken in the middle of a word 
            contract.calcEquipment().stream()
                .filter(Objects::nonNull)
                .forEach(equipment -> {
                    // equipment comments
                    if(equipment.getComments() != null && !equipment.getComments().isEmpty()){
                        List<String> formattedCommentList = processComments(equipment.getComments());
                        if(!formattedCommentList.isEmpty()){
                            equipment.setComments(formattedCommentList);
                        }
                    }
                    if(equipment.getHaulage() != null){
                        if(equipment.getHaulage().getPoints() != null){
                            equipment.getHaulage().getPoints().stream()
                                .filter(Objects::nonNull)
                                .filter(haulagePoint -> haulagePoint.getHaulageParty() != null)
                                .forEach(haulagePoint -> {
                                    // haulage party names
                                    formatLongPartyNames(haulagePoint.getHaulageParty());
                                    if(haulagePoint.getHaulageParty().getAddress() != null) {
                                        // haulage address fields
                                        formatAddressField(haulagePoint.getHaulageParty().getAddress());
                                    }
                                });                            
                        }
                    }
                });
        
        
            // format generalComments so that they are not broken in the middle of a word or multiple lines are not joined
            if (contract.getGeneralComments() != null && !contract.getGeneralComments().isEmpty()) {
                List<String> formattedCommentList = processComments(contract.getGeneralComments());
                if(!formattedCommentList.isEmpty()){
                    contract.setGeneralComments(formattedCommentList);
                }
            }
        } catch (Exception e) {
            log.error("Exception during format party name address general comments,"+e.getMessage());
        }
    }
    
    private List<String> processComments(List<String> listOfComments){
        List<String> comments = new ArrayList<>();
        listOfComments.stream()
            .filter(Objects::nonNull)
            .map(s -> s.concat(REGEX_WHITESPACE))
            .forEach(comment ->
            {
                String formattedComment = formatGeneralComment(comment);
                if(formattedComment != null) {
                    comments.add(formatGeneralComment(comment));
                }
            });    
        if (!comments.isEmpty()) {
            // trim trailing white space in the ob 
            comments.set(comments.size() -1, comments.get(comments.size() -1).trim());            
        }
        return comments;        
    }
    
    private void formatAddressField(Address address){
        try {
            if(!bypassAddressFormatting(address)) {
        
                String fullAddressLine = concatenateFields(address);
                // Split the complete address field into separate tokens to get all complete words in address 
                List<String> addressFieldTokens = new ArrayList<>(Splitter.on(REGEX_WHITESPACE).splitToList(fullAddressLine));
        
                // Process and format each address field part and set them so that no words are broken in middle. 
                // Max length is 35 for each address field part 
                // Address#unstructuredAddress01
                if(StringUtils.isNotBlank(address.getUnstructuredAddress01())
                    && !addressFieldTokens.isEmpty()){
                    address.setUnstructuredAddress01(
                        getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH,
                            address.getUnstructuredAddress01().length()));
                }
        
                // Address#unstructuredAddress02
                if(StringUtils.isNotBlank(address.getUnstructuredAddress02())
                    && !addressFieldTokens.isEmpty()){
                    address.setUnstructuredAddress02(
                        getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH,
                            address.getUnstructuredAddress02().length()));
                }
        
                // Address#unstructuredAddress03
                if(StringUtils.isNotBlank(address.getUnstructuredAddress03())
                    && !addressFieldTokens.isEmpty()){
                    address.setUnstructuredAddress03(
                        getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH,
                            address.getUnstructuredAddress03().length()));
                }
        
                // Address#unstructuredAddress04
                if(StringUtils.isNotBlank(address.getUnstructuredAddress04())
                    && !addressFieldTokens.isEmpty()){
                    address.setUnstructuredAddress04(
                        getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH,
                            address.getUnstructuredAddress04().length()));
                }
        
                // Address#street01
                if(StringUtils.isNotBlank(address.getStreet01())
                    && !addressFieldTokens.isEmpty()){
                    address.setStreet01(
                        getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH,
                            address.getStreet01().length()));
                }
        
                // Address#street02
                if(StringUtils.isNotBlank(address.getStreet02())
                    && !addressFieldTokens.isEmpty()){
                    address.setStreet02(
                        getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH,
                            address.getStreet02().length()));
                }
            }
        } catch (Exception e) {
            log.info("Exception in formatting header address fields, message = {}", e.getMessage());
        }
    }
    
    private String formatGeneralComment(String generalComment){
        try {
            // this is a max length String of 1024 chars. During outbound transformation, this gets 
            // split into two FTX+AAI segments of 512 each. this potentially breaks a word in the middle.
            // requirement is to break at the nearest whitespace.  
        
            // Tokenize the complete string 
            List<String> generalCommentTokens = new ArrayList<>(Splitter.on(REGEX_WHITESPACE).splitToList(generalComment));
        
            return getFormattedFieldComponent(generalCommentTokens, GENERAL_COMMENTS_MAX_FIELD_LENGTH, generalComment.length()) + 
                getFormattedFieldComponent(generalCommentTokens, GENERAL_COMMENTS_MAX_FIELD_LENGTH, generalComment.length());
        } catch (Exception e) {
            log.info("Exception in formatting general comments, message = {}", e.getMessage());
        }
        return null;
    }
    
    private void formatLongPartyNames(TransactionParty party){
        /**
         * TransactionParty.getPartyName() joins partyName1 and partyName2
         * partyName1 and partyName2 both have length constraint of 35 char max. 
         * in the outbound, this gets mapped to Data Element NAD03.1, NAD03.2, Component Element 3124
         * so when user inputs a party, which has a long party name, it is possible a word in the party name 
         * gets broken across the data elements 
         */
        try {
            if(Objects.nonNull(party)){
                
                if(!bypassLongPartyNameFormatting(party)){
                    StringBuilder bld = new StringBuilder(70);
                    bld.append(party.getPartyName1());
                    bld.append(party.getPartyName2());
                    // tokenize the party name 
                    List<String> partyNameTokens = new ArrayList<>(Splitter.on(REGEX_WHITESPACE).splitToList(bld.toString()));
                    party.setPartyName1(getFormattedFieldComponent(partyNameTokens, PARTY_NAME_PARTS_MAX_FIELD_LENGTH, party.getPartyName1().length()));
                    party.setPartyName2(getFormattedFieldComponent(partyNameTokens, PARTY_NAME_PARTS_MAX_FIELD_LENGTH, party.getPartyName2().length()));                
                }
            }
        } catch (Exception ex) {
            log.info("Exception during formatting long header party names, message = {}", ex.getMessage());
        }
    }
    
    private boolean bypassLongPartyNameFormatting(TransactionParty party){
        if(StringUtils.isBlank(party.getPartyName1()) || StringUtils.isBlank(party.getPartyName2())){
            return true;            
        }
        if(party.getPartyName1().length() < PARTY_NAME_PARTS_MAX_FIELD_LENGTH){
            return true;
        }
        if(party.getPartyName1().length() == PARTY_NAME_PARTS_MAX_FIELD_LENGTH && 
            StringUtils.isBlank(party.getPartyName2())){
            return true;   
        }
        if(party.getPartyName1().length() == PARTY_NAME_PARTS_MAX_FIELD_LENGTH &&
            party.getPartyName2().length() <= PARTY_NAME_PARTS_MAX_FIELD_LENGTH){
            return false;
        }
        return false;
    }
    
    private String getFormattedFieldComponent(List<String> originalTokens, int maxFieldLength, int fieldLength){
        StringBuilder bld = new StringBuilder(maxFieldLength);
        int tokenIndex = 0;
        List<String> clonedTokens = new ArrayList<>(originalTokens); 
    
        while(isAllowedFieldLength(bld.length(), maxFieldLength, fieldLength) 
            && tokenIndex < clonedTokens.size()){
        
            if(isWithinTotalFieldLength(maxFieldLength, bld.length(), 1)) {
                // add whitespace if not at start && if the addition of next token does not go over max length
                if(tokenIndex != 0 &&
                    isWithinTotalFieldLength(maxFieldLength, bld.length(), clonedTokens.get(tokenIndex).length())) {
                    bld.append(REGEX_WHITESPACE);
                }
            }else{
                // reached allowed max length for field already, cannot add whitespace                
                break;
            }
        
            if(isWithinTotalFieldLength(maxFieldLength, bld.length(), clonedTokens.get(tokenIndex).length())){
                bld.append(clonedTokens.get(tokenIndex));
                // remove processed token
                originalTokens.remove(clonedTokens.get(tokenIndex)); 
            }else{
                // reached allowed max length for field already, cannot add any more tokens
                break;
            }
            tokenIndex++;
        }
        return bld.toString();
    }
    
    private boolean isAllowedFieldLength(int currLength, int maxLength, int fieldLength){
        if(fieldLength != maxLength){
            return currLength < fieldLength;
        }
        return currLength <= maxLength;
    }
    
    private boolean isWithinTotalFieldLength(int maxLength, int currLength, int add){
        return currLength + add <= maxLength;
    }
    
    private String concatenateFields(Address addr){
        StringBuilder bldr = new StringBuilder(210); // set max length for the builder for optimization
                
        bldr.append(addr.getUnstructuredAddress01() != null ? addr.getUnstructuredAddress01() : "");
        
        if(addr.getUnstructuredAddress01() != null && addr.getUnstructuredAddress01().length() < UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH){
            // in order to recognize that the first word of the next field is not a continuation
            bldr.append(" "); 
        }        
        bldr.append(addr.getUnstructuredAddress02() != null ? addr.getUnstructuredAddress02() : "");
        
        if(addr.getUnstructuredAddress02() != null && addr.getUnstructuredAddress02().length() < UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH){
            bldr.append(" "); 
        }    
        bldr.append(addr.getUnstructuredAddress03() != null ? addr.getUnstructuredAddress03() : "");
        
        if(addr.getUnstructuredAddress03() != null && addr.getUnstructuredAddress03().length() < UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH){
            bldr.append(" ");
        }
        bldr.append(addr.getUnstructuredAddress04() != null ? addr.getUnstructuredAddress04() : "");
    
        if(addr.getUnstructuredAddress04() != null && addr.getUnstructuredAddress04().length() < UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH){
            bldr.append(" ");
        }
        bldr.append(addr.getStreet01() != null ? addr.getStreet01() : "");
    
        if(addr.getStreet01() != null && addr.getStreet01().length() < UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH){
            bldr.append(" ");
        }
        bldr.append(addr.getStreet02() != null ? addr.getStreet02() : "");
        
        log.debug("Concatenated address value = {}", bldr);
        return bldr.toString();
    }
    
    private boolean bypassAddressFormatting(Address address) {
        return address.addressHasCompleteAddressLines();
    }
}
