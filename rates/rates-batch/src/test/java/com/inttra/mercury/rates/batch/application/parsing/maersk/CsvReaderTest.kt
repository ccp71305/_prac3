package com.inttra.mercury.rates.batch.application.parsing.maersk

import com.inttra.mercury.rates.batch.utils.shouldBe
import com.inttra.mercury.rates.batch.utils.toJson
import org.junit.Test
import java.util.ArrayList

class CsvReaderTest {
    @Test
    fun `should read csv and map to unresolved rate`() {
        //given
        val csv =
                """Receipt;Port of Loading;Port Of Discharge;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharge;Charge;Rate Basis;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_20REEF   NOR;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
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
        val reader = com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReader(csv)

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
            "containerType": "40HDRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "2200",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "3000",
                    "currency": "JPY"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "48000",
                    "currency": "JPY"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1205",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "120",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "860",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "34",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": false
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
            "containerType": "20DRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1155",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "450",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "625",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "74",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1110",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "60",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "230",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "9",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": false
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
            "containerType": "40DRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1700",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "450",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "980",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "111",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1205",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "120",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "860",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "34",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": false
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
            "containerType": "40HDRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1700",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "450",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "980",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "111",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1205",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "120",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "860",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "34",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": false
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
            "containerType": "20REEF",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "2200",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "450",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1380",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "111",
                    "currency": "CNY"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1205",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "120",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "860",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "34",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": true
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
            "containerType": "20DRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1070",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "1200",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "2800",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1950",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1110",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "60",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "230",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "9",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": false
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
            "containerType": "40DRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1475",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "1200",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "4300",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "3330",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1205",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "120",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "860",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "34",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": false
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
            "containerType": "40HDRY",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1475",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "1200",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "4300",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "3330",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1205",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "120",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "860",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "34",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": false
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
            "containerType": "20REEF",
            "charges": [{
                "chargeCode": "BAS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1975",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFD",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "CFO",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "DDF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "1200",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "DHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "4300",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "IMP",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "3330",
                    "currency": "THB"
                }
            },
            {
                "chargeCode": "ODF",
                "rateBasis": "PER_DOC",
                "cost": {
                    "amount": "310",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "PSS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "0",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "OHC",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "1205",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "EBS",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "120",
                    "currency": "USD"
                }
            },
            {
                "chargeCode": "FRI",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "860",
                    "currency": "MAD"
                }
            },
            {
                "chargeCode": "GTE",
                "rateBasis": "PER_CONTAINER",
                "cost": {
                    "amount": "34",
                    "currency": "MAD"
                }
            }],
            "nonOperatingReefer": true
        }]"""
    }

    private fun readAllRates(reader: com.inttra.mercury.rates.batch.application.parsing.maersk.CsvReader): List<com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRate> {
        val rates = ArrayList<com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRate>()
        while (true) {
            val rate = reader.readUnresolvedRate() ?: break
            rates.add(rate)
        }
        return rates
    }
}