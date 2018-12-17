package com.inttra.mercury.booking.flow;

import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DefaultConnection {
	private Integer sourceInttraCompanyId;
	private Integer targetInttraCompanyId;
	private ConnectionType connectionType;
}
