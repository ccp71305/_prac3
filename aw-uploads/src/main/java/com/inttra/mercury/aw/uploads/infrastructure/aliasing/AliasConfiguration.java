package com.inttra.mercury.aw.uploads.infrastructure.aliasing;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Data
public class AliasConfiguration {
    @NotNull
    @Valid
    private List<Alias> aliases;

    public Optional<Alias> lookup(String application, String type) {
        return aliases.stream()
                .filter(alias -> Objects.equals(alias.getApplication(), application)
                        && Objects.equals(alias.getType(), type))
                .findFirst();
    }
}
