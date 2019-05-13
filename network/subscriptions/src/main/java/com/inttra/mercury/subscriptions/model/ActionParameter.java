package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Additional parameters needed for an action will be a part of Action Parameters
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ActionParameter {
    private String id;
    private String url;
    private List<Header> headersList;
}
