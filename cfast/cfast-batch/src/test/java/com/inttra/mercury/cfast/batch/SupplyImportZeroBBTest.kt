package com.inttra.mercury.cfast.batch

import com.amazonaws.services.dynamodbv2.model.ScanRequest
import com.inttra.atlantida.utils.TestUtil
import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.cam.contract.model.Commitment
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.contract.persistence.ContractDao
import com.inttra.mercury.cam.core.model.MqcType
import com.inttra.mercury.cam.supply.model.Supply
import org.assertj.core.api.Assertions
import org.junit.Rule
import org.junit.Test
import java.util.Base64

class SupplyImportZeroBBTest {
    @get:Rule
    var rule = CfastBatchBBRule()

    private val initialFile = "new.json"
    private val updateToDeleteFile = "update-to-delete.json"
    private val fileName = "mram5167/supply.json"
    private val fileNameBase64 = String(Base64.getEncoder().encode(fileName.toByteArray()))
    private val globalParticipantId = 119

    @Test
    fun `should remove existing supply by zero qty`() {
        try {
            //given
            setUpRefData()
            rule.embeddedS3Rule.s3Client.putObject("workspace-bucket", initialFile,
                    TestUtil.readFile("supply-success-import-input.json", javaClass))
            rule.embeddedS3Rule.s3Client.putObject("workspace-bucket", updateToDeleteFile,
                    TestUtil.readFile("supply-success-import-zero-input.json", javaClass))

            //when/then
            rule.embeddedSQSRule.sqsClient.sendMessage("queue/test_file_queue", createSqsMessage(initialFile, fileNameBase64, 1))
            val importedSuppliesExpected = TestUtil.readFile("supply-success-imported.json", javaClass).trimIndent()
            awaitUntilAsserted {
                val scanResult = rule.embeddedDynamoDBRule.dynamoDbClient.scan(ScanRequest()
                        .withTableName(rule.tablesPrefix + Supply.TABLE_NAME))
                Assertions.assertThat(scanResult.count).isGreaterThan(0)

                val supplyTableModel = rule.dynamoDbMapper.getTableModel(Supply::class.java)
                scanResult.items
                        .map { supplyTableModel.unconvert(it) }
                        .sortedBy { it.uniqueId }
                        .toJson() shouldBe importedSuppliesExpected
            }

            rule.embeddedSQSRule.sqsClient.sendMessage("queue/test_file_queue", createSqsMessage(updateToDeleteFile, fileNameBase64, 2))
            awaitUntilAsserted {
                val scanResult = rule.embeddedDynamoDBRule.dynamoDbClient.scan(ScanRequest()
                        .withTableName(rule.tablesPrefix + Supply.TABLE_NAME))
                Assertions.assertThat(scanResult.count).isEqualTo(0)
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
                    "fileType": "CFast_Supply",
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
        val contractDao = ContractDao(rule.dynamoDbMapper)

        val contractCMA = Contract.builder()
                .globalParticipantId(globalParticipantId)
                .carrierParticipantId(124)
                .contractNumber("123")
                .carrierName("")
                .comments("")
                .commitments(emptyList<Commitment>())
                .associationExists(false)
                .mqcType(MqcType.TERM)
                .build()
        contractCMA.uniqueId = contractCMA.constructPrimaryKey()
        contractDao.save(contractCMA)

        val contractMaersk = Contract.builder()
                .globalParticipantId(globalParticipantId)
                .carrierParticipantId(120)
                .contractNumber("43254546")
                .carrierName("")
                .comments("")
                .commitments(emptyList<Commitment>())
                .associationExists(false)
                .mqcType(MqcType.TERM)
                .build()
        contractMaersk.uniqueId = contractMaersk.constructPrimaryKey()
        contractDao.save(contractMaersk)
    }
}