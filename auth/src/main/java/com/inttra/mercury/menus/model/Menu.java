package com.inttra.mercury.menus.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class Menu {

    String itemName;

    String itemLabel;

    String itemLinkUrl;

    List<Menu> childItems;

    @JsonIgnore
    String userType;

    @JsonIgnore
    String subscription;

    @JsonIgnore
    String roles;

}
