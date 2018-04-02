package com.inttra.mercury.email.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailContent {

    protected String toEmail;
    protected String toName;
    protected String source; // Example: Sender Name <sender@example.com>
    protected String subject;
    protected String contentHtml;
    protected String contentText;

}
