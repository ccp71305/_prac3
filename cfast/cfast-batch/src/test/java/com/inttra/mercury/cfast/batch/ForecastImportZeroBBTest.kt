package com.inttra.mercury.cfast.batch

import com.amazonaws.services.dynamodbv2.model.ScanRequest
import com.inttra.atlantida.utils.TestUtil
import com.inttra.atlantida.utils.TestUtil.readFile
import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.contract.persistence.ContractDao
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.customer.persistence.CustomerDao
import com.inttra.mercury.cam.forecast.model.Forecast
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.util.Base64

class ForecastImportZeroBBTest {
    @get:Rule
    var rule = CfastBatchBBRule()

    private val initialFile = "new.json"
    private val updateToDeleteFile = "update-to-delete.json"
    private val fileName = "mram5167/forecast.json"
    private val fileNameBase64 = String(Base64.getEncoder().encode(fileName.toByteArray()))

    @Test
    fun `should remove existing forecast by  zero qty`() {
        setUpRefData()
        try {
            rule.embeddedS3Rule.s3Client.putObject("workspace-bucket", initialFile,
                    readFile("forecast-success-import-input.json", javaClass))
            rule.embeddedS3Rule.s3Client.putObject("workspace-bucket", updateToDeleteFile,
                    readFile("forecast-success-import-zero-input.json", javaClass))
            rule.embeddedSQSRule.sqsClient.sendMessage("queue/test_file_queue", createSqsMessage(initialFile, fileNameBase64, 1))

            val importedForecastsExpected = TestUtil.readFile("forecast-success-imported.json", javaClass).trimIndent()
            awaitUntilAsserted {
                val scanResult = rule.embeddedDynamoDBRule.dynamoDbClient.scan(ScanRequest()
                        .withTableName(rule.tablesPrefix + Forecast.TABLE_NAME))
                assertThat(scanResult.count).isGreaterThan(0)

                val forecastTableModel = rule.dynamoDbMapper.getTableModel(Forecast::class.java)
                scanResult.items
                        .map { forecastTableModel.unconvert(it) }
                        .sortedBy { it.uniqueId }
                        .toJson() shouldBe importedForecastsExpected
            }

            rule.embeddedSQSRule.sqsClient.sendMessage("queue/test_file_queue", createSqsMessage(updateToDeleteFile, fileNameBase64, 2))
            awaitUntilAsserted {
                val scanResult = rule.embeddedDynamoDBRule.dynamoDbClient.scan(ScanRequest()
                        .withTableName(rule.tablesPrefix + Forecast.TABLE_NAME))
                assertThat(scanResult.count).isEqualTo(0)
            }
        } finally {
            println("SNS LOG>>>" + rule.snsLogRule.getSnsLog())
        }
    }

    private fun createSqsMessage(fileKey: String, fileNameBase64: String, trackingNumber: Int): String {
        return """
                {
                    "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                    "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                    "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "bucket": "workspace-bucket",
                    "fileName": "$fileKey",
                    "component": "router",
                    "exitStatus": "success",
                    "timestamp": "2018-09-10 09:59:10.33",
                    "projections": {
                        "base64-pickup-filename": "$fileNameBase64",
                        "formatId": "128",
                        "mftId": "CA2000",
                        "s3EventCreationTime": "2018-09-10 09:59:08.94",
                        "dispatcherStartRunTime": "2018-09-10 09:59:09.07",
                        "contextCode": "publishCfast",
                        "integrationProfileId": "2",
                        "fileType": "CFast_Forecast",
                        "integrationProfileFormatId": "365",
                        "aw-uploads-company-id": "1000",
                        "aw-uploads-user-id": "10000",
                        "aw-uploads-tracking-id": "unique-upload-tracking-id-$trackingNumber",
                        "aw-uploads-firstname": "dev",
                        "aw-uploads-surname": "test",
                        "aw-uploads-loginname": "devtest@inttra.com"
                    }
                }
            """
    }

    private fun setUpRefData() {
        val customerDao = CustomerDao(rule.dynamoDbMapper)

        val customer1 = Customer()
        customer1.customerKey = "customerKey1"
        customer1.alias = "MY_CUSTOMER_1"
        customer1.globalManagingParticipantId = 119
        customer1.name = "ABC"
        customerDao.save(customer1)

        val customer2 = Customer()
        customer2.customerKey = "customerKey2"
        customer2.alias = "MY_CUSTOMER_2"
        customer2.globalManagingParticipantId = 119
        customer2.name = "ABC"
        customerDao.save(customer2)

        val contractDao = ContractDao(rule.dynamoDbMapper)
        val contract = Contract()
        contract.globalParticipantId = 119
        contract.contractNumber = "123456789111111"
        contract.effectiveFrom = LocalDate.of(2017, 10, 5)
        contract.effectiveUntil = LocalDate.of(2018, 10, 6)
        contract.carrierParticipantId = 124
        contract.uniqueId = contract.constructPrimaryKey()
        contractDao.save(contract)
    }
}
