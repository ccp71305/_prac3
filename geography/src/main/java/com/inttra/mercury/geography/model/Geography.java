package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Geography {

    private int id;

    private String locationName;

    private String subdivisionName;

    private String countryName;

    private List<Identifier<LocationIdentifierType>> identifiers;

    private List<LocationFunction> functions;

    private String status;

}


