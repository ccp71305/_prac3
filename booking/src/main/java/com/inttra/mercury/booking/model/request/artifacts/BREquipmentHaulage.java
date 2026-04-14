package com.inttra.mercury.booking.model.request.artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class BREquipmentHaulage {

    private HaulageArrangementType arrangement;

    private List<BRHaulagePoint> points = new ArrayList<BRHaulagePoint>();

    public void addPoint(BRHaulagePoint point) {
        if (points == null) {
            this.points = new ArrayList<BRHaulagePoint>();
        }
        points.add(point);
    }
}
