package com.inttra.mercury.cfast.dashboards;

import com.amazonaws.services.dynamodbv2.model.DescribeStreamRequest;
import com.amazonaws.services.dynamodbv2.model.ListStreamsRequest;
import com.amazonaws.services.dynamodbv2.model.Stream;
import com.amazonaws.services.dynamodbv2.model.StreamStatus;
import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.resource.CarrierDashboardResource;
import com.inttra.mercury.cfast.dashboards.carrier.resource.HttpResponse;
import com.inttra.mercury.cfast.dashboards.carrier.resource.SocketUtils;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.MqcType;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.executeRequest;
import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.fromJson;
import static com.jayway.awaitility.Awaitility.await;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;

public class StreamingIntegrationTest extends TestFixture {

    @Rule
    public final ResourceTestRule resource = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(CarrierDashboardResource.class))
            .build();

    @Test
    public void shouldRunStreamReadersAfterTableReadersAreDone() {
        //given
        Contract contract1 = createContract(100);
        Contract contract2 = createContract(200);

        //when
        mapper.save(contract1);
        streamingStarter.start();

        //then: table scan should be complete if this condition was met
        await().timeout(20, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(1)));

        //when
        await().timeout(10, TimeUnit.SECONDS).until(() -> isStreamEnabled(Contract.TABLE_NAME));

        mapper.save(contract2);

        //then
        await().timeout(60, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(2)));
    }

    @Test
    public void shouldReceiveStreamsOfAddition() {
        //given
        Contract contract1 = createContract(100);

        //when
        streamingStarter.start();

        await().timeout(10, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(0)));

        mapper.save(contract1);

        //then: table scan should be complete if this condition was met
        await().timeout(60, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(1)));
    }

    @Test
    public void shouldReceiveStreamsOfUpdate() {
        //given
        Contract contract1 = createContract(100);

        //when
        mapper.save(contract1);
        streamingStarter.start();

        //then: table scan should be complete if this condition was met
        await().timeout(10, TimeUnit.SECONDS).until(() -> assertSummaries(list -> {
            assertThat(list).hasSize(1);
            assertThat(list.get(0).getTotalMqc()).isEqualTo(10);
        }));

        //when
        contract1.setContractLevelMqcs(100);
        contract1.setVersion(2);
        mapper.save(contract1);
        Contract load = mapper.load(contract1);
        assertThat(load.getContractLevelMqcs()).isEqualTo(100);
        assertThat(load.getVersion()).isEqualTo(2);

        //then
        await().timeout(60, TimeUnit.SECONDS).until(() -> assertSummaries(list -> {
            assertThat(list).hasSize(1);
            assertThat(list.get(0).getTotalMqc()).isEqualTo(100);
        }));
    }

    @Test
    public void shouldReceiveStreamsOfDeletion() {
        //given
        Contract contract1 = createContract(100);

        //when
        mapper.save(contract1);
        streamingStarter.start();

        //then: table scan should be complete if this condition was met
        await().timeout(10, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(1)));

        //when
        mapper.delete(contract1);

        //then
        await().timeout(60, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).isEmpty()));
    }

    private Boolean isStreamEnabled(String tableName) {
        List<Stream> streams = amazonDynamoDBLocal.amazonDynamoDBStreams()
                .listStreams(new ListStreamsRequest().withTableName(tableName))
                .getStreams();

        return streams.stream().map(Stream::getStreamArn)
                .allMatch(arn -> amazonDynamoDBLocal.amazonDynamoDBStreams()
                        .describeStream(new DescribeStreamRequest().withStreamArn(arn))
                        .getStreamDescription().getStreamStatus().equals(StreamStatus.ENABLED.toString()));
    }

    private void assertSummaries(Consumer<List<CarrierSummary>> assertingConsumer) {
        HttpResponse response = executeRequest(() -> resource.target("/carriers")
                .queryParam("tradeLane", "AF-AS").request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        List<CarrierSummary> actual = fromJson(response.getBody(), new TypeReference<List<CarrierSummary>>() {
        });
        assertingConsumer.accept(actual);
    }

    private Contract createContract(int carrierParticipantId) {
        Contract contract = new Contract();
        contract.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        contract.setEffectiveFrom(LocalDate.MIN);
        contract.setEffectiveUntil(LocalDate.MAX);
        contract.setContractNumber(UUID.randomUUID().toString());
        contract.setCommitments(emptyList());
        contract.setUniqueId(contract.constructPrimaryKey());
        contract.setCarrierParticipantId(carrierParticipantId);
        contract.setMqcType(MqcType.CONTRACT);
        contract.setContractLevelMqcs(10);
        contract.setVersion(1);
        return contract;
    }

}