package com.inttra.mercury.connections.model.carrierconnections;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ServiceModule {
    @NotNull
    private ModuleType module;

    private String displayName;

    private boolean enabled;

    public String getDisplayName() {
        return module != null ? module.getDisplayName() : this.displayName;
    }

    @JsonIgnore
    public static List<ServiceModule> DEFAULT_SERVICE_MODULES = Arrays.asList(
            ServiceModule.builder().module(ModuleType.Booking).build(),
            ServiceModule.builder().module(ModuleType.ShippingInstruction).build(),
            ServiceModule.builder().module(ModuleType.WebBL).build(),
            ServiceModule.builder().module(ModuleType.ContainerEvent).build(),
            ServiceModule.builder().module(ModuleType.eInvoice).build());
}
