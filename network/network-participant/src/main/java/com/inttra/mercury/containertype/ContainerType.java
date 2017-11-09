package com.inttra.mercury.containertype;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Getter
public class ContainerType {
    public static final List<ContainerType> ALL = Arrays.asList(
            new ContainerType("22G0", 20, 8.5, "20 Standard Dry", 0, "22G0", 1),
            new ContainerType("42G0", 40, 8.5, "40 Standard Dry", 0, "42G0", 2),
            new ContainerType("22R1", 20, 8.5, "20 Reefer", 1, "22R1", 1),
            new ContainerType("42R1", 40, 8.5, "40 Reefer", 1, "42R1", 2),
            new ContainerType("22B0", 20, 8.5, "20 Bulk", 0, "22B0", 1),
            new ContainerType("22P1", 20, 8.5, "20 Flat Rack", 0, "22P1", 1),
            new ContainerType("22UP", 20, 8.5, "20 Hard Top", 0, "22UP" , 1),
            new ContainerType("25G0", 20, 9.5, "20 High Cube", 0, "25G0", 1),
            new ContainerType("25T0", 20, 9.5, "20 High Cube Tank", 0, "", 1),
            new ContainerType("22H0", 20, 8.5, "20 Insulated", 1, "22H0", 1),
            new ContainerType("22U0", 20, 8.5, "20 Open Top", 0, "22U1" , 1),
            new ContainerType("29P0", 20, 1, "20 Platform", 0, "29P0" , 1),
            new ContainerType("22P3", 20, 8.5, "20 Collapsible Flat Rack", 0, "22P3", 1),
            new ContainerType("22R9", 20, 8.5, "20 Reefer (non food)", 1, "22R1", 1),
            new ContainerType("25R1", 20, 9.5, "20 Reefer High Cube", 0, "25R1" , 1),
            new ContainerType("22T6", 20, 8.5, "20 Tank (dangerous)", 2, "22T0" , 1),
            new ContainerType("22T0", 20, 8.5, "20 Tank (Non-dangerous)", 2, "22T0", 1),
            new ContainerType("22V0", 20, 8.5, "20 Closed Vented", 0, "22VH" , 1),
            new ContainerType("42P1", 40, 8.5, "40 Flat Rack", 0, "42P1", 2),
            new ContainerType("42U6", 40, 8.5, "40 Hard Top", 0, "42U1", 2),
            new ContainerType("45R9", 40, 9.5, "40 High Cube Reefer (Non Food)", 1, "45R1", 2),
            new ContainerType("45G0", 40, 9.5, "40 High Cube", 0, "45G0", 2),
            new ContainerType("45U6", 40, 9.5, "40 High Cube Hard Top", 0, "45UP", 2),
            new ContainerType("45U1", 40, 9.6, "40 High Cube Open Top", 0, "42U1", 2),
            new ContainerType("42H0", 40, 8.5, "40 Insulated", 1, "42H0", 2),
            new ContainerType("42U0", 40, 8.5, "40 Open Top", 0, "42U1", 2),
            new ContainerType("49P0", 40, 4, "40 Platform", 0, "49P0", 2),
            new ContainerType("42P3", 40, 8.5, "40 Platform (Collapsible)", 0, "42P3", 2),
            new ContainerType("45P3", 40, 9.5, "40 Platform High Cube", 0, "49P0", 2),
            new ContainerType("42R9", 40, 8.5, "40 Reefer (non food)", 1, "42R1", 2),
            new ContainerType("45R1", 40, 9.5, "40 Reefer High Cube", 1, "45R1", 2),
            new ContainerType("42T0", 40, 8.5, "40 Tank", 2, "42T0", 2),
            new ContainerType("42V0", 40, 8.5, "40 Ventilated", 0, "42VH", 2),
            new ContainerType("L5G0", 45, 9, "45 High Cube (Standard Dry)", 0, "L5G1", 2.25),
            new ContainerType("L5R1", 45, 9.5, "45 Reefer High Cube", 1, "L5R1", 2.25),
            new ContainerType("M2G0", 48, 8.5, "48 General Purpose", 0, "M2G0", 2.40),
            new ContainerType("P5G0", 53, 9.6, "53 General Purpose", 0, "42G0", 2.65),
            new ContainerType("PPG0", 53, 9.6, "53 Open Top", 0, "42G0", 2.65));

    private ContainerType(String code, int length, double height, String description, int reefer, String equivalentToCode, double teu) {
        this.code = code;
        this.length = length;
        this.height = height;
        this.description = description;
        this.reefer = reefer;
        this.equivalentToCode = equivalentToCode;
        this.teu = teu;
    }

    private final String code;
    private final int length;
    private final double height;
    private final String description;
    private final int reefer;
    private final String equivalentToCode;
    private final double teu;

    public static double getTEU(String code){
        Optional<ContainerType> optionalContainerType = ALL.stream()
                .filter(containerType -> containerType.getCode().equals(code))
                .findFirst();
        if(optionalContainerType.isPresent()) {
            return optionalContainerType.get().getTeu();
        }
        throw new RuntimeException("Container Type with the code not found :" + code);
    }
}
