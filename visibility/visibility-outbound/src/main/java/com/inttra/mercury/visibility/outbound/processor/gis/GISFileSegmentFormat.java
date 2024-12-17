package com.inttra.mercury.visibility.outbound.processor.gis;

public enum GISFileSegmentFormat {
    HDR315("%-11s%-35s%-35s%-35s%-35s%-1s"),
    HSTATUSR315("%-11s%-35s%-4s%-35s%-4s%-8s%-35s%-3s"),
    HDATETIM315("%-11s%-3s%-35s%-3s"),
    HNAMECC315("%-11s%-3s%-35s%-3s%-3s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-35s%-3s%-35s"),
    HREFEREN315("%-11s%-3s%-35s"),
    DCONSIGN315("%-11s%-5s"),
    DSTATUS315("%-11s%-3s"),
    DSTSREF315("%-11s%-3s%-35s"),
    DSTSDT315("%-11s%-3s%-35s%-3s"),
    DSTSTXT315("%-11s%-3s%-512s"),
    DSTSLOC315("%-11s%-3s%-25s%-3s%-3s%-70s%-25s%-3s%-25s%-3s"),
    DTRANSMV315("%-11s%-3s%-17s%-3s%-17s%-35s%-9s%-3s%-35s%-3s"),
    DTRANLOC315("%-11s%-3s%-25s%-3s%-3s%-70s"),
    DTRANLOC315_DATE("%-3s%-35s%-3s"),
    DEQUIPM315("%-11s%-3s%-17s%-10s%-3s%-3s"),
    DEQUIP2315("%-11s%-3s%-35s"),
    DGID315("%-11s%-8s%-3s");

    private final String stringFormat;

    GISFileSegmentFormat(String stringFormat) {
        this.stringFormat = stringFormat;
    }

    public String getStringFormat() {
        return stringFormat;
    }
}
