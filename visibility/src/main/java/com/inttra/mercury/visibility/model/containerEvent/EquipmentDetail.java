package com.inttra.mercury.visibility.model.containerEvent;

import com.inttra.mercury.visibility.model.FullEmptyIndicatorCode;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class EquipmentDetail {
    private String equipmentReference;
    private String equipmentSizeTypeCode;
    private FullEmptyIndicatorCode emptyIndicatorCode;
    private List<String> sealNumbers;

}
