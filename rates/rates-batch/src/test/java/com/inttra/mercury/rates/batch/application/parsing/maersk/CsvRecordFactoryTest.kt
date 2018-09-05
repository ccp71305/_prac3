package com.inttra.mercury.rates.batch.application.parsing.maersk

import com.inttra.mercury.rates.batch.utils.shouldBe
import com.inttra.mercury.rates.batch.utils.toJson
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.Test

class CsvRecordFactoryTest {
    private val csvHeader = com.inttra.mercury.rates.batch.application.parsing.maersk.CsvHeaderFactory().fromString(
            "Receipt;Port of Loading;Port Of Discharge;Delivery;Effective Date;Expiry Date;Service Mode;" +
                    "Commodity Name;Inclusive Surcharge;Charge;Rate Basis;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;" +
                    "CNTR_45HDRY;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier")
    private val csvRecordFactory = com.inttra.mercury.rates.batch.application.parsing.maersk.CsvRecordFactory(csvHeader)

    @Test
    fun `should throw exception when not enough columns for header`() {
        //given
        val record = "\"MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;;" +
                ";2200 USD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;8206755;SAFM\""

        //when
        val callable: () -> Unit = { csvRecordFactory.fromString(record) }

        //then
        assertThatThrownBy(callable)
                .hasMessage(com.inttra.mercury.rates.batch.application.parsing.maersk.CsvColumnWithIndex.NO_HEADER_CORRELATION_ERROR)
    }

    @Test
    fun `should create record correctly`() {
        //given
        val record = "\"MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;;" +
                ";2200 USD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM\""

        //when
        val csvRecord = csvRecordFactory.fromString(record)

        //then
        csvRecord.toJson() shouldBe """
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "JPAXT",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharges": ["DPA",
                "ERS",
                "OPA",
                "SBF"],
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "charge": "BAS",
            "rateBasis": "PER_CONTAINER",
            "containers": [{
                "containerType": "40HDRY",
                "cost": {
                    "amount": "2200",
                    "currency": "USD"
                },
                "nonOperatingReefer": false
            }]
        }
        """
    }
}