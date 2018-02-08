package com.inttra.mercury.cfast.updatetrigger.handler;

import com.amazonaws.services.dynamodbv2.document.Item;
import com.inttra.mercury.cfast.updatetrigger.handler.model.ContractItemAttribute;
import com.inttra.mercury.cfast.updatetrigger.handler.model.CustomerReference;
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
import org.mockito.stubbing.Answer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ContractRecordHandlerTest {

    @Mock
    private CustomerReferenceRepository referenceRepositoryMock;

    @Captor
    private ArgumentCaptor<Collection<CustomerReference>> referencesCaptor;
    @Captor
    private ArgumentCaptor<CustomerReference> referenceCaptor;

    @InjectMocks
    private ContractRecordHandler testInstance;

    @Before
    public void setUp() {
        given(referenceRepositoryMock.findByCustomerContract(any(), any())).willAnswer((Answer<List<CustomerReference>>) invocationOnMock -> {
            String contractKey = (String) invocationOnMock.getArguments()[0];
            String customerKey = (String) invocationOnMock.getArguments()[1];
            CustomerReference customerReference = new CustomerReference();
            customerReference.setContractId(contractKey);
            customerReference.setCustomerId(customerKey);
            return singletonList(customerReference);
        });
    }

    @Test
    public void shouldRemoveReferencesWhenContractUpdatedWithCommitmentsRemoval() {
        //given
        final String contract1 = "contract1";
        final String someCustomerKey1 = "someCustomerKey1";

        Item oldItem = createPreBasketContractItem(contract1,
                someCustomerKey1, "someCustomerKey2", "someCustomerKey3");
        Item newItem = createPreBasketContractItem(contract1,
                "someCustomerKey2", "someCustomerKey3");

        ModifiedItem modifiedItem = new ModifiedItem(oldItem, newItem);

        //when
        testInstance.onModified(modifiedItem);

        //then
        verify(referenceRepositoryMock).deleteAll(referencesCaptor.capture());

        assertThat(referencesCaptor.getValue()).hasSize(1);
        CustomerReference reference = referencesCaptor.getValue().iterator().next();
        assertThat(reference.getContractId()).isEqualTo(contract1);
        assertThat(reference.getCustomerId()).isEqualTo(someCustomerKey1);
    }

    @Test
    public void shouldCreateReferencesWhenContractUpdatedWithCommitmentsAddition() {
        //given
        final String contract1 = "contract1";
        final String someCustomerKey2 = "someCustomerKey2";

        Item oldItem = createPreBasketContractItem(contract1,
                "someCustomerKey1", "someCustomerKey1");
        Item newItem = createPreBasketContractItem(contract1,
                "someCustomerKey1", someCustomerKey2, someCustomerKey2);

        ModifiedItem modifiedItem = new ModifiedItem(oldItem, newItem);

        //when
        testInstance.onModified(modifiedItem);

        //then
        verify(referenceRepositoryMock).saveAll(referencesCaptor.capture());

        assertThat(referencesCaptor.getValue()).hasSize(1);
        CustomerReference reference = referencesCaptor.getValue().iterator().next();
        assertThat(reference.getContractId()).isEqualTo(contract1);
        assertThat(reference.getCustomerId()).isEqualTo(someCustomerKey2);
    }

    @Test
    public void shouldNotChangeReferencesWhenContractUpdatedWithSameCommitments() {
        //given
        final String contract1 = "contract1";
        final String someCustomerKey1 = "someCustomerKey1";

        Item oldItem = createPreBasketContractItem(contract1, someCustomerKey1, someCustomerKey1);
        Item newItem = createPreBasketContractItem(contract1, someCustomerKey1, someCustomerKey1, someCustomerKey1);

        ModifiedItem modifiedItem = new ModifiedItem(oldItem, newItem);

        //when
        testInstance.onModified(modifiedItem);

        //then
        verify(referenceRepositoryMock).saveAll(referencesCaptor.capture());
        verify(referenceRepositoryMock).deleteAll(referencesCaptor.capture());

        assertThat(referencesCaptor.getAllValues().get(0)).isEmpty();
        assertThat(referencesCaptor.getAllValues().get(1)).isEmpty();
    }

    @Test
    public void shouldCreateReferencesOnContractCreation() {
        //given
        final String contract1 = "contract1";
        final String someCustomerKey1 = "someCustomerKey1";
        final String someCustomerKey2 = "someCustomerKey2";

        Item contractItem = createContractItem(contract1, someCustomerKey1, someCustomerKey2, someCustomerKey1);

        //when
        testInstance.onCreate(contractItem);

        //then
        verify(referenceRepositoryMock).saveAll(referencesCaptor.capture());

        List<CustomerReference> references = new ArrayList<>(referencesCaptor.getValue());
        assertThat(references).hasSize(2);
        assertThat(references)
                .anyMatch(ref -> ref.getContractId().equals(contract1) && ref.getCustomerId().equals(someCustomerKey1));
        assertThat(references)
                .anyMatch(ref -> ref.getContractId().equals(contract1) && ref.getCustomerId().equals(someCustomerKey2));
    }

    @Test
    public void shouldCreateReferencesOnPreBasketContractCreation() {
        //given
        final String contract1 = "contract1";
        final String someCustomerKey1 = "someCustomerKey1";
        final String someCustomerKey2 = "someCustomerKey2";

        Item contractItem = createPreBasketContractItem(contract1, someCustomerKey1, someCustomerKey2, someCustomerKey1);

        //when
        testInstance.onCreate(contractItem);

        //then
        verify(referenceRepositoryMock).saveAll(referencesCaptor.capture());

        List<CustomerReference> references = new ArrayList<>(referencesCaptor.getValue());
        assertThat(references).hasSize(2);
        assertThat(references)
                .anyMatch(ref -> ref.getContractId().equals(contract1) && ref.getCustomerId().equals(someCustomerKey1));
        assertThat(references)
                .anyMatch(ref -> ref.getContractId().equals(contract1) && ref.getCustomerId().equals(someCustomerKey2));
    }

    @Test
    public void shouldDeleteReferencesOnContractRemoval() {
        //given
        final String contract1 = "contract1";
        final String someCustomerKey = "someCustomerKey";

        CustomerReference customerReference1 = new CustomerReference();
        CustomerReference customerReference2 = new CustomerReference();

        given(referenceRepositoryMock.findByContractId(contract1))
                .willReturn(asList(customerReference1, customerReference2));

        Item item = createPreBasketContractItem(contract1, someCustomerKey);

        //when
        testInstance.onRemove(item);

        //then
        verify(referenceRepositoryMock).deleteAll(referencesCaptor.capture());

        assertThat(referencesCaptor.getValue()).hasSize(2);
    }

    @Test
    public void shouldSilentlyProcessContractsWithoutCommitments() {
        //given
        final String contract1 = "contract1";

        Item contractItem = createPreBasketContractItem(contract1);

        //when
        testInstance.onCreate(contractItem);

        //then
        verify(referenceRepositoryMock).saveAll(referencesCaptor.capture());

        assertThat(referencesCaptor.getValue()).isEmpty();
    }

    @Test
    public void shouldGracefullyProcessContractsWithNullCustomerKeys() {
        //given
        final String contract1 = "contract1";
        final String someCustomerKey = "someCustomerKey";

        Item contractItem = createPreBasketContractItem(contract1, null, someCustomerKey);

        //when
        testInstance.onCreate(contractItem);

        //then
        verify(referenceRepositoryMock).saveAll(referencesCaptor.capture());

        List<CustomerReference> savedRefs = new ArrayList<>(referencesCaptor.getValue());
        assertThat(savedRefs).hasSize(1);
        assertThat(savedRefs.get(0).getContractId()).isEqualTo(contract1);
        assertThat(savedRefs.get(0).getCustomerId()).isEqualTo(someCustomerKey);
    }

    private Map<String, Object> createCommitmentAttributes(String customerKey) {
        return singletonMap(ContractItemAttribute.CUSTOMERS, singletonList(singletonMap(ContractItemAttribute.CUSTOMER_KEY, customerKey)));
    }

    private Item createContractItem(String contractKey, String... commitmentCustomerKey) {
        List<Map<String, Object>> commitments = Arrays.stream(commitmentCustomerKey)
                .map(this::createCommitmentAttributes).collect(Collectors.toList());

        return new Item()
                .withString(ContractItemAttribute.CONTRACT_KEY, contractKey)
                .withString("someRandomAttribute", UUID.randomUUID().toString())
                .withList(ContractItemAttribute.COMMITMENTS, commitments);
    }

    private Map<String, Object> createPreBasketCommitmentAttributes(String customerKey) {
        return singletonMap(ContractItemAttribute.OLD_CUSTOMER_KEY, customerKey);
    }

    private Item createPreBasketContractItem(String contractKey, String... commitmentCustomerKey) {
        List<Map<String, Object>> commitments = Arrays.stream(commitmentCustomerKey)
                .map(this::createPreBasketCommitmentAttributes).collect(Collectors.toList());

        return new Item()
                .withString(ContractItemAttribute.CONTRACT_KEY, contractKey)
                .withString("someRandomAttribute", UUID.randomUUID().toString())
                .withList(ContractItemAttribute.COMMITMENTS, commitments);
    }
}