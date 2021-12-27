package com.inttra.mercury.selfservicereportsengine.engine.model;

import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@NoArgsConstructor
public class ReportOutput {

    @Getter
    private List<ReportFile> reportFileList;

    @Setter
    private boolean zippedOutput;


    public void addReportFile(ReportFile reportFile) {
        if(this.reportFileList == null) {
            this.reportFileList = new ArrayList<>();
        }
        this.reportFileList.add(reportFile);
    }

    public String getOutputType() {
        return getFileNameExtension();
    }

    public byte[] getOutput() {
        return zippedOutput ? createZip() : this.reportFileList.get(0).getDataStream().readAllBytes();
    }
    private String getFileNameExtension() {
        if(reportFileList != null) {
            if(reportFileList.size() == 0) {
                return null;
            } else if (reportFileList.size() > 1 || zippedOutput) {
                return "ZIP";
            }
            else {
                return FilenameUtils.getExtension(reportFileList.get(0).getName());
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
                zipOutputStream.putNextEntry(new ZipEntry(reportFile.getName()));

                byte[] buffer = new byte[1024];
                int len;
                while ((len = reportFile.getDataStream().read(buffer)) > 0) {
                    zipOutputStream.write(buffer, 0, len);
                }
                zipOutputStream.closeEntry();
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
}
