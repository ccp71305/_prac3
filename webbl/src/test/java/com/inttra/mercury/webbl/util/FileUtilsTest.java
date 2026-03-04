package com.inttra.mercury.webbl.util;

import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.webbl.model.geography.Geography;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.networkservices.geography.CacheGeographyService;
import com.inttra.mercury.webbl.networkservices.networkparticipant.AliasCacheKey;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;

public class FileUtilsTest {

    private static NetworkParticipant getNetworkParticipant(String name, Integer companyId) {
        List<Identifier<NetworkParticipantIdentifierType>> identifier = new ArrayList<>();
        identifier.add(Identifier.<NetworkParticipantIdentifierType>builder()
                .type(NetworkParticipantIdentifierType.scacCode)
                .value("COSU")
                .build());
        return NetworkParticipant.builder().id(1).name(name).inttraCompanyId(companyId).identifier(identifier).build();
    }

    @Test
    public void testZipFileCreation() throws IOException {
        InputStream pdfFileIS = FileUtilsTest.class.getClassLoader().getResourceAsStream("EGLV_000240.pdf");
        File pdfFile = new File("EGLV_000240.pdf");
        assert pdfFileIS != null;
        Files.copy(pdfFileIS, pdfFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        InputStream xmlFileIS = FileUtilsTest.class.getClassLoader().getResourceAsStream("EGLV_000240.xml");
        File xmlFile = new File("EGLV_000240.xml");
        assert xmlFileIS != null;
        Files.copy(xmlFileIS, xmlFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        File testFile = FileUtils.createZipFile(pdfFile, xmlFile);
        List<? extends ZipEntry> entries;
        try (ZipFile zipFile = new ZipFile(testFile)) {
            entries = zipFile.stream().collect(Collectors.toList());
        }
        assertThat(entries).isNotNull().hasSize(2);
        assertThat(entries.stream().map(ZipEntry::getName).collect(Collectors.toList())).containsExactlyInAnyOrder("EGLV_000240.pdf", "EGLV_000240.xml");
        pdfFile.delete();
        xmlFile.delete();
        testFile.delete();
    }

    @Test
    public void testCreateFilesFromByteArray() throws IOException {
        InputStream pdfFileIS = FileUtilsTest.class.getClassLoader().getResourceAsStream("EGLV_000240.pdf");
        assert pdfFileIS != null;
        File file = FileUtils.createFileFromBytes(pdfFileIS.readAllBytes(), "test_file.pdf");
        pdfFileIS.close();
        assertThat(file).isFile().hasFileName("test_file.pdf");
        file.delete();
    }

    @Test
    public void testCreateFileFromBytesNulls() throws IOException {
        assertThat(FileUtils.createFileFromBytes(null, "file")).isNull();
        assertThat(FileUtils.createFileFromBytes(new byte[0], "file")).isNull();
        assertThat(FileUtils.createFileFromBytes("abc".getBytes(), null)).isNull();
    }

    @Test
    public void testTrimFileExtension() {
        assertThat(FileUtils.trimFileExtension("abc.txt")).isEqualTo("abc");
        assertThat(FileUtils.trimFileExtension("abc")).isEqualTo("abc");
        assertThat(FileUtils.trimFileExtension(".hiddenfile")).isEqualTo(".hiddenfile");
    }

    @Test
    public void testMarshalAnnotatedObjectAndException() throws Exception {
        BlCrossReferenceType obj = new BlCrossReferenceType();
        String xml = FileUtils.marshalAnnotatedObject(obj);
        assertThat(xml).contains("bl_cross_reference");

        // Simulate JAXBException
        assertThatThrownBy(() -> FileUtils.marshalAnnotatedObject(new Object() {
            // Not JAXB-annotated, will fail
        })).isInstanceOf(JAXBException.class);
    }

    @Test
    public void testEnsureNamespace() {
        String xmlNoNs = "<bl_cross_reference></bl_cross_reference>";
        String xmlWithNs = "<bl_cross_reference xmlns=\"old\"></bl_cross_reference>";
        String result1 = invokeEnsureNamespace(xmlNoNs);
        String result2 = invokeEnsureNamespace(xmlWithNs);
        assertThat(result1).contains("xmlns=\"http://tempuri.org/BLData.xsd\"");
        assertThat(result2).contains("xmlns=\"http://tempuri.org/BLData.xsd\"");
    }

    private String invokeEnsureNamespace(String xml) {
        try {
            var m = FileUtils.class.getDeclaredMethod("ensureNamespace", String.class);
            m.setAccessible(true);
            return (String) m.invoke(null, xml);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testCalcKey() {
        OffsetDateTime odt = OffsetDateTime.parse("2024-06-01T12:34:56+00:00");
        String key = FileUtils.calcKey(odt, "BLID", "SEQ");
        assertThat(key).isEqualTo("2024/06/01/12/BLID_SEQ");
    }

    @Test
    public void testCreateZipFileException() {
        File notExist = new File("not_exist.pdf");
        File xml = new File("not_exist.xml");
        assertThatThrownBy(() -> FileUtils.createZipFile(notExist, xml)).isInstanceOf(IOException.class);
    }

    @Test
    public void testGetCrossReferenceType() throws Exception {
        BLVersion blVersion = loadBLVersion();
        MetaData metaData = loadMetaData();
        CacheNetworkParticipantService participantService = Mockito.mock(CacheNetworkParticipantService.class);
        CacheGeographyService geographyService = Mockito.mock(CacheGeographyService.class);
        initializeMocks(participantService, geographyService);
        BlCrossReferenceType blCrossReferenceType = FileUtils.getBlCrossReferenceType(blVersion, metaData, participantService);
        assertThat(blCrossReferenceType).isNotNull().extracting("control").isNotNull().extracting("senderId").isNotNull();
    }

    @Test
    public void testUnmarshalBlCrossReferenceType() throws Exception {
        String xmlString = TestUtil.loadResource("EGLV_000240.xml");
        BlCrossReferenceType crossReferenceType = FileUtils.unmarshalBlCrossReferenceType(xmlString);
        assertThat(crossReferenceType).isNotNull().extracting("control").isNotNull().extracting("senderId").isNotNull();
    }

    private BLVersion loadBLVersion() throws Exception {
        String jsonString = TestUtil.loadResource("bl_link.json");
        return Json.fromJsonString(jsonString, BLVersion.class);
    }

    private MetaData loadMetaData() throws Exception {
        String jsonString = TestUtil.loadResource("meta_data.json");
        return MetaData.parseJson(jsonString);
    }

    private void initializeMocks(CacheNetworkParticipantService networkParticipantService, CacheGeographyService geographyService) {
        doReturn(Optional.of(getNetworkParticipant("carrier", 1))).
                when(networkParticipantService)
                .getNetworkParticipantBySCACCode(anyString());
        doReturn(Optional.of(getNetworkParticipant("customer1", 2))).
                when(networkParticipantService)
                .getNetworkParticipantByAlias(any(AliasCacheKey.class));
        doReturn(Optional.of(getNetworkParticipant("customer2", 3))).
                when(networkParticipantService)
                .getNetworkParticipantByCompanyId(anyString());
        doReturn(Optional.of(Geography.builder().build())).
                when(geographyService)
                .getByLocationCode(anyString());
    }

    @Test
    public void testGetXMLFile_CreatesFileWithCorrectContent() throws Exception {
        MetaData metaData = Mockito.mock(MetaData.class);
        BlCrossReferenceType blCrossReferenceType = new BlCrossReferenceType();
        // Set up projections to return a file name
        java.util.Map<String, String> projections = new java.util.HashMap<>();
        projections.put("originalFileName", "test_document.pdf");
        Mockito.when(metaData.getProjections()).thenReturn(projections);

        File xmlFile = FileUtils.getXMLFile(metaData, blCrossReferenceType);

        assertThat(xmlFile).isFile();
        assertThat(xmlFile.getName()).isEqualTo("test_document.xml");
        String content = Files.readString(xmlFile.toPath());
        assertThat(content).contains("bl_cross_reference");
        xmlFile.delete();
    }

}