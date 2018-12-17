package com.inttra.mercury.booking.flow;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FlowConfig {
	private boolean enabled = true;
	private FlowDefaults defaults = new FlowDefaults();
	private List<FlowStepConfig> steps = new ArrayList<FlowStepConfig>();
}
