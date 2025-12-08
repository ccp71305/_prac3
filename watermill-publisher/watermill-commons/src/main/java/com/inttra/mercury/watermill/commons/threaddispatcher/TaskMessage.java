package com.inttra.mercury.watermill.commons.threaddispatcher;

import com.amazonaws.services.sqs.model.Message;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskMessage {
    private Message message = null;
    private String url = null;
}
