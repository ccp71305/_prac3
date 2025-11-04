package com.inttra.mercury.rewards.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.rewards.persistence.RewardsDao;
import com.inttra.mercury.rewards.persistence.model.EnrollmentDetail;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.inttra.mercury.rewards.persistence.model.RewardTier;
import com.inttra.mercury.rewards.persistence.model.RewardType;
import com.inttra.mercury.rewards.persistence.model.UploadRequest;
import com.inttra.mercury.rewards.persistence.model.UploadResponse;
import com.inttra.mercury.validator.EmailValidator;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * RewardsServiceTest - Integration test for RewardsService.
 * Extends NetworkParticipantIntegrationTestBase for shared database instance
 * optimization.
 */
public class RewardsServiceTest extends NetworkParticipantIntegrationTestBase {

    @Mock
    private static RewardsDao rewardsDao;
    private static RewardsService rewardsService;
    private static EmailValidator emailValidator;
    private static SecurityContext securityContext = mock(SecurityContext.class);
    private static EnrollmentDetail enrollmentDetail;
    private static Reward reward;
    private static NetworkParticipantDao npDao;

    @BeforeClass
    public static void setUp() throws Exception {
        npDao = getInstance(NetworkParticipantDao.class);
        NetworkParticipant networkParticipant = npDao.addNetworkParticipant(buildNetworkParticipant(1234));
        rewardsDao = getInstance(RewardsDao.class);
        TestDataMapper testDataMapper = getInstance(TestDataMapper.class);
        reward = Reward.builder().companyId("1234").companyName("Test Company").currentTier(RewardTier.Silver)
                .recordType(RewardType.InttraCompany).segmentType("Level 2").earnedRewards(1000)
                .currentTier(RewardTier.Silver).nextTier(RewardTier.Gold.name())
                .earnedRewards(20).maxGTARegistrationCount(2).build();
        testDataMapper.setupRewards(reward, "testuser");
        emailValidator = new EmailValidator();
        rewardsService = new RewardsService(rewardsDao, emailValidator);
        given(securityContext.getUserPrincipal()).willReturn(User.builder().companyId(1000).build());
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234")
                .emailAddress("test2@test.com").firstName("FN").lastName("LN").build();
        RewardEnrollment rewardEnrollment = rewardsService
                .addGTAEnrollmentForCompany((InttraPrincipal) securityContext.getUserPrincipal(), enrollmentRequest);
        enrollmentDetail = EnrollmentDetail.builder().enrolledEmailAddress("test@test.com").enrollmentId(5).build();
        networkParticipant = npDao.addNetworkParticipant(buildNetworkParticipant(456));
        Reward rewardAdditional = Reward.builder().companyId("456").companyName("Test Company")
                .currentTier(RewardTier.Silver)
                .recordType(RewardType.InttraCompany).segmentType("Level 1").earnedRewards(1000)
                .currentTier(RewardTier.Silver).nextTier(RewardTier.Gold.name())
                .earnedRewards(20).maxGTARegistrationCount(2).build();
        testDataMapper.setupRewards(rewardAdditional, "testuser");
    }

    @Test
    public void getRewardsByCompany() throws Exception {
        Reward rewardRec = rewardsService.getRewardsForCompany("1234");
        assertNotEquals(null, rewardRec);
        assertEquals("Test Company", rewardRec.getCompanyName());
    }

    @Test
    public void getRewardsByCompanyNullScenario() throws Exception {
        Reward rewardRec = rewardsService.getRewardsForCompany("5678");
        assertEquals(null, rewardRec);
    }

    @Test(expected = NotFoundException.class)
    public void getGTAEnrollmentForCompanyNoRewards() throws Exception {
        RewardEnrollment rewardEnrollment = rewardsService.getGTAEnrollmentForCompany("5678");
    }

    @Test
    public void getGTAEnrollmentForCompany() throws Exception {
        RewardEnrollment rewardEnrollment = rewardsService.getGTAEnrollmentForCompany("1234");
        assertEquals(reward.getMaxGTARegistrationCount(),
                rewardEnrollment.getGtaTrainingEnrollment().getMaxRegistrationCount());
        assertNotNull(
                rewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails().get(0).getEnrolledEmailAddress());
    }

    @Test(expected = WebApplicationException.class)
    public void addGTAEnrollmentForCompanyMaxCount() throws Exception {
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("456")
                .emailAddress("test1@test.com").build();
        RewardEnrollment rewardEnrollment = rewardsService
                .addGTAEnrollmentForCompany((InttraPrincipal) securityContext.getUserPrincipal(), enrollmentRequest);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addGTAEnrollmentForCompanyInvalidEmail() throws Exception {
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234")
                .emailAddress("test1test.com").build();
        RewardEnrollment rewardEnrollment = rewardsService
                .addGTAEnrollmentForCompany((InttraPrincipal) securityContext.getUserPrincipal(), enrollmentRequest);
    }

    @Test(expected = WebApplicationException.class)
    public void addGTAEnrollmentForCompanyDuplicateEmail() throws Exception {
        EnrollmentDetail enrolledEmailAddresses = rewardsDao.getGTAEnrollments("1234", RewardType.InttraCompany.name())
                .get(0);
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("1234")
                .emailAddress(enrolledEmailAddresses.getEnrolledEmailAddress()).build();
        RewardEnrollment rewardEnrollment = rewardsService
                .addGTAEnrollmentForCompany((InttraPrincipal) securityContext.getUserPrincipal(), enrollmentRequest);
    }

    @Test
    public void addGTAEnrollmentForCompany() throws Exception {
        GTAEnrollmentRequest enrollmentRequest = GTAEnrollmentRequest.builder().inttraCompanyId("456")
                .emailAddress("test1@test.com").firstName("FirstName").lastName("LastName").build();
        RewardEnrollment rewardEnrollment = rewardsService
                .addGTAEnrollmentForCompany((InttraPrincipal) securityContext.getUserPrincipal(), enrollmentRequest);
        assertEquals("test1@test.com",
                rewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails().get(0).getEnrolledEmailAddress());
        assertEquals("FirstName",
                rewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails().get(0).getFirstName());
        assertEquals("LastName",
                rewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails().get(0).getLastName());
    }

    @Test
    public void updateGTAEnrollment() throws Exception {
        enrollmentDetail = rewardsDao.getGTAEnrollments("1234", RewardType.InttraCompany.name()).get(0);
        enrollmentDetail.setEnrolledEmailAddress("updated@test.com");
        enrollmentDetail.setFirstName("First Name");
        enrollmentDetail.setLastName("Last Name");
        RewardEnrollment rewardEnrollment = rewardsService
                .updateGTAEnrollment((InttraPrincipal) securityContext.getUserPrincipal(), "1234", enrollmentDetail);
        assertEquals("updated@test.com",
                rewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails().get(0).getEnrolledEmailAddress());
        assertEquals("First Name",
                rewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails().get(0).getFirstName());
        assertEquals("Last Name",
                rewardEnrollment.getGtaTrainingEnrollment().getEnrollmentDetails().get(0).getLastName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateGTAInvalidEnrollment() throws Exception {
        EnrollmentDetail enrollmentDetailUpdated = EnrollmentDetail.builder().enrolledEmailAddress("test112@test.com")
                .enrollmentId(500).build();
        RewardEnrollment rewardEnrollment = rewardsService.updateGTAEnrollment(
                (InttraPrincipal) securityContext.getUserPrincipal(), "1234", enrollmentDetailUpdated);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateGTAInvalidEnrollmentInvalidEmail() throws Exception {
        EnrollmentDetail enrollmentDetailUpdated = EnrollmentDetail.builder()
                .enrolledEmailAddress("test112@antichef.net").enrollmentId(5).build();
        RewardEnrollment rewardEnrollment = rewardsService.updateGTAEnrollment(
                (InttraPrincipal) securityContext.getUserPrincipal(), "1234", enrollmentDetailUpdated);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateGTAInvalidEnrollmentEmailAlreadyPresent() throws Exception {
        EnrollmentDetail enrollmentDetailUpdated = EnrollmentDetail.builder().enrolledEmailAddress("test@test.com")
                .enrollmentId(6).build();
        RewardEnrollment rewardEnrollment = rewardsService.updateGTAEnrollment(
                (InttraPrincipal) securityContext.getUserPrincipal(), "1234", enrollmentDetailUpdated);
    }

    @Test
    public void loadRewardsInvalidFile() throws Exception {
        UploadRequest uploadRequest = UploadRequest.builder().batchNumber(1).rewardType(RewardType.InttraCompany)
                .rewards(Arrays
                        .asList("1234|RS Logistics|'Level 1|1-99|2021-06-01 00:00:00.000000|Silver|86|14|Gold|ABC"))
                .build();
        UploadResponse uploadResponse = rewardsService.loadRewards((InttraPrincipal) securityContext.getUserPrincipal(),
                uploadRequest);
        assertEquals(false, uploadResponse.isSuccess());
        assertEquals("Invalid number of fields in the input", uploadResponse.getError());
    }

    @Test
    public void loadRewardsInvalidInput() throws Exception {
        UploadRequest uploadRequest = UploadRequest.builder().batchNumber(1).rewardType(RewardType.InttraCompany)
                .rewards(Arrays.asList("1234|RS Logistics|'Level 1|1-99|20-06-01 00:00:00.000000|Silver|86|14|Gold"))
                .build();
        UploadResponse uploadResponse = rewardsService.loadRewards((InttraPrincipal) securityContext.getUserPrincipal(),
                uploadRequest);
        assertEquals(false, uploadResponse.isSuccess());
        assertEquals("Invalid input data", uploadResponse.getError());
    }

    @Test
    public void loadRewards() throws Exception {
        NetworkParticipant networkParticipant = npDao.addNetworkParticipant(buildNetworkParticipant(789));
        UploadRequest uploadRequest = UploadRequest.builder().batchNumber(1).rewardType(RewardType.InttraCompany)
                .rewards(Arrays.asList("789|RSL|Level 1|1-99|2021-06-01 00:00:00.000000|Silver|86|14|Gold",
                        "5678|ABC Logistics|Level 2|1-99|2021-06-01 00:00:00.000000|Silver|86|14|Gold"))
                .build();
        UploadResponse uploadResponse = rewardsService.loadRewards((InttraPrincipal) securityContext.getUserPrincipal(),
                uploadRequest);
        assertEquals(true, uploadResponse.isSuccess());
        assertEquals(null, uploadResponse.getError());
        assertEquals(1, uploadResponse.getBatchNumber());
        assertEquals(RewardType.InttraCompany, uploadResponse.getRecordType());
        assertEquals(2, uploadResponse.getNumberOfRecordsProcessed());
        Reward companyReward = rewardsService.getRewardsForCompany("789");
        assertEquals("Level 1", companyReward.getSegmentType());
        assertEquals("RSL", companyReward.getCompanyName());
    }

    @Test
    public void loadRewardsWithFileInputBatch() throws Exception {
        List<List<String>> rewardsList = getResourceAsString(
                "networkparticipant/rewards/inttra_rewards_program_inttra_id.txt");

        UploadRequest uploadRequest = UploadRequest.builder().batchNumber(1).rewardType(RewardType.InttraCompany)
                .rewards(rewardsList.get(0)).build();
        UploadResponse uploadResponse = rewardsService.loadRewards((InttraPrincipal) securityContext.getUserPrincipal(),
                uploadRequest);
        assertEquals(true, uploadResponse.isSuccess());
        assertEquals(null, uploadResponse.getError());
        assertEquals(1, uploadResponse.getBatchNumber());
        assertEquals(RewardType.InttraCompany, uploadResponse.getRecordType());
        assertEquals(5, uploadResponse.getNumberOfRecordsProcessed());

        uploadRequest = UploadRequest.builder().batchNumber(1).rewardType(RewardType.InttraCompany)
                .rewards(rewardsList.get(1)).build();
        uploadResponse = rewardsService.loadRewards((InttraPrincipal) securityContext.getUserPrincipal(),
                uploadRequest);

        assertEquals(true, uploadResponse.isSuccess());
        assertEquals(null, uploadResponse.getError());
        assertEquals(1, uploadResponse.getBatchNumber());
        assertEquals(RewardType.InttraCompany, uploadResponse.getRecordType());
        assertEquals(5, uploadResponse.getNumberOfRecordsProcessed());
    }

    @Test
    public void loadRewardsWithErrorBatch() throws Exception {
        List<List<String>> rewardsList = getResourceAsString(
                "networkparticipant/rewards/inttra_rewards_program_inttra_id_error.txt");

        UploadRequest uploadRequest = UploadRequest.builder().batchNumber(1).rewardType(RewardType.InttraCompany)
                .rewards(rewardsList.get(0)).build();
        UploadResponse uploadResponse = rewardsService.loadRewards((InttraPrincipal) securityContext.getUserPrincipal(),
                uploadRequest);
        assertEquals(true, uploadResponse.isSuccess());
        assertEquals(null, uploadResponse.getError());
        assertEquals(1, uploadResponse.getBatchNumber());
        assertEquals(RewardType.InttraCompany, uploadResponse.getRecordType());
        assertEquals(5, uploadResponse.getNumberOfRecordsProcessed());

        uploadRequest = UploadRequest.builder().batchNumber(2).rewardType(RewardType.InttraCompany)
                .rewards(rewardsList.get(1)).build();
        uploadResponse = rewardsService.loadRewards((InttraPrincipal) securityContext.getUserPrincipal(),
                uploadRequest);

        assertEquals(false, uploadResponse.isSuccess());
        assertEquals("Invalid input data", uploadResponse.getError());
        assertEquals(2, uploadResponse.getBatchNumber());
        assertEquals(RewardType.InttraCompany, uploadResponse.getRecordType());
        assertEquals(0, uploadResponse.getNumberOfRecordsProcessed());
    }

    public interface TestDataMapper {
        @Insert({
                "INSERT INTO Rewards (companyId, companyName, recordType,segmentType,currentTier,earnedRewards,nextTier,lastCalculatedDate,markForDelete,createdDate,createdBy,lastModifiedDate,lastModifiedBy) "
                        +
                        "VALUES (#{reward.companyId}, #{reward.companyName}, #{reward.recordType}, #{reward.segmentType},#{reward.currentTier},#{reward.earnedRewards},#{reward.nextTier},CURRENT_TIMESTAMP,0,CURRENT_TIMESTAMP,#{user},CURRENT_TIMESTAMP,#{user})" })
        void setupRewards(@Param("reward") Reward reward, @Param("user") String user);
    }

    protected static NetworkParticipant buildNetworkParticipant(int inttraCompanyId) {
        Address address = Address.builder().city("Parsippany").subdivision("New Jersey").country("United States")
                .build();

        List<Address> addresses = new ArrayList<>();
        addresses.add(address);

        Contact contact = Contact.builder().firstName("firstName").surname("surName").emailAddress("a@b.com")
                .department("Shipping")
                .fax("+1 111 111 1111").primaryPhone("+1 111 111 1111").mobilePhone("+1 111 111 1111")
                .preferredLanguage("English")
                .lastModifiedBy("Admin").build();

        ParticipantModule participantModule = ParticipantModule.builder().module("Booking").migrated(1).build();
        List<ParticipantModule> participantModules = Arrays.asList(participantModule);

        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier1 = new Identifier<>();
        networkParticipantIdentifierTypeIdentifier1.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        networkParticipantIdentifierTypeIdentifier1.setLastModifiedBy("Admin");
        networkParticipantIdentifierTypeIdentifier1.setValue("123456");
        networkParticipantIdentifierTypeIdentifier1.setEffectiveFromUtc(Date.from(Instant.now()));
        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier2 = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier2.setType(NetworkParticipantIdentifierType.scacCode);
        networkParticipantIdentifierTypeIdentifier2.setLastModifiedBy("Admin");
        networkParticipantIdentifierTypeIdentifier2.setValue("789012");
        networkParticipantIdentifierTypeIdentifier2.setEffectiveFromUtc(Date.from(Instant.now()));
        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier3 = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier3.setType(NetworkParticipantIdentifierType.carrierId);
        networkParticipantIdentifierTypeIdentifier3.setLastModifiedBy("Admin");
        networkParticipantIdentifierTypeIdentifier3.setValue("Fred");
        networkParticipantIdentifierTypeIdentifier3.setEffectiveFromUtc(Date.from(Instant.now()));
        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier4 = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier4.setType(NetworkParticipantIdentifierType.externalCompanyId);
        networkParticipantIdentifierTypeIdentifier4.setLastModifiedBy("Admin");
        networkParticipantIdentifierTypeIdentifier4.setValue("001");
        networkParticipantIdentifierTypeIdentifier4.setEffectiveFromUtc(Date.from(Instant.now()));

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(networkParticipantIdentifierTypeIdentifier1);
        identifiers.add(networkParticipantIdentifierTypeIdentifier2);
        identifiers.add(networkParticipantIdentifierTypeIdentifier3);
        identifiers.add(networkParticipantIdentifierTypeIdentifier4);

        NetworkFunction networkFunction = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO)
                .build();
        List<NetworkFunction> networkFunctions = new ArrayList<>();
        networkFunctions.add(networkFunction);

        NetworkParticipant np = new NetworkParticipant();
        np.setName("name" + inttraCompanyId);
        np.setAddress(addresses);
        np.setContact(contact);
        np.setIdentifier(identifiers);
        np.setNetworkFunction(networkFunctions);
        np.setModuleStatus(participantModules);
        np.setStatus("Active");
        np.setRegistered(true);
        np.setInttraCompanyId(inttraCompanyId);
        return np;
    }

    public static final List<List<String>> getResourceAsString(String resource) throws IOException {
        InputStream inputStream = RewardsServiceTest.class.getClassLoader().getResourceAsStream(resource);
        BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
        br.readLine();
        List<String> lines = br.lines().collect(Collectors.toList());
        return splitEqually(lines);
    }

    private static List<List<String>> splitEqually(List<String> listToSplit) {
        List<List<String>> partitions = new ArrayList<>();
        for (int i = 0; i < listToSplit.size(); i += 5) {
            partitions.add(listToSplit.subList(i, Math.min(i + 5, listToSplit.size())));
        }
        return partitions;
    }
}
