package com.inttra.mercury.cfast.batch

import org.junit.Rule
import org.junit.Test

class ForecastImportBBTest {
    @get:Rule
    var rule = CfastBatchBBRule()

    @Test
    fun `receive message from appian way`() {
        rule.embeddedSQSRule.sqsClient.sendMessage("queue/test_file_queue", """
            {
                "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                "bucket": "workspace-bucket",
                "fileName": "/Cfast_Forecast/20180914/customers/mram5167/file.json",
                "component": "router",
                "exitStatus": "success",
                "timestamp": "2018-09-10 09:59:10.33",
                "projections": {
                    "pickupFileName": "/Cfast_Forecast/20180914/customers/mram5167/file.json",
                    "formatId": "128",
                    "mftId": "CA2000",
                    "s3EventCreationTime": "2018-09-10 09:59:08.94",
                    "dispatcherStartRunTime": "2018-09-10 09:59:09.07",
                    "contextCode": "publishCfast",
                    "integrationProfileId": "2",
                    "fileType": "Cfast_Forecast",
                    "integrationProfileFormatId": "365"
                }
            }
        """)
        // TODO: put s3 file and check parsing
    }
}
