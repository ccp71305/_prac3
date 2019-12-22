package com.inttra.mercury.shippinginstruction.model;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class GZip {

    public static byte[] compress(final byte[] dataArr) throws IOException {
        ByteArrayOutputStream obj = new ByteArrayOutputStream();
        GZIPOutputStream gzip = new GZIPOutputStream(obj);
        gzip.write(dataArr);
        gzip.flush();
        gzip.close();
        return obj.toByteArray();
    }

    public static byte[] decompress(final byte[] compressed) throws IOException {
        final GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed));
        byte[] buffer = new byte[1024];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int len;
        while ((len = gis.read(buffer)) > 0) {
            out.write(buffer, 0, len);
        }
        gis.close();
        out.close();
        return out.toByteArray();
    }
}
