package com.inttra.mercury.email.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailContent<T> {

    // RFC822 addresses standard
    protected String toEmail;
    protected String toName;

    protected T fromName;
    protected T fromEmail;
    protected T subject;
    protected T contentHtml;
    protected T contentText;

}
