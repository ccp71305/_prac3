package com.inttra.mercury.oceanschedules.process.loader.config;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class OceanSchedulesLoaderConfigTest {
    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = new OceanSchedulesLoaderConfig();

    /**
     * Test valid value getEsNode
     */
    @Test
    public void getEsNode() {
        testEsNode("A");
    }

    /**
     * test valid getEsPort
     */
    @Test
    public void getEsPort() {
        testEsPort("A");
    }

    /**
     * test valid getEsResource
     */
    @Test
    public void getEsResource() {
        testEsResource("A");
    }

    /**
     * test valid getEsIndexAlias
     */
    @Test
    public void getEsIndexAlias() {
        testEsIndexAlias("A");
    }

    /**
     * test valid getEsIndexBaseName
     */
    @Test
    public void getEsIndexBaseName() {
        testEsIndexBaseName("A");
    }

    /**
     * test valid getEsRequiresAuthorization
     */
    @Test
    public void getEsRequiresAuthorization() {
        testEsRequiresAuthorization("A");
    }

    /**
     * test valid getS3WorkspaceBucket
     */
    @Test
    public void getS3WorkspaceBucket() {
        testS3WorkspaceBucket("A");
    }

    /**
     * test valid getS3StagingPath
     */
    @Test
    public void getS3StagingPath() {
        testS3StagingPath("A");
    }

    /**
     * test valid getS3CurrentPath
     */
    @Test
    public void getS3CurrentPath() {
        testS3CurrentPath("A");
    }

    /**
     * test valid getS3PreviousPath
     */
    @Test
    public void getS3PreviousPath() {
        testS3PreviousPath("A");
    }

    /**
     * test valid getS3ConfigBucket
     */
    @Test
    public void getS3ConfigBucket() {
        testS3ConfigBucket("A");
    }

    /**
     * test valid getS3ServiceTranshipment
     */
    @Test
    public void getS3ServiceTranshipment() {
        testS3ServiceTranshipment("A");
    }

    /**
     * Test valid value setEsNode
     */
    @Test
    public void setEsNode() {
        testEsNode("B");
    }

    /**
     * test valid setEsPort
     */
    @Test
    public void setEsPort() {
        testEsPort("B");
    }

    /**
     * test valid setEsResource
     */
    @Test
    public void setEsResource() {
        testEsResource("B");
    }

    /**
     * test valid setEsIndexAlias
     */
    @Test
    public void setEsIndexAlias() {
        testEsIndexAlias("B");
    }

    /**
     * test valid setEsIndexBaseName
     */
    @Test
    public void setEsIndexBaseName() {
        testEsIndexBaseName("B");
    }

    /**
     * test valid setEsRequiresAuthorization
     */
    @Test
    public void setEsRequiresAuthorization() {
        testEsRequiresAuthorization("B");
    }

    /**
     * test valid setS3WorkspaceBucket
     */
    @Test
    public void setS3WorkspaceBucket() {
        testS3WorkspaceBucket("B");
    }

    /**
     * test valid setS3StagingPath
     */
    @Test
    public void setS3StagingPath() {
        testS3StagingPath("B");
    }

    /**
     * test valid setS3CurrentPath
     */
    @Test
    public void setS3CurrentPath() {
        testS3CurrentPath("B");
    }

    /**
     * test valid setS3PreviousPath
     */
    @Test
    public void setS3PreviousPath() {
        testS3PreviousPath("B");
    }

    /**
     * test valid setS3ConfigBucket
     */
    @Test
    public void setS3ConfigBucket() {
        testS3ConfigBucket("B");
    }

    /**
     * test valid setS3ServiceTranshipment
     */
    @Test
    public void setS3ServiceTranshipment() {
        testS3ServiceTranshipment("B");
    }


    private void testEsNode(String value) {
        oceanSchedulesLoaderConfig.setEsNode(value);
        assertEquals(oceanSchedulesLoaderConfig.getEsNode(), value);
    }

    private void testEsPort(String value) {
        oceanSchedulesLoaderConfig.setEsPort(value);
        assertEquals(oceanSchedulesLoaderConfig.getEsPort(), value);
    }


    private void testEsResource(String value) {
        oceanSchedulesLoaderConfig.setEsResource(value);
        assertEquals(oceanSchedulesLoaderConfig.getEsResource(), value);
    }


    private void testEsIndexAlias(String value) {
        oceanSchedulesLoaderConfig.setEsIndexAlias(value);
        assertEquals(oceanSchedulesLoaderConfig.getEsIndexAlias(), value);
    }


    private void testEsIndexBaseName(String value) {
        oceanSchedulesLoaderConfig.setEsIndexBaseName(value);
        assertEquals(oceanSchedulesLoaderConfig.getEsIndexBaseName(), value);
    }


    private void testEsRequiresAuthorization(String value) {
        oceanSchedulesLoaderConfig.setEsRequiresAuthorization(value);
        assertEquals(oceanSchedulesLoaderConfig.getEsRequiresAuthorization(), value);
    }


    private void testS3WorkspaceBucket(String value) {
        oceanSchedulesLoaderConfig.setS3WorkspaceBucket(value);
        assertEquals(oceanSchedulesLoaderConfig.getS3WorkspaceBucket(), value);
    }


    private void testS3StagingPath(String value) {
        oceanSchedulesLoaderConfig.setS3StagingPath(value);
        assertEquals(oceanSchedulesLoaderConfig.getS3StagingPath(), value);
    }


    private void testS3CurrentPath(String value) {
        oceanSchedulesLoaderConfig.setS3CurrentPath(value);
        assertEquals(oceanSchedulesLoaderConfig.getS3CurrentPath(), value);
    }


    private void testS3PreviousPath(String value) {
        oceanSchedulesLoaderConfig.setS3PreviousPath(value);
        assertEquals(oceanSchedulesLoaderConfig.getS3PreviousPath(), value);
    }


    private void testS3ConfigBucket(String value) {
        oceanSchedulesLoaderConfig.setS3ConfigBucket(value);
        assertEquals(oceanSchedulesLoaderConfig.getS3ConfigBucket(), value);
    }


    private void testS3ServiceTranshipment(String value) {
        oceanSchedulesLoaderConfig.setS3ServiceTranshipment(value);
        assertEquals(oceanSchedulesLoaderConfig.getS3ServiceTranshipment(), value);
    }

}