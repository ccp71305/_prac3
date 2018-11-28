package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

@Data
@AllArgsConstructor
@NoArgsConstructor
public final class PersistenceConfiguration {
    @NotBlank
    private String tablePrefix;
}
