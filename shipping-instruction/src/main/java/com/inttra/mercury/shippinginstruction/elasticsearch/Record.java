package com.inttra.mercury.shippinginstruction.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface Record {
    @JsonIgnore
    String getId();
}
