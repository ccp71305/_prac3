package com.inttra.mercury.cfast.updatetrigger.handler;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.inttra.mercury.cfast.updatetrigger.handler.model.CustomerReference;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ForecastItemAttribute;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ModifiedItem;
import com.inttra.mercury.cfast.updatetrigger.handler.repository.CustomerReferenceRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ForecastRecordHandlerTest {

    @Mock
    private CustomerReferenceRepository referenceRepositoryMock;

    @Captor
    private ArgumentCaptor<Collection<CustomerReference>> referencesCaptor;
    @Captor
    private ArgumentCaptor<CustomerReference> referenceCaptor;

    @InjectMocks
    private ForecastRecordHandler testInstance;

    @Before
    public void setUp() {

    }

    @Test
    public void shouldUpdateReferenceOnForecastUpdate() {
        //given
        String uuid = "uuid1";
        String forecast1 = "forecast1";
        String customer1 = "customer1";
        String customer2 = "customer2";

        CustomerReference customerReference = new CustomerReference(uuid, customer1, forecast1, null);

        given(referenceRepositoryMock.findByForecastId(forecast1)).willReturn(singletonList(customerReference));

        Item oldItem = createForecastItem(forecast1, customer1);
        Item newItem = createForecastItem(forecast1, customer2);

        ModifiedItem modifiedItem = new ModifiedItem(oldItem, newItem);

        //when
        testInstance.onModified(modifiedItem);

        //then
        verify(referenceRepositoryMock).saveAll(referencesCaptor.capture());

        List<CustomerReference> actualReferences = new ArrayList<>(referencesCaptor.getValue());
        assertThat(actualReferences).hasSize(1);
        assertThat(actualReferences.get(0).getUniqueId()).isEqualTo(uuid);
        assertThat(actualReferences.get(0).getForecastId()).isEqualTo(forecast1);
        assertThat(actualReferences.get(0).getCustomerId()).isEqualTo(customer2);
    }

    @Test
    public void shouldNotUpdateReferenceIfCustomerInForecastNotChanged() {
        //given
        String forecast1 = "forecast1";
        String customer1 = "customer1";

        Item oldItem = createForecastItem(forecast1, customer1);
        Item newItem = createForecastItem(forecast1, customer1);

        ModifiedItem modifiedItem = new ModifiedItem(oldItem, newItem);

        //when
        testInstance.onModified(modifiedItem);

        //then
        verify(referenceRepositoryMock, never()).saveAll(any());
    }

    @Test
    public void shouldCreateReferenceOnForecastCreation() {
        //given
        String forecast1 = "forecast1";
        String customer1 = "customer1";

        Item forecastItem = createForecastItem(forecast1, customer1);

        //when
        testInstance.onCreate(forecastItem);

        //then
        verify(referenceRepositoryMock).save(referenceCaptor.capture());

        CustomerReference actualReference = referenceCaptor.getValue();
        assertThat(actualReference.getForecastId()).isEqualTo(forecast1);
        assertThat(actualReference.getCustomerId()).isEqualTo(customer1);
    }

    @Test
    public void shouldDeleteReferenceOnForecastRemoval() {
        //given
        String uuid = "uuid1";
        String forecast1 = "forecast1";
        String customer1 = "customer1";

        CustomerReference customerReference = new CustomerReference(uuid, customer1, forecast1, null);

        given(referenceRepositoryMock.findByForecastId(forecast1)).willReturn(singletonList(customerReference));

        Item forecastItem = createForecastItem(forecast1, customer1);

        //when
        testInstance.onRemove(forecastItem);

        //then
        verify(referenceRepositoryMock).deleteAll(referencesCaptor.capture());

        List<CustomerReference> references = new ArrayList<>(referencesCaptor.getValue());
        assertThat(references).hasSize(1);
        assertThat(references.get(0).getUniqueId()).isEqualTo(uuid);
    }

    @Test
    public void shouldGracefullyProcessForecastWithNullCustomerKey() {
        //given
        Item forecastItem = createForecastItem("forecast1", null);

        //when
        testInstance.onCreate(forecastItem);

        //then
        verify(referenceRepositoryMock, never()).save(any());
    }

    @Test
    public void shouldGracefullyProcessOtherTypesOfRecords() {
        //given
        Item allocationItem = new Item()
                .withString("uuid", "someuuid")
                .withString("someRandomAttribute", "blank");

        //when
        testInstance.onCreate(allocationItem);

        //then
        verify(referenceRepositoryMock, never()).save(any());
    }

    private Item createForecastItem(String forecastKey, String customerKey) {
        return new Item()
                .withString(ForecastItemAttribute.FORECAST_KEY, forecastKey)
                .withString("someRandomAttribute", UUID.randomUUID().toString())
                .withMap(ForecastItemAttribute.DETAILS, singletonMap(ForecastItemAttribute.CUSTOMER_KEY, customerKey));
    }
}