package com.inttra.mercury.oceanschedulesloader.tasks;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;

import java.io.*;
import java.nio.file.Files;

/**
 *
 */
public class OceanSchedulesS3FileGrabber {
    private static final int BUFFER_SIZE = 1024;
    private final AmazonS3 s3Client;
    private final String s3BucketPath;
    private final String s3ObjectName;
    private final String fileStashLocation;

    public OceanSchedulesS3FileGrabber(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        this.s3BucketPath = oceanSchedulesLoaderConfig.getS3Config().getS3BucketPath();
        this.fileStashLocation = oceanSchedulesLoaderConfig.getS3Config().getFileStashLocation();
        this.s3ObjectName = oceanSchedulesLoaderConfig.getS3Config().getS3ObjectName();
        s3Client = AmazonS3ClientBuilder.defaultClient();
    }

    public void writeFileToDisk() throws IOException {
        InputStream in = s3Client.getObject(s3BucketPath, s3ObjectName).getObjectContent();
        Files.copy(in, new File(fileStashLocation).toPath());
        extractTarGZ(new BufferedInputStream(new FileInputStream(fileStashLocation)));
    }

    private void extractTarGZ(InputStream in) throws IOException {
        GzipCompressorInputStream gzipIn = new GzipCompressorInputStream(in);
        try (TarArchiveInputStream tarIn = new TarArchiveInputStream(gzipIn)) {
            TarArchiveEntry entry;

            while ((entry = (TarArchiveEntry) tarIn.getNextEntry()) != null) {
                /** If the entry is a directory, create the directory. **/
                if (entry.isDirectory()) {
                    File f = new File(entry.getName());
                    boolean created = f.mkdir();
                    if (!created) {
                        System.out.printf("Unable to create directory '%s', during extraction of archive contents.\n",
                              f.getAbsolutePath());
                    }
                } else {
                    int count;
                    byte data[] = new byte[BUFFER_SIZE];
                    FileOutputStream fos = new FileOutputStream(entry.getName(), false);
                    try (BufferedOutputStream dest = new BufferedOutputStream(fos, BUFFER_SIZE)) {
                        while ((count = tarIn.read(data, 0, BUFFER_SIZE)) != -1) {
                            dest.write(data, 0, count);
                        }
                        dest.close();
                    }
                }
            }

            tarIn.close();
            System.out.println("Untar completed successfully!");
        }
    }

}
