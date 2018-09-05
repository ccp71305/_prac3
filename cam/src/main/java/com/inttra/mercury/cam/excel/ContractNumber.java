package com.inttra.mercury.cam.excel;

import lombok.Value;

import java.time.LocalDate;

@Value
public final class ContractNumber {
    String number;
    LocalDate effectiveFrom;
    LocalDate effectiveUntil;
}