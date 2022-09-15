package com.inttra.mercury.selfservicereportsengine.engine.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@NoArgsConstructor
public class ReportOutput implements AutoCloseable{

    private final int MIN_FILE_SIZE_TO_ZIP_IN_MB = 10;

    @Getter
    private List<ReportFile> reportFileList;

    @Setter
    private boolean zippedOutput;


    public void addReportFile(ReportFile reportFile) {
        if(this.reportFileList == null) {
            this.reportFileList = new ArrayList<>();
        }
        this.reportFileList.add(reportFile);
        setOutput();
    }

    /**
     * Set output to Zipped when
     *  1. There are more than 1 file
     *  2. Single file more than 10 MB size.
     */
    private void setOutput() {
        if (!zippedOutput) {
            if (reportFileList.size() > 1) {
                this.zippedOutput = true;
            }
            else {
                int fileSizeInBytes = this.reportFileList.get(0).getData().length;
                if ((fileSizeInBytes /( 1024 * 1024)) >= MIN_FILE_SIZE_TO_ZIP_IN_MB) {
                    this.zippedOutput = true;
                }
            }
        }
    }

    public String getOutputType() {
        return getFileNameExtension();
    }

    public byte[] getOutput() {
        return zippedOutput ? createZip() : this.reportFileList.get(0).getData();
    }
    private String getFileNameExtension() {
        if(reportFileList != null) {
            if(reportFileList.size() == 0) {
                return null;
            } else if (reportFileList.size() > 1 || zippedOutput) {
                return "ZIP";
            }
            else {
                return reportFileList.get(0).getFileExtension();
            }
        }
        return null;
    }

    private byte[] createZip() {
        if(this.reportFileList == null || this.reportFileList.isEmpty()) {
            return null;
        }

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream);
        try {

            for (ReportFile reportFile : this.reportFileList) {
                if(reportFile.getData() != null && reportFile.getData().length > 0) {
                    zipOutputStream.putNextEntry(new ZipEntry(reportFile.getName()+"."+
                            (StringUtils.isNotBlank(reportFile.getFileExtension())?reportFile.getFileExtension().toLowerCase():"xlsx")));
                    zipOutputStream.write(reportFile.getData(), 0, reportFile.getData().length);
                    zipOutputStream.closeEntry();
                }
            }
            zipOutputStream.finish();
            byte[] zippedByteArray = byteArrayOutputStream.toByteArray();
            zipOutputStream.close();
            byteArrayOutputStream.close();
            return zippedByteArray;
        }
        catch (Exception ex) {
            throw new RuntimeException("Error while zipping the results" , ex);
        }
    }


    @Override
    public void close() throws Exception {
        // Clear the results array after being used.
        if(this.reportFileList != null) {
            for (ReportFile reportFile : this.reportFileList) {
                if(reportFile != null) {
                    reportFile.dispose();
                }
            }
        }
    }
}
