package com.inttra.mercury.rates.commons.application.persistence;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import lombok.Builder;
import lombok.Data;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;

@JsonTypeInfo(use = NAME, include = PROPERTY)
@JsonSubTypes({
        @JsonSubTypes.Type(value = QueueCommand.CanonicalRateSaveCommand.class, name = "CanonicalRateSaveCommand")
})
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface QueueCommand {

    void visit(QueueCommandHandler handler);

    @Data
    @Builder
    class CanonicalRateSaveCommand implements QueueCommand {
        private CanonicalRate canonicalRate;

        @Override
        public void visit(QueueCommandHandler handler) {
            handler.onCanonicalRateSaveCommand(this);
        }
    }
}
