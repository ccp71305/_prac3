package com.inttra.mercury.cam.supply.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.allocation.persistence.AllocationEnricher;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class SupplyDaoTest {
    @ClassRule
    public static final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    public static final int GLOBAL_PARTICIPANT_ID = 1;
    public static final YearAndWeek YEAR_AND_WEEK = YearAndWeek.valueOf(201735);

    private DynamoDBMapper mapper = new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());
    private DynamoDBTableMapper<Supply, String, ?> tableMapper = mapper.newTableMapper(Supply.class);

    private AllocationDao allocationDao = mock(AllocationDao.class);

    private SupplyDao supplyDao = new SupplyDao(mapper,
            new SupplyHeaderKeyFactory(),
            new SupplyHeaderMapper(),
            new AllocationEnricher(allocationDao));

    @Before
    public void setUp() throws Exception {
        createTable();
    }

    @Test
    public void shouldSaveSupply() {
        //given
        Supply supply = createSupply();

        //when
        supplyDao.save(supply);

        //then
        assertThat(supply.getUniqueId()).isNotNull();
        Supply supplyFromDb = tableMapper.load(supply.getUniqueId());
        assertThat(supplyFromDb).isEqualTo(supply);
    }

    @Test
    public void shouldRetrieveSupply() {
        //given
        Supply supply1 = createSupply();
        Supply supply2 = createSupply();
        tableMapper.save(supply1);
        tableMapper.save(supply2);

        //when
        List<Supply> supplies = supplyDao.findSupplies(GLOBAL_PARTICIPANT_ID, YEAR_AND_WEEK, YEAR_AND_WEEK);

        // then
        assertThat(supplies).contains(supply1, supply2);
    }

    @Test
    public void shouldDeleteSupplies() {
        Supply supply1 = createSupply();

        tableMapper.save(supply1);

        supplyDao.delete(supply1.getUniqueId());

        Supply s = tableMapper.load(supply1.getUniqueId());

        assertThat(s).isNull();
    }

    private Supply createSupply() {
        Supply supply = new Supply();
        supply.setUniqueId(new RandomIdFactory().get());
        SupplyDetails details = new SupplyDetails();
        details.setCarrierParticipantId(119);
        details.setContractId("New Contract Id|from|to");
        details.setServiceId(221);
        details.setSupplyBy(SupplyBy.SERVICE);
        details.setTradeLane("Asia-To-Europe");
        supply.setDetails(details);
        supply.setTeuQuantity(10);
        supply.setRateType(RateType.FAK);
        supply.setYearAndWeek(YEAR_AND_WEEK.toInt());
        supply.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        Audit audit = new Audit();
        audit.setLastModifiedBy("Admin");
        audit.setCreatedBy("Admin");
        audit.setCreatedDateUtc(LocalDateTime.now().minus(1, ChronoUnit.DAYS));
        audit.setLastModifiedDateUtc(LocalDateTime.now());
        supply.setAudit(audit);
        return supply;
    }

    private void createTable() {
        tableMapper.createTableIfNotExists(new ProvisionedThroughput(3L, 3L));
    }
}
