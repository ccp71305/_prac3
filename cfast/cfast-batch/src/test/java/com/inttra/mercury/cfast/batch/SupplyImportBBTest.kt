package com.inttra.mercury.cfast.batch

import com.amazonaws.services.dynamodbv2.model.ScanRequest
import com.inttra.atlantida.utils.TestUtil
import com.inttra.atlantida.utils.TestUtil.readFile
import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.fromJson
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.cam.contract.model.Commitment
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.contract.persistence.ContractDao
import com.inttra.mercury.cam.core.model.MqcType
import com.inttra.mercury.cam.supply.model.Supply
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import java.util.Base64

class SupplyImportBBTest {
    @get:Rule
    var rule = CfastBatchBBRule()

    val GLOBAL_PARTICIPANT_ID = 119

    @Test
    fun `should import from template successfully`() {
        val fileName = "mram5167/supply.json"
        val fileNameBase64 = String(Base64.getEncoder().encode(fileName.toByteArray()))
        rule.embeddedS3Rule.s3Client.putObject("workspace-bucket", "/Cfast_Supply/20180914/customers/mram5167/file.json",
                readFile("supply-success-import-input.json", javaClass))
        rule.embeddedSQSRule.sqsClient.sendMessage("queue/test_file_queue", """
            {
                "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                "bucket": "workspace-bucket",
                "fileName": "/Cfast_Supply/20180914/customers/mram5167/file.json",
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
                    "aw-uploads-tracking-id": "unique-upload-tracking-id-87897",
                    "aw-uploads-firstname": "dev",
                    "aw-uploads-surname": "test",
                    "aw-uploads-loginname": "devtest@inttra.com"
                }
            }
        """)
        setUpRefData()

        val importedSuppliesExpected = TestUtil.readFile("supply-success-imported.json", javaClass).trimIndent()
        awaitUntilAsserted {
            val scanResult = rule.embeddedDynamoDBRule.dynamoDbClient.scan(ScanRequest()
                    .withTableName(rule.tablesPrefix + Supply.TABLE_NAME))
            assertThat(scanResult.count).isGreaterThan(0)

            val supplyTableModel = rule.dynamoDbMapper.getTableModel(Supply::class.java)
            scanResult.items
                    .map { supplyTableModel.unconvert(it) }
                    .sortedBy { it.uniqueId }
                    .toJson() shouldBe importedSuppliesExpected
        }

        //events
        val eventsLogExpected = TestUtil.readFile("supply-success-event-log.json", javaClass)
                .fromJson(List::class.java).size
        awaitUntilAsserted {
            val snsLog = rule.snsLogRule.getSnsLog()
            println("SNS LOG>>>" + snsLog)
            assertThat(snsLog.fromJson(List::class.java).size)
                    .isEqualTo(eventsLogExpected)
        }
    }

    private fun setUpRefData() {
        val contractDao = ContractDao(rule.dynamoDbMapper)

        val contractCMA = Contract.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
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
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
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
