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
                """Receipt;Load Port;Discharge Port;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharges;Charge;Rate Basis;Currency;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_20REEF   NOR;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;USD;;;2200;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;USD;;;0;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;USD;;;0;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;JPY;;;3000;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;JPY;;;48000;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;MAD;;;310;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;USD;;;0;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;MAD;;;1205;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;USD;;;120;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;MAD;;;860;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;MAD;;;34;;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;USD;1155;1700;1700;2200;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;USD;0;0 USD;0;0;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;USD;0;0 USD;0;0;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;CNY;450;450;450;450;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;CNY;625;980;980;1380;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;IMP;PER_CONTAINER;CNY;74;111;111;111;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;MAD;310;310;310;310;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;USD;0;0;0;0;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;MAD;1110;1205;1205;1205;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;USD;60;120;120;120;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;MAD;230;860;860;860;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;MAD;9;34;34;34;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;USD;1070;1475;1475;1975;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;USD;0;0;0;0;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;USD;0;0;0;0;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;THB;1200;1200;1200;1200;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;THB;2800;4300;4300;4300;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;IMP;PER_CONTAINER;THB;1950;3330;3330;3330;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;MAD;310;310;310;310;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;USD;0;0;0;0;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;MAD;1110;1205;1205;1205;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;USD;60;120;120;120;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;MAD;230;860;860;860;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;MAD;9;34;34;34;QT-SAFM-30513238-2;AGILITY TRANSITARIOS, LDA;08-01-2018 00:00:00;8206755;SAFM""""
        val reader = CsvReaderFactory().createFrom(csv)

        //when
        val rates = readAllRates(reader)

        //then
        rates.toJson() shouldBe """
        [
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "40HDRY",
                    "nonOperatingReefer": false
                },
                "charges": [
                    {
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
                    }
                ]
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "40HDRY",
                    "nonOperatingReefer": false
                },
                "charges": [
                    {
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
                    }
                ]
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "40DRY",
                    "nonOperatingReefer": false
                },
                "charges": [
                    {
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
                            "amount": "0 USD",
                            "currency": "USD"
                        }
                    },
                    {
                        "chargeCode": "CFO",
                        "rateBasis": "PER_CONTAINER",
                        "cost": {
                            "amount": "0 USD",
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
                    }
                ]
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "20REEF",
                    "nonOperatingReefer": true
                },
                "charges": [
                    {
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
                    }
                ]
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "20DRY",
                    "nonOperatingReefer": false
                },
                "charges": [
                    {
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
                    }
                ]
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "40HDRY",
                    "nonOperatingReefer": false
                },
                "charges": [
                    {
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
                    }
                ]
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "40DRY",
                    "nonOperatingReefer": false
                },
                "charges": [
                    {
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
                    }
                ]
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "20REEF",
                    "nonOperatingReefer": true
                },
                "charges": [
                    {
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
                    }
                ]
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
                    "inclusiveSurcharges": [
                        "DPA",
                        "ERS",
                        "OPA",
                        "SBF"
                    ],
                    "quoteNumber": "QT-SAFM-30513238-2",
                    "customerName": "AGILITY TRANSITARIOS, LDA",
                    "lastAcceptance": "08-01-2018 00:00:00",
                    "contractNumber": "8206755",
                    "carrier": "SAFM",
                    "containerType": "20DRY",
                    "nonOperatingReefer": false
                },
                "charges": [
                    {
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
                    }
                ]
            }
        ]
        ]"""
    }

    private fun readAllRates(reader: CsvReader): List<UnresolvedRate> {
        val rates = ArrayList<UnresolvedRate>()
        while (reader.hasNext()) {
            rates.add(reader.next())
        }
        return rates
    }
}