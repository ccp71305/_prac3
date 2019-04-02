package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.assertj.core.api.Assertions
import org.junit.Rule
import org.junit.Test

class MaerskIngestionWithMaerskSpecificErrorBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should report ingestion errors properly`() {
        //given
        val fileName = "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
        val csv = createCsv()
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, csv)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        awaitUntilAsserted {
            try {
                val log = s3Client.getObjectAsString(bbRule.fileStorageBucket, "rates/logs/ingestion/20180806/INTTRA_SAFM_E2E_FAK_293908213_1.csv.21.log")
                Assertions.assertThat(log).isEqualTo("""
                INFO [2018-08-06 10:15:30 000] - Message for processing: {
                    "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                    "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                    "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "bucket": "test-rates-workspace",
                    "fileName": "INTTRA_SAFM_E2E_FAK_293908213_1.csv",
                    "component": "router",
                    "exitStatus": "success",
                    "timestamp": "2018-09-10 09:59:10.33",
                    "projections": {
                        "pickupFileName": "INTTRA_SAFM_E2E_FAK_293908213_1.csv",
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
                INFO [2018-08-06 10:15:30 000] - File processing started: INTTRA_SAFM_E2E_FAK_293908213_1.csv
                INFO [2018-08-06 10:15:30 000] - Format detected: MAERSK_CSV
                DEBUG [2018-08-06 10:15:30 000] - File download: FileStorageItem(bucket=test-rates-workspace, path=INTTRA_SAFM_E2E_FAK_293908213_1.csv, originalFileName=INTTRA_SAFM_E2E_FAK_293908213_1.csv)
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA_SAFM_E2E_FAK_293908213_1.csv | INTTRA/SAFM | MAAGA > USNYC2 | 2019-03-01 to  | 4EG0=30.0 | reasons: [Could not parse as date: 32-Mar-2022, NAC is not supported for Maersk]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA_SAFM_E2E_FAK_293908213_1.csv | INTTRA/SAFM | MAAGA > USNYC2 | 2019-03-01 to  | 42G0=20.0 | reasons: [Could not parse as date: 32-Mar-2022, NAC is not supported for Maersk]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA_SAFM_E2E_FAK_293908213_1.csv | INTTRA/SAFM | MAAGA > USNYC2 | 2019-03-01 to  | 22G0=10.0 | reasons: [Could not parse as date: 32-Mar-2022, NAC is not supported for Maersk]
                INFO [2018-08-06 10:15:30 000] - File processing finished.
            """.trimIndent())
            } catch (ex: Exception) {
                Assertions.fail("S3 bucket log has not been created", ex)
            }
        }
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

    private fun createCsv(): String {
        return """Receipt;Load Port;Discharge Port;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharges;Charge;Rate Basis;Currency;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
                "MAAGA;;;USNYC2;01-MAR-2019;32-Mar-2022;CY/CY;NAC;DPA,OPA,SBF,BAF,EBS;BAS;PER_CONTAINER;USD;10;20;30;QT-MAEU-34056373-9;INTTRA;04-01-2019 00:00:00;293908213;SAFM"""".trimIndent()
    }
}