package com.inttra.mercury.integrationprofileformat.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IntegrationProfileFormats {
    List<IntegrationProfileFormat> integrationProfileFormats;
}