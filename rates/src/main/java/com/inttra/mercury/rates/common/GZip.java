package com.inttra.mercury.rates.common;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class GZip {
    private GZip(){
          throw new IllegalStateException("Utility class");
    }
    public static byte[] compress(final byte[] dataArr) throws IOException {
        try (ByteArrayOutputStream obj = new ByteArrayOutputStream();
             GZIPOutputStream gzip = new GZIPOutputStream(obj);) {
            gzip.write(dataArr);
            gzip.flush();
            return obj.toByteArray();
        }
    }

    public static byte[] decompress(final byte[] compressed) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             final GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed));) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = gis.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
            return out.toByteArray();
        }
    }
}
