package com.inttra.mercury.aw.uploads.infrastructure.uploadtype;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Data
public class UploadTypeConfigs {
    @NotNull
    @Valid
    private List<UploadTypeConfig> configs;

    public Optional<UploadTypeConfig> lookup(String application, String type) {
        return configs.stream()
                .filter(uploadTypeConfig -> Objects.equals(uploadTypeConfig.getApplication(), application)
                        && Objects.equals(uploadTypeConfig.getType(), type))
                .findFirst();
    }
}
