package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.TestUtil
import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.fromJson
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.assertj.core.api.Assertions
import org.junit.Rule
import org.junit.Test

class IngestionEventsBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should generate correct events for maersk rates ingestion`() {
        //given
        val fileName = "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
        val csv = maerskCsvWithTwoCorrectRatesAndOneFaultyRate()
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, csv)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        val eventsLogExpected = TestUtil.readFile("success-event-log.json", javaClass)
                .fromJson(List::class.java).size
        awaitUntilAsserted {
            Assertions.assertThat(bbRule.snsLogRule.getSnsLog().fromJson(List::class.java).size)
                    .isEqualTo(eventsLogExpected)
        }
    }

    @Test
    fun `should generate correct events for evergreen rates ingestion`() {

    }

    @Test
    fun `should generate correct events for evergreen addons ingestion`() {

    }

    private fun createNotification(bucket: String, fileName: String): String {
        return """
            {
                "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                "bucket": "$bucket",
                "fileName": "$fileName",
                "component": "router",
                "exitStatus": "success",
                "timestamp": "2018-09-10 09:59:10.33",
                "projections": {
                    "pickupFileName": "$fileName",
                    "formatId": "128",
                    "mftId": "CA2000",
                    "s3EventCreationTime": "2018-09-10 09:59:08.94",
                    "dispatcherStartRunTime": "2018-09-10 09:59:09.07",
                    "contextCode": "publishRate",
                    "integrationProfileId": "2",
                    "fileType": "Rates_v1",
                    "integrationProfileFormatId": "365"
                }
            }
        """.trimIndent()
    }

    private fun maerskCsvWithTwoCorrectRatesAndOneFaultyRate(): String {
        return """Receipt;Load Port;Discharge Port;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharges;Charge;Rate Basis;Currency;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_20REEF   NOR;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
                "MAAGA;;;BEANR;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;USD;;;2200;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;BEANR;01-Sep-2018;31-Sep-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;USD;;;2200;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;BEANR;01-Oct-2018;31-Oct-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;USD;;;2200;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"""".trimIndent()
    }
}