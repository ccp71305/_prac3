package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GroupedPreference {

    private String groupName;

    private String groupDisplayName;

    private List<Preference> preferences;
}
