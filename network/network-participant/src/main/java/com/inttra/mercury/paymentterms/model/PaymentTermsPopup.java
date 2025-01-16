package com.inttra.mercury.paymentterms.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTermsPopup {

    private boolean displayPaymentTerms;
    private boolean deadlineElapsed;
}
