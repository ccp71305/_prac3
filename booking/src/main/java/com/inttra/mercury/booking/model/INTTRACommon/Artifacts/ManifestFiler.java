package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ManifestFilerType;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class ManifestFiler {
    public static final String ERROR_999990 = "999990";

    private ManifestFilerType filer;

    @Size(max = 4, message = ERROR_999990)
    private String filerID;
}
