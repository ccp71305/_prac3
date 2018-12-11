package com.inttra.mercury.cfast.batch.application;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.atlantida.appianway.WorkflowAware;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;

@JsonTypeInfo(use = NAME, include = PROPERTY)
@JsonSubTypes({
        @JsonSubTypes.Type(value = QueueCommand.ForecastSaveCommand.class, name = "ForecastSaveCommand"),
        @JsonSubTypes.Type(value = QueueCommand.SupplySaveCommand.class, name = "SupplySaveCommand")
})
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface QueueCommand extends WorkflowAware {

    void visit(QueueCommandHandler handler);

    @Data
    @Builder
    class ForecastSaveCommand implements QueueCommand {
        private String workflowId;
        private String parentWorkflowId;
        private String rootWorkflowId;
        private TenantContext context;
        private Forecast forecast;
        private LocalDateTime created;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onForecastSaveCommand(this);
        }
    }

    @Data
    @Builder
    class SupplySaveCommand implements QueueCommand {
        private String workflowId;
        private String parentWorkflowId;
        private String rootWorkflowId;
        private Supply supply;
        private LocalDateTime created;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onSupplySaveCommand(this);
        }
    }
}
