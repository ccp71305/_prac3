package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Subscriptions {

    @NotNull
    @Positive
    private Integer total;

    @NotNull
    @Positive
    private Integer offSet;

    @NotNull
    @Positive
    private Integer batchSize;

    private List<Subscription> results;

    public void add(Subscriptions batchSubscriptions) {
        if (this.getResults() == null) {
            this.setResults(batchSubscriptions.getResults());
        } else {
            this.getResults().addAll(batchSubscriptions.getResults());
        }
        this.setBatchSize(
                this.getBatchSize() == null ? batchSubscriptions.getBatchSize()
                        : batchSubscriptions.getBatchSize() + this.getBatchSize()
        );
        this.setTotal(
                this.getTotal() == null ? batchSubscriptions.getTotal()
                        : batchSubscriptions.getTotal() + this.getTotal()
        );
    }
}
