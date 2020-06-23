package com.inttra.mercury.reportbridge.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class ReportBridgeConfig extends ApplicationConfiguration {

    List<SQSConfiguration> sqsConfigurations;
}
