package com.inttra.mercury.ums.model.Options;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.ums.services.options.Searchable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.Valid;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode
public class Option implements Searchable {
    @NonNull
    @Valid
    private String id;

    @NonNull
    @Valid
    private String name;

    private String description;

    @Override
    @JsonIgnore
    public boolean containsSearchText(String searchText) {
        if(Strings.isNullOrEmpty(searchText)) {
            return true;
        } else {
            searchText = searchText.toLowerCase();
        }
        return id.toLowerCase().contains(searchText)
                || name.toLowerCase().contains(searchText)
                || !Strings.isNullOrEmpty(description) && description.toLowerCase().contains(searchText);
    }
}
