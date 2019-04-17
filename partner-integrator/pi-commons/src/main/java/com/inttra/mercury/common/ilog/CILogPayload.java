package com.inttra.mercury.common.ilog;

import java.math.BigDecimal;

/**
 * The Class CILogArchive.
 */
public class CILogPayload {

    /**
     * The i log archive id.
     */
    private BigDecimal iLogPayloadId;

    /**
     * The content.
     */
    private String content;

    /**
     * The size.
     */
    private int size;

    /**
     * The file name.
     */
    private String fileName;

    /**
     * The encoding.
     */
    private NEncoding encoding = NEncoding.ISO_8859_1;

    /**
     * The algorithm for data storage.
     */
    private NKeyAlgorithm algorithm = NKeyAlgorithm.MD5;

    /**
     * The compression type.
     */
    private NCompressionType compressionType = NCompressionType.None;

    /**
     * Gets the i log archive id.
     *
     * @return the iLogArchiveId
     */
    public BigDecimal getLogPayloadId() {
        return iLogPayloadId;
    }

    /**
     * Sets the i log archive id.
     *
     * @param iLogArchiveId the iLogArchiveId to set
     */
    public void setLogPayloadId(BigDecimal iLogArchiveId) {
        this.iLogPayloadId = iLogArchiveId;
    }

    /**
     * Gets the content.
     *
     * @return the content
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the content.
     *
     * @param content the content to set
     */
    public void setContent(String content) {
        this.content = content;
        if (this.content != null) {
            this.size = this.content.length();
        }
    }

    /**
     * Gets the size.
     *
     * @return the size
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the size.
     *
     * @param size the size to set
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * @return the fileName
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * @param fileName the fileName to set
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * @return the enCoding
     */
    public NEncoding getEncoding() {
        return encoding;
    }

    /**
     * @param enCoding the enCoding to set
     */
    public void setEncoding(NEncoding enCoding) {
        this.encoding = enCoding;
    }

    /**
     * @return the algorithm
     */
    public NKeyAlgorithm getAlgorithm() {
        return algorithm;
    }

    /**
     * @param algorithm the algorithm to set
     */
    public void setAlgorithm(NKeyAlgorithm algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * @return the compressionType
     */
    public NCompressionType getCompressionType() {
        return compressionType;
    }

    /**
     * @param compressionType the compressionType to set
     */
    public void setCompressionType(NCompressionType compressionType) {
        this.compressionType = compressionType;
    }

}
