package com.inttra.mercury.cfast.batch.application;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;

@JsonTypeInfo(use = NAME, include = PROPERTY)
@JsonSubTypes({
        @JsonSubTypes.Type(value = QueueCommand.ForecastSaveCommand.class, name = "ForecastSaveCommand"),
        @JsonSubTypes.Type(value = QueueCommand.ForecastDeleteCommand.class, name = "ForecastDeleteCommand"),
        @JsonSubTypes.Type(value = QueueCommand.SupplySaveCommand.class, name = "SupplySaveCommand"),
        @JsonSubTypes.Type(value = QueueCommand.SupplyDeleteCommand.class, name = "SupplyDeleteCommand")
})
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface QueueCommand {
    String COMMAND = "cfast-batch-command";

    void visit(QueueCommandHandler handler);

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    class ForecastSaveCommand implements QueueCommand {
        private TenantContext context;
        private Forecast forecast;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onForecastSaveCommand(this);
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    class ForecastDeleteCommand implements QueueCommand {
        private TenantContext context;
        private Forecast forecast;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onForecastDeleteCommand(this);
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    class SupplySaveCommand implements QueueCommand {
        private TenantContext context;
        private Supply supply;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onSupplySaveCommand(this);
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    class SupplyDeleteCommand implements QueueCommand {
        private TenantContext context;
        private Supply supply;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onSupplyDeleteCommand(this);
        }
    }
}
