package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioActivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.SimpleContact;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AggregationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantStatusType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackingGroupCodeType;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class HazardousGoodsDetail {

    private List<String> imoClassCodes = new ArrayList<String>();

    private String imdgPageNumber;

    private String imdgVersionNumber;

    private PackingGroupCodeType packingGroupCode;

    private BigInteger undgNumber;

    private String properShippingName;

    private Temperature flashpointTemperature;

    private String emsNumber;

    private String teamCardNumber;

    private Boolean transportInLimitedQuantitiesIndicator;

    private MarinePollutantStatusType marinePollutantStatus;

    private AggregationStateType aggregationState;

    private Boolean inhalantHazardIndicator;

    private Boolean emptyUncleanReceptacleIndicator;

    private String technicalName;

    private String placardInformation;

    private String hazardousGoodsComments;

    private String radioactiveGoodsInformation;

    private String ibcPackageCode;

    private String regulatoryInformation;

    private Weight netnetWeight;

    private Volume netVolume;

    private RadioActivityMeasure radioActivityMeasure;

    private AcidConcentration acidConcentration;

    private List<SplitHazardousGoodsDetails> splitHazardousGoodsDetailsList =
        new ArrayList<SplitHazardousGoodsDetails>();

    private List<SimpleContact> hazardousGoodsContactlist = new ArrayList<SimpleContact>();

    /*
     * This method adds a imoclasscode to the list
     */
    public void addimoClassCode(String imoclassCode) {
        if (this.imoClassCodes == null) {
            this.imoClassCodes = new ArrayList<String>();
        }

        this.imoClassCodes.add(imoclassCode);
    }

    public void addSplitHazardousGoodsDetails(
        SplitHazardousGoodsDetails splitHazardousGoodsDetails) {
        if (this.splitHazardousGoodsDetailsList == null) {
            this.splitHazardousGoodsDetailsList = new ArrayList<SplitHazardousGoodsDetails>();
        }
        this.splitHazardousGoodsDetailsList.add(splitHazardousGoodsDetails);
    }

    public void addHazardousGoodsContact(SimpleContact simpleContact) {
        if (this.hazardousGoodsContactlist == null) {
            this.hazardousGoodsContactlist = new ArrayList<SimpleContact>();
        }
        this.hazardousGoodsContactlist.add(simpleContact);
    }
}
