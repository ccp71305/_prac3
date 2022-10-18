package com.inttra.mercury.booking.model.INTTRACommon.Types;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum SegregationGroup {

    None(0, "None", "None"),
    ACIDS(1, "SGG1", "Acids"),
    STRONG_ACIDS(1, "SGG1a", "Strong Acids"),
    AMMONIUM_COMPOUNDS(2, "SGG2", "Ammonium Compounds"),
    BROMATES(3, "SGG3", "Bromotes"),
    CHLORATES(4, "SGG4", "Chlorates"),
    CHLORITES(5, "SGG5", "Chlorites"),
    CYANIDES(6, "SGG6", "Cyanides"),
    HEAVY_METALS(7, "SGG7", "Heavy Metals and their Salts (Including their Organometallic Compounds"),
    HYPOCHLORITES(8, "SGG8", "Hypochlorites"),
    LEAD_AND_ITS_COMPOUNDS(9, "SGG9", "Lead and its Compounds"),
    LIQUID_HALOGENATED_HYDROCARBONS(10, "SGG10", "Liquid Halogenated Hydrocarbons"),
    MERCURY_AND_MERCURY_COMPOUNDS(11, "SGG11", "Mercury and Mercury Compounds"),
    NITRITES_AND_THEIR_MIXTURES(12, "SGG12", "Nitrites and their Mixtures"),
    PERCHLORATES(13, "SGG13", "Perchlorates"),
    PERMANGANATES(14, "SGG14", "Permanganates"),
    POWDERED_METALS(15, "SGG15", "Powdered Metals"),
    PEROXIDES(16, "SGG16", "Peroxides"),
    AZIDES(17, "SGG17", "Azides"),
    ALKALIS(18, "SGG18", "Alkalis");


    public int group;
    @Getter
    public String groupCode;
    public String description;

    SegregationGroup(int group, String groupCode, String description) {
        this.group = group;
        this.groupCode = groupCode;
        this.description = description;
    }

    @JsonCreator
    public static SegregationGroup forValues(@JsonProperty("group") int group, @JsonProperty("groupCode") String groupCode, @JsonProperty("description") String description) {
        for (SegregationGroup segregationGroup : SegregationGroup.values()) {
            if (group > 0 && groupCode != null && description != null) {
                if (segregationGroup.group == group && segregationGroup.groupCode.equalsIgnoreCase(groupCode) && segregationGroup.description.equalsIgnoreCase(description)) {
                    return segregationGroup;
                }
            } else if (description != null && segregationGroup.description.equalsIgnoreCase(description)) {
                return segregationGroup;
            }
        }

        return SegregationGroup.None;
    }
}
