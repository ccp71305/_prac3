package com.inttra.mercury.cam.excel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public final class ContractNumber {
    String number;
    LocalDate effectiveFrom;
    LocalDate effectiveUntil;
}