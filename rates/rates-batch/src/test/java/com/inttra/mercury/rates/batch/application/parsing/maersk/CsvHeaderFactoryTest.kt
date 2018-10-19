package com.inttra.mercury.rates.batch.application.parsing.maersk

import com.inttra.mercury.rates.batch.utils.shouldBe
import com.inttra.mercury.rates.batch.utils.toJson
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class CsvHeaderFactoryTest {
    private val csvHeaderFactory = CsvHeaderFactory()

    @Test
    fun `should throw exception on missing column`() {
        //given
        val header = "Receipt;Port of Loading;Port Of Discharge;Delivery;Effective Date;Expiry Date;Service Mode;" +
                "Commodity Name;Inclusive Surcharge;Charge;Rate Basis;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_45HDRY;" +
                "Quote Number;Customer Name;Last Acceptance Date;Carrier"

        //when
        val csvHeader = csvHeaderFactory.fromString(header)

        //then
        assertThat(csvHeader.isSuccess).isFalse()
        assertThat(csvHeader.errorString).contains(CsvHeaderFactory.REQUIRED_COLUMNS_NOT_PRESENT_ERROR)
    }

    @Test
    fun `should throw exception on no container column`() {
        //given
        val header = "Receipt;Port of Loading;Port Of Discharge;Delivery;Effective Date;Expiry Date;Service Mode;" +
                "Commodity Name;Inclusive Surcharge;Charge;Rate Basis;Quote Number;Customer Name;" +
                "Last Acceptance Date;Contract Number;Carrier"

        //when
        val csvHeader = csvHeaderFactory.fromString(header)

        //then
        assertThat(csvHeader.isSuccess).isFalse()
        assertThat(csvHeader.errorString).contains(CsvHeaderFactory.MIN_ONE_CONTAINER_ERROR)
    }

    @Test
    fun `should create header correctly`() {
        //given
        val header = "Receipt;Port of Loading;Port Of Discharge;Delivery;Effective Date;Expiry Date;Service Mode;" +
                "Commodity Name;Inclusive Surcharge;Charge;Rate Basis;CNTR_20DRY;CNTR_UNKNOWN;CNTR_40DRY;CNTR_40HDRY;" +
                "CNTR_45HDRY;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier"

        //when
        val csvHeader = csvHeaderFactory.fromString(header)

        //then
        csvHeader.get().toJson() shouldBe """
        {
            "columns": [{
                "csvColumn": {
                    "columnName": "Receipt",
                    "recordSetter": {

                    }
                },
                "columnIndex": 0
            },
            {
                "csvColumn": {
                    "columnName": "Port of Loading",
                    "recordSetter": {

                    }
                },
                "columnIndex": 1
            },
            {
                "csvColumn": {
                    "columnName": "Port Of Discharge",
                    "recordSetter": {

                    }
                },
                "columnIndex": 2
            },
            {
                "csvColumn": {
                    "columnName": "Delivery",
                    "recordSetter": {

                    }
                },
                "columnIndex": 3
            },
            {
                "csvColumn": {
                    "columnName": "Effective Date",
                    "recordSetter": {

                    }
                },
                "columnIndex": 4
            },
            {
                "csvColumn": {
                    "columnName": "Expiry Date",
                    "recordSetter": {

                    }
                },
                "columnIndex": 5
            },
            {
                "csvColumn": {
                    "columnName": "Service Mode",
                    "recordSetter": {

                    }
                },
                "columnIndex": 6
            },
            {
                "csvColumn": {
                    "columnName": "Commodity Name",
                    "recordSetter": {

                    }
                },
                "columnIndex": 7
            },
            {
                "csvColumn": {
                    "columnName": "Inclusive Surcharge",
                    "recordSetter": {

                    }
                },
                "columnIndex": 8
            },
            {
                "csvColumn": {
                    "columnName": "Charge",
                    "recordSetter": {

                    }
                },
                "columnIndex": 9
            },
            {
                "csvColumn": {
                    "columnName": "Rate Basis",
                    "recordSetter": {

                    }
                },
                "columnIndex": 10
            },
            {
                "csvColumn": {
                    "columnName": "CNTR_20DRY",
                    "recordSetter": {

                    }
                },
                "columnIndex": 11
            },
            {
                "csvColumn": {
                    "columnName": "CNTR_40DRY",
                    "recordSetter": {

                    }
                },
                "columnIndex": 13
            },
            {
                "csvColumn": {
                    "columnName": "CNTR_40HDRY",
                    "recordSetter": {

                    }
                },
                "columnIndex": 14
            },
            {
                "csvColumn": {
                    "columnName": "CNTR_45HDRY",
                    "recordSetter": {

                    }
                },
                "columnIndex": 15
            },
            {
                "csvColumn": {
                    "columnName": "Quote Number",
                    "recordSetter": {

                    }
                },
                "columnIndex": 16
            },
            {
                "csvColumn": {
                    "columnName": "Customer Name",
                    "recordSetter": {

                    }
                },
                "columnIndex": 17
            },
            {
                "csvColumn": {
                    "columnName": "Last Acceptance Date",
                    "recordSetter": {

                    }
                },
                "columnIndex": 18
            },
            {
                "csvColumn": {
                    "columnName": "Contract Number",
                    "recordSetter": {

                    }
                },
                "columnIndex": 19
            },
            {
                "csvColumn": {
                    "columnName": "Carrier",
                    "recordSetter": {

                    }
                },
                "columnIndex": 20
            }]
        }
        """
    }
}