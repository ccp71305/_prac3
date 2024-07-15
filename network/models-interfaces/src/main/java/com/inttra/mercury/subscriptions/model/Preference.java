package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Preference {
    private String attName;

    private String attDisplayName;

    private String preferenceName;

    private String preferenceDisplayName;
}
