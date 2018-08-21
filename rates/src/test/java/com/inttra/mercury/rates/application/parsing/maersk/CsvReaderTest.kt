package com.inttra.mercury.rates.application.parsing.maersk

import com.inttra.mercury.rates.bb.functions.shouldBe
import com.inttra.mercury.rates.bb.functions.toJson
import com.inttra.mercury.rates.infrastructure.FileStorage
import com.inttra.mercury.rates.infrastructure.filestorage.FileStorageItem
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.eq
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import java.util.ArrayList

class CsvReaderTest {
    private val fileStorageItem = FileStorageItem.builder()
            .bucket("rates_ingestion")
            .path("AGILITY TRANSITARIOS, LDA_SAFM_E2E_FAK_8206755_14.csv")
            .build()

    @Mock
    private val fileStorage: FileStorage? = null

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    fun `should read csv and map to unresolved rate`() {
        //given
        val csv =
                """Receipt;Port of Loading;Port Of Discharge;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharge;Charge;Rate Basis;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_45HDRY;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;;;2200 USD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;;;3000 JPY;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;;;48000 JPY;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;;;310 MAD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;;;1205 MAD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;;;120 USD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;;;860 MAD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;;;34 MAD;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;1155 USD;1700 USD;1700 USD;2200 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;450 CNY;450 CNY;450 CNY;450 CNY;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;625 CNY;980 CNY;980 CNY;1380 CNY;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;IMP;PER_CONTAINER;74 CNY;111 CNY;111 CNY;111 CNY;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;310 MAD;310 MAD;310 MAD;310 MAD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;1110 MAD;1205 MAD;1205 MAD;1205 MAD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;60 USD;120 USD;120 USD;120 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;230 MAD;860 MAD;860 MAD;860 MAD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;9 MAD;34 MAD;34 MAD;34 MAD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;1070 USD;1475 USD;1475 USD;1975 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;1200 THB;1200 THB;1200 THB;1200 THB;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;2800 THB;4300 THB;4300 THB;4300 THB;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;IMP;PER_CONTAINER;1950 THB;3330 THB;3330 THB;3330 THB;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;310 MAD;310 MAD;310 MAD;310 MAD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;1110 MAD;1205 MAD;1205 MAD;1205 MAD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;60 USD;120 USD;120 USD;120 USD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;230 MAD;860 MAD;860 MAD;860 MAD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;9 MAD;34 MAD;34 MAD;34 MAD;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM""""
        given(fileStorage?.get(eq(fileStorageItem.bucket), eq(fileStorageItem.path)))
                .willReturn(csv)
        val reader = CsvReader(fileStorage, fileStorageItem)

        //when
        val rates = readAllRates(reader)

        //then
        rates.toJson() shouldBe """
        [{
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "JPAXT",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_40HDRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "2200 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "3000 JPY"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "48000 JPY"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1205 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "120 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "860 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "34 MAD"
            }]
        },
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "CNAQG",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_20DRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "1155 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "450 CNY"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "625 CNY"
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": "74 CNY"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1110 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "60 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "230 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "9 MAD"
            }]
        },
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "CNAQG",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_45HDRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "2200 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "450 CNY"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1380 CNY"
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": "111 CNY"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1205 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "120 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "860 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "34 MAD"
            }]
        },
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "CNAQG",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_40HDRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "1700 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "450 CNY"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "980 CNY"
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": "111 CNY"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1205 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "120 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "860 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "34 MAD"
            }]
        },
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "CNAQG",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_40DRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "1700 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "450 CNY"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "980 CNY"
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": "111 CNY"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1205 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "120 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "860 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "34 MAD"
            }]
        },
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "THBKK",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_20DRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "1070 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "1200 THB"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "2800 THB"
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": "1950 THB"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1110 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "60 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "230 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "9 MAD"
            }]
        },
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "THBKK",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_45HDRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "1975 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "1200 THB"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "4300 THB"
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": "3330 THB"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1205 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "120 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "860 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "34 MAD"
            }]
        },
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "THBKK",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_40HDRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "1475 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "1200 THB"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "4300 THB"
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": "3330 THB"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1205 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "120 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "860 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "34 MAD"
            }]
        },
        {
            "key": {
                "receipt": "MAAGA",
                "portOfLoad": "",
                "portOfDischarge": "",
                "delivery": "THBKK",
                "effectiveDate": "01-Aug-2018",
                "expiryDate": "31-Aug-2018",
                "serviceMode": "CY / CY",
                "commodityName": "FAK",
                "inclusiveSurcharge": "DPA,ERS,OPA,SBF,",
                "quoteNumber": "QT-SAFM-30513238-2",
                "customerName": "AGILITY TRANSITARIOS, LDA",
                "lastAcceptance": "08-01-2018 00:00:00",
                "contractNumber": "8206755",
                "carrier": "SAFM"
            },
            "containerType": "CNTR_40DRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": "1475 USD"
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": "1200 THB"
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "4300 THB"
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": "3330 THB"
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": "310 MAD"
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": "0 USD"
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": "1205 MAD"
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": "120 USD"
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": "860 MAD"
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": "34 MAD"
            }]
        }]"""
    }

    private fun readAllRates(reader: CsvReader): List<UnresolvedRate> {
        val rates = ArrayList<UnresolvedRate>()
        while (true) {
            val rate = reader.readUnresolvedRate() ?: break
            rates.add(rate)
        }
        return rates
    }
}