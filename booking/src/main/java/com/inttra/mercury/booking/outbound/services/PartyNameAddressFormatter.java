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
                    formatAddressField(element);                    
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
                                     // haulage address fields
                                     formatAddressField(haulagePoint.getHaulageParty());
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
    
    private boolean isPartyNameMissing(TransactionParty party){
        return StringUtils.isBlank(party.getPartyName()); 
    }
    
    private void formatAddressField(TransactionParty party){
        Address address = party.getAddress();
        boolean partyNameMissing = isPartyNameMissing(party);
        if(address !=null) {
            try {
                if(!bypassAddressFormatting(address)) {
            
                    String fullAddressLine = concatenateFields(address);
                    // Split the complete address field into separate tokens to get all complete words in address 
                    List<String> addressFieldTokens = new ArrayList<>(Splitter.on(REGEX_WHITESPACE).splitToList(fullAddressLine));
            
                    // Process and format each address field part and set them so that no words are broken in middle. 
                    // Max length is 35 for each address field part 
                    // Address#unstructuredAddress01
                    if(!addressFieldTokens.isEmpty()){
                        if(partyNameMissing){
                            party.setPartyName1(getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
                            address.setUnstructuredAddress01(null);
                        }
                         address.setUnstructuredAddress01(
                                getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
                    }
            
                    // Address#unstructuredAddress02
                    if(!addressFieldTokens.isEmpty()){
                        address.setUnstructuredAddress02(
                            getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
                    }else{
                        address.setUnstructuredAddress02(null);
                    }
            
                    // Address#unstructuredAddress03
                    if(!addressFieldTokens.isEmpty()){
                        address.setUnstructuredAddress03(
                            getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
                    }else{
                        address.setUnstructuredAddress03(null);
                    }
            
                    // Address#unstructuredAddress04
                    if(!addressFieldTokens.isEmpty()){
                        address.setUnstructuredAddress04(
                            getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
                    }else{
                        address.setUnstructuredAddress04(null);
                    }
            
                    // Address#street01
                    if(!addressFieldTokens.isEmpty()){
                        address.setStreet01(getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
                    }else{
                        address.setStreet01(null);
                    }
            
                    // Address#street02
                    if(!addressFieldTokens.isEmpty()){
                        address.setStreet02(getFormattedFieldComponent(addressFieldTokens, UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH));
                    }else{
                        address.setStreet02(null);
                    }
                }else{
                    // one or more address lines are full
                    if(partyNameMissing){
                        // address line 1 moves up to party name 1, address line 2 moves up to address line 1 and so on .. 
                        party.setPartyName1(address.getUnstructuredAddress01());
                        address.setUnstructuredAddress01(address.getUnstructuredAddress02());
                        address.setUnstructuredAddress02(address.getUnstructuredAddress03());
                        address.setUnstructuredAddress03(address.getUnstructuredAddress04());
                        address.setUnstructuredAddress04(address.getStreet01());
                        address.setStreet01(address.getStreet02());
                        address.setStreet02(null);
                    }
                }
            } catch (Exception e) {
                log.info("Exception in formatting header address fields, message = {}", e.getMessage());
            }
        }
    }
    
    private String formatGeneralComment(String generalComment){
        try {
            // this is a max length String of 1024 chars. During outbound transformation, this gets 
            // split into two FTX+AAI segments of 512 each. this potentially breaks a word in the middle.
            // requirement is to break at the nearest whitespace.  
        
            // Tokenize the complete string 
            List<String> generalCommentTokens = new ArrayList<>(Splitter.on(REGEX_WHITESPACE).splitToList(generalComment));
        
            return getFormattedFieldComponent(generalCommentTokens, GENERAL_COMMENTS_MAX_FIELD_LENGTH) + 
                getFormattedFieldComponent(generalCommentTokens, GENERAL_COMMENTS_MAX_FIELD_LENGTH);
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
                    party.setPartyName1(getFormattedFieldComponent(partyNameTokens, PARTY_NAME_PARTS_MAX_FIELD_LENGTH));
                    party.setPartyName2(getFormattedFieldComponent(partyNameTokens, PARTY_NAME_PARTS_MAX_FIELD_LENGTH));                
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
            party.getPartyName2().length() == PARTY_NAME_PARTS_MAX_FIELD_LENGTH){
            return true;
        }
        return false;
    }
    
    private String getFormattedFieldComponent(List<String> originalTokens, int maxFieldLength){
        StringBuilder bld = new StringBuilder(maxFieldLength);
        int tokenIndex = 0;
        List<String> clonedTokens = new ArrayList<>(originalTokens); 
    
        while(isAllowedFieldLength(bld.length(), maxFieldLength) 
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
    
    private boolean isAllowedFieldLength(int currLength, int maxLength){   
        return currLength <= maxLength;
    }
    
    private boolean isWithinTotalFieldLength(int maxLength, int currLength, int add){
        return currLength + add <= maxLength;
    }
    
    private boolean addWhiteSpaceToPreventLineJoining(String line1, String line2,StringBuilder addr){

        // if line1 is <35 and line2.charAt(0) is not whitespace, then add space to prevent line joining during formatting
        return (StringUtils.isNotBlank(line1) && line1.length() < UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH &&
            StringUtils.isNotBlank(line2) && !Character.isWhitespace(line2.charAt(0)) 
            && line2.length() < UNSTRUCTURED_ADDRESS01_MAX_FIELD_LENGTH )
                || StringUtils.isNotBlank(addr) && !Character.isWhitespace(addr.charAt(addr.length()-1)); //this is only a temporaty fix.
        // The party name address formatter logic needs to be revisited to use trim function
        // and proper regression performed in the coming release.
    }
    
    private boolean preserveWhiteSpaceAtLineStart(String currLine){
        // to preserve the whitespace if present at start of line during tokenization
        return StringUtils.isNotBlank(currLine) 
            && Character.isWhitespace(currLine.charAt(0));
    }
    
    private String concatenateFields(Address addr){
        StringBuilder bldr = new StringBuilder(210); // set max length for the builder for optimization
        // Line 1        
        bldr.append(addr.getUnstructuredAddress01() != null ? addr.getUnstructuredAddress01() : "");
        
        // Line 2
        if(addWhiteSpaceToPreventLineJoining(addr.getUnstructuredAddress01(), addr.getUnstructuredAddress02(),bldr)){
            bldr.append(" ");
        }
        if(preserveWhiteSpaceAtLineStart(addr.getUnstructuredAddress02())){
            bldr.append(" "); 
        }        
        bldr.append(addr.getUnstructuredAddress02() != null ? addr.getUnstructuredAddress02() : "");
        
        // Line 3
        if(addWhiteSpaceToPreventLineJoining(addr.getUnstructuredAddress02(), addr.getUnstructuredAddress03(),bldr)){
            bldr.append(" ");
        }
        if(preserveWhiteSpaceAtLineStart(addr.getUnstructuredAddress03())){
            bldr.append(" "); 
        }    
        bldr.append(addr.getUnstructuredAddress03() != null ? addr.getUnstructuredAddress03() : "");
        
        // Line 4
        if(addWhiteSpaceToPreventLineJoining(addr.getUnstructuredAddress03(), addr.getUnstructuredAddress04(),bldr)){
            bldr.append(" ");
        }
        if(preserveWhiteSpaceAtLineStart(addr.getUnstructuredAddress04())){
            bldr.append(" ");
        }
        bldr.append(addr.getUnstructuredAddress04() != null ? addr.getUnstructuredAddress04() : "");
    
        // Line 5
        if(addWhiteSpaceToPreventLineJoining(addr.getUnstructuredAddress04(), addr.getStreet01(),bldr)){
            bldr.append(" ");
        }
        if(preserveWhiteSpaceAtLineStart(addr.getStreet01())){
            bldr.append(" ");
        }
        bldr.append(addr.getStreet01() != null ? addr.getStreet01() : "");
    
        // Line 6
        if(addWhiteSpaceToPreventLineJoining(addr.getStreet01(), addr.getStreet02(),bldr)){
            bldr.append(" ");
        }
        if(preserveWhiteSpaceAtLineStart(addr.getStreet02())){
            bldr.append(" ");
        }
        bldr.append(addr.getStreet02() != null ? addr.getStreet02() : "");
        
        log.debug("Concatenated address value =\n{}", bldr);
        return bldr.toString().trim();
    }
    
    private boolean bypassAddressFormatting(Address address) {
        return address.addressHasCompleteAddressLines();
    }
}
