package com.inttra.mercury.visibility.outbound.processor.gis;

public enum GISFileSegmentFormat {
    HDR315("%35s%35s%35s%35s%1s"),
    HSTATUSR315("%35s%4s%35s%4s%8s%35s%3s"),
    HDATETIM315("%3s%35s%3s"),
    HNAMECC315("%3s%35s%3s%3s%35s%35s%35s%35s%35s%35s%35s%35s%35s%35s%35s%35s%35s%35s%35s%3s%35s"),
    HREFEREN315("%3s%35s"),
    DCONSIGN315("%5s"),
    DSTATUS315("%3s"),
    DSTSREF315("%3s%35s"),
    DSTSDT315("%3s%35s%3s"),
    DSTSTXT315("%3s%70s"),
    DSTSLOC315("%3s%25s%3s%3s%70s%25s%3s%25s%3s"),
    DTRANSMV315("%3s%17s%3s%17s%35s%9s%3s%35s%3s"),
    DTRANLOC315("%3s%25s%3s%3s%70s%3s%35s%3s"),
    DEQUIPM315("%3s%17s%10s%3s%3s"),
    DGID315("%8s%3s");

    private final String stringFormat;

    GISFileSegmentFormat(String stringFormat) {
        this.stringFormat = stringFormat;
    }

    public String getStringFormat() {
        return stringFormat;
    }
}
