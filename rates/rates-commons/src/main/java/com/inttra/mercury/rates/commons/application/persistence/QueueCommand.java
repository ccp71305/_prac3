package com.inttra.mercury.rates.commons.application.persistence;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;

@JsonTypeInfo(use = NAME, include = PROPERTY)
@JsonSubTypes({
        @JsonSubTypes.Type(value = QueueCommand.CanonicalRateSaveCommand.class, name = "CanonicalRateSaveCommand"),
        @JsonSubTypes.Type(value = QueueCommand.CanonicalAddonSaveCommand.class, name = "CanonicalAddonSaveCommand")
})
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface QueueCommand {
    String COMMAND = "rates-batch-command";

    void visit(QueueCommandHandler handler);

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    class CanonicalRateSaveCommand implements QueueCommand {
        private RateOwnerContext context;
        private String byFilename;
        private CanonicalRate canonicalRate;
        private CommandTrigger commandTrigger;
        private LocalDateTime created;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onCanonicalRateSaveCommand(this);
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    class CanonicalAddonSaveCommand implements QueueCommand {
        private String byFilename;
        private CanonicalAddon canonicalAddon;
        private CommandTrigger commandTrigger;
        private LocalDateTime created;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onCanonicalAddonSaveCommand(this);
        }
    }

    enum CommandTrigger {
        API_REQUEST,
        FILE
    }
}
