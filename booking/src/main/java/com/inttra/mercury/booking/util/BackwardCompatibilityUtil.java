package com.inttra.mercury.booking.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
import com.inttra.mercury.booking.template.model.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
@Slf4j
public class BackwardCompatibilityUtil {

    /**
     * Method to add the value present in the now unused seggregation group object
     * to the new seggregation groups list.
     * This is done to handle dgs bookings that were created with a single
     * segregation group object
     * @param contract
     */
    public static void mergeSegregationGroups(Contract contract){
        //get the package details
        List<PackageDetails> packageDetails = contract.calcPackageDetails();
        if(packageDetails!=null) {
            for (PackageDetails packageDetail : packageDetails) {
                //check if the package has dangerous goods
                if (packageDetail.hasDangerousGoods()){
                    List<DangerousGoods> dangerousGoods = packageDetail.getDangerousGoods();
                    if(dangerousGoods!=null) {
                        for (DangerousGoods dangerousGood : dangerousGoods) {
                            //check if the segregation group object has value
                            if(dangerousGood.getSegregationGroup()!=null){
                                if(dangerousGood.getSegregationGroups()!=null && !dangerousGood.getSegregationGroups().isEmpty()){
                                    //check if the list already has the segregation group code present in it
                                    if (!dangerousGood.getSegregationGroups().stream()
                                            .filter(sg -> sg.getGroupCode() == dangerousGood.getSegregationGroup().getGroupCode())
                                            .findFirst().isPresent()) {
                                        //add the group object to the list
                                        dangerousGood.getSegregationGroups().add(dangerousGood.getSegregationGroup());
                                    }
                                }else{
                                    List<SegregationGroup> segregationGroups = new ArrayList<>();
                                    segregationGroups.add(dangerousGood.getSegregationGroup());
                                    dangerousGood.setSegregationGroups(segregationGroups);
                                }
                                //nullify the unused segregation group object
                                dangerousGood.setSegregationGroup(null);
                            }
                        }
                    }
                }
            }
        }
    }


    /**
     * For get template scenario
     *  If segregation group field is present
     *  then it is removed and replaced with segregation groups field
     * @param template
     */
    public static void mergeSegregationGroups(Template template) {
        try {
            if(template !=null && StringUtils.isNotBlank(template.getData())) {
                JsonObject convertedObject = new Gson().fromJson(template.getData(), JsonObject.class);
                if (convertedObject != null && convertedObject.has("cargo")
                        && !convertedObject.get("cargo").isJsonNull()) {
                    for (JsonElement jsonEl : convertedObject.getAsJsonArray("cargo")) {
                        JsonObject cargo = jsonEl.getAsJsonObject();
                        if (cargo.has("hazmatDetails")) {
                            JsonElement hazmatDetailsEl = cargo.get("hazmatDetails");
                            if (hazmatDetailsEl != null
                                    && !hazmatDetailsEl.isJsonNull()) {
                                JsonObject hazmatDetails = hazmatDetailsEl.getAsJsonObject();
                                if (hazmatDetails.has("segregationGroup")) {
                                    JsonElement segEl = hazmatDetails.get("segregationGroup");
                                    if (segEl != null && !segEl.isJsonNull() && !segEl.isJsonPrimitive()) {
                                        JsonArray segGroups = new JsonArray();
                                        segGroups.add(segEl);
                                        hazmatDetails.add("segregationGroups", segGroups);
                                    }
                                    hazmatDetails.remove("segregationGroup");
                                }
                            }
                        }
                    }
                }
                template.setData(convertedObject.toString());

            }
        }catch(Exception e){
            log.error("Exception while trying to mere segregationGroup Data", e);
        }
    }
}
