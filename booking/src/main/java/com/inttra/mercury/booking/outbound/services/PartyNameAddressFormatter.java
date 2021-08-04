package com.inttra.mercury.booking.outbound.services;

import com.google.common.base.Splitter;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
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
    
    public void formatPartyAddressGeneralComments(Contract contract){
        // Process and ensure Header Party Address fields are not broken in middle of word
        contract.getTransactionParties().stream()
            .filter(Objects::nonNull)
            .filter(address -> address.getAddress() != null)
            .forEach(element ->
            {
                formatAddressField (element.getAddress());
            });
        
        // Process and ensure Haulage Party Address fields are not broken in the middle of a word
        contract.calcEquipment().stream()
                .filter(Objects::nonNull)
                .filter(equipment -> equipment.getHaulage() != null)            
                .filter(equipment -> equipment.getHaulage().getPoints() != null)
                .forEach(equipment -> {
                    equipment.getHaulage().getPoints().stream()
                        .filter(Objects::nonNull)
                        .filter(haulagePoint -> haulagePoint.getHaulageParty() != null)
                        .filter(haulagePoint -> haulagePoint.getHaulageParty().getAddress() != null)
                        .forEach(haulagePoint -> formatAddressField(haulagePoint.getHaulageParty().getAddress()));                    
                });
      
        
        // Process and ensure GeneralComments are not broken in the middle of a word. 
        if (contract.getGeneralComments() != null && !contract.getGeneralComments().isEmpty()) {
            List<String> comments = new ArrayList<>();
            contract.getGeneralComments().stream()
                .filter(Objects::nonNull)
                .filter(s -> !StringUtils.isNotBlank(s))
                .forEach(comment -> 
                {
                    comments.add(formatGeneralComment(comment));
                });
            
            if (!comments.isEmpty()) {
                contract.setGeneralComments(comments);
            }
        }
        
    }
    
    private void formatAddressField(Address address){
        String fullAddressLine = concatenateFields(address);
        // Split the complete address field into separate tokens to get all complete words in address 
        List<String> addressFieldTokens = new ArrayList<>(Splitter.on(REGEX_WHITESPACE).trimResults().splitToList(fullAddressLine));
        
        // Process and format each address field part and set them so that no words are broken in middle. 
        // Max length is 35 for each address field part 
        // Address#unstructuredAddress01
        if(StringUtils.isNotBlank(address.getUnstructuredAddress01()) && addressFieldTokens.size() > 1){
            address.setUnstructuredAddress01(getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
        }
    
        // Address#unstructuredAddress02
        if(StringUtils.isNotBlank(address.getUnstructuredAddress02()) && addressFieldTokens.size() > 1){
            address.setUnstructuredAddress02(
                getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
        }
    
        // Address#unstructuredAddress03
        if(StringUtils.isNotBlank(address.getUnstructuredAddress03()) && addressFieldTokens.size() > 1){
            address.setUnstructuredAddress03(
                getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
        }
    
        // Address#unstructuredAddress04
        if(StringUtils.isNotBlank(address.getUnstructuredAddress04()) && addressFieldTokens.size() > 1){
            address.setUnstructuredAddress04(
                getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
        }
    
        // Address#street01
        if(StringUtils.isNotBlank(address.getStreet01()) && addressFieldTokens.size() > 1){
            address.setStreet01(
                getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
        }
    
        // Address#street02
        if(StringUtils.isNotBlank(address.getStreet02()) && addressFieldTokens.size() > 1){
            address.setStreet02(
                getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
        }
    }
    
    private String formatGeneralComment(String generalComment){
        // this is a max length String of 1024 chars. During outbound transformation, this gets 
        // split into two FTX+AAI segments of 512 each. this potentially breaks a word in the middle.
        // requirement is to break at the nearest whitespace. This could mean some words which does not 
        // fit at the end will be dropped. 
        
        // Tokenize the complete string 
        List<String> generalCommentTokens = new ArrayList<>(Splitter.on(REGEX_WHITESPACE).trimResults().splitToList(generalComment));
        
        return getFormattedFieldComponent(generalCommentTokens, GENERAL_COMMENTS_MAX_FIELD_LENGTH) + 
            getFormattedFieldComponent(generalCommentTokens, GENERAL_COMMENTS_MAX_FIELD_LENGTH);        
    }
    
    private String getFormattedFieldComponent(List<String> originalTokens, int maxFieldLength){
        StringBuilder bld = new StringBuilder(maxFieldLength);
        int tokenIndex = 0;
        List<String> clonedTokens = new ArrayList<>(originalTokens); 
    
        while(bld.length() <= maxFieldLength && tokenIndex < clonedTokens.size()){
        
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
    
    private boolean isWithinTotalFieldLength(int maxLength, int currLength, int add){
        return currLength + add <= maxLength;
    }
    
    private static String concatenateFields(Address addr){
        StringBuilder bldr = new StringBuilder(210); // set max length for the builder for optimization

        bldr.append(addr.getUnstructuredAddress01() != null ? addr.getUnstructuredAddress01() : "")
            .append(addr.getUnstructuredAddress02() != null ? addr.getUnstructuredAddress02() : "")
            .append(addr.getUnstructuredAddress03() != null ? addr.getUnstructuredAddress03() : "")
            .append(addr.getUnstructuredAddress04() != null ? addr.getUnstructuredAddress04() : "")
            .append(addr.getStreet01() != null ? addr.getStreet01() : "")
            .append(addr.getStreet02() != null ? addr.getStreet02() : "");
        log.debug("Concatenated address value = {}", bldr);
        return bldr.toString();
    }
}
