package com.inttra.mercury.rates.batch.application.parsing.maersk;

import com.inttra.mercury.rates.batch.application.format.detection.CarrierSpecificFormat;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class MaerskCsvFormatDetectorTest {
    private final MaerskCsvFormatDetector formatDetector = new MaerskCsvFormatDetector();

    @Test
    public void shouldDetectByFilenamePattern() {
        //given
        FileStorageItem fileStorageItem = FileStorageItem.builder()
                .originalFileName("Customer Name_Carrier_Route_Commodity_ContractNumber_123.CSV")
                .build();

        //when
        CarrierSpecificFormat detected = formatDetector.detect(fileStorageItem);

        //then
        assertThat(detected).isSameAs(CarrierSpecificFormat.MAERSK_CSV);
    }

    @Test
    public void shouldDetectByExampleFilename() {
        //given
        FileStorageItem fileStorageItem = FileStorageItem.builder()
                .originalFileName("abc/xyz/AGILITY LOGISTICS_MAEU_E1W_FAK_7720083_1.csv")
                .build();

        //when
        CarrierSpecificFormat detected = formatDetector.detect(fileStorageItem);

        //then
        assertThat(detected).isSameAs(CarrierSpecificFormat.MAERSK_CSV);
    }

    @Test
    public void shouldNotSupportNotCsvExtension() {
        //given
        FileStorageItem fileStorageItem = FileStorageItem.builder()
                .originalFileName("abc/xyz/AGILITY LOGISTICS_MAEU_E1W_FAK_7720083_1")
                .build();

        //when
        CarrierSpecificFormat detected = formatDetector.detect(fileStorageItem);

        //then
        assertThat(detected).isSameAs(CarrierSpecificFormat.UNSUPPORTED);
    }

    @Test
    public void shouldNotSupportNotMatchingNamePattern() {
        //given
        FileStorageItem fileStorageItem = FileStorageItem.builder()
                .originalFileName("abc/xyz/AGILITY LOGISTICS_E1W_FAK_7720083.csv")
                .build();

        //when
        CarrierSpecificFormat detected = formatDetector.detect(fileStorageItem);

        //then
        assertThat(detected).isSameAs(CarrierSpecificFormat.UNSUPPORTED);
    }
}