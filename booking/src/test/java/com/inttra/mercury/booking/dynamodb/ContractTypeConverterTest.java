package com.inttra.mercury.booking.dynamodb;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;

import org.testng.Assert;
import org.testng.annotations.Test;

public class ContractTypeConverterTest {

	@Test
	public void testHandleBookingRequestContract() {
		verify(new BookingRequestContract());
	}
	
	@Test
	public void testHandleBookingConfirmContract() {
		verify(new ConfirmPendingMessage());
	}
	
	private void verify(Contract initial) {
		
		ContractTypeConverter converter = new ContractTypeConverter();
		
		String serialized = converter.convert(initial);
		
		Assert.assertNotNull(serialized);
		Assert.assertTrue(serialized.startsWith(initial.getClass().getName()));
		
		Contract deserialized = converter.unconvert(serialized);
		
		Assert.assertNotNull(deserialized);
		Assert.assertEquals(deserialized.getClass(), initial.getClass());
		Assert.assertEquals(deserialized, initial);
		
	}

    @Test
    public void testLoadSplit() throws Exception {
        ConfirmPendingMessage splitConfirm = TestSupport.getJsonResource("split.json", ConfirmPendingMessage.class);
        Assert.assertNotNull(splitConfirm);
        Assert.assertTrue(splitConfirm.isSplit());
    }
    
    @Test
    public void testConfirmPendingWithOriginalCarrierReferenceNumberProperty() throws Exception {
    	// deform the json of a confirm message to contain the obsolete
    	// originalCarrierReferenceNumber property and ensure that it still deserializes
    	// properly
        String json = TestSupport.getResourceAsString("confirm.json");
        json = json.replaceFirst("\"CONFIRM\"", "\"CONFIRM\",\"originalCarrierReferenceNumber\":\"XXX\"");
        
		ContractTypeConverter converter = new ContractTypeConverter();

		ConfirmPendingMessage confirm = (ConfirmPendingMessage)converter.unconvert(ConfirmPendingMessage.class.getName() + ":" + json);
		
		Assert.assertNotNull(confirm);
    }

	@Test
	public void testDeclineConversionToDeclineReplace() throws Exception {

		try {

			String json = TestSupport.getResourceAsString("decline.json");
			ContractTypeConverter converter = new ContractTypeConverter();

			DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage) converter.unconvert(DeclineMessage.class.getName() + ":" + json);

			Assert.assertNotNull(declineReplaceMessage);
		} catch (ClassCastException e) {
			Assert.assertTrue(false);
		}
	}

	@Test
	public void testDeserializeRequestWithOldStateEnum() throws Exception {
		String s = TestSupport.getResourceAsString("request_old_state_enum.json");
		BookingRequestContract request = (BookingRequestContract)new ContractTypeConverter().unconvert(s);
		Assert.assertNotNull(request);
		Assert.assertEquals(request.getBookingState(), BookingState.REQUEST);
	}
	
	@Test
	public void testDeserializeAmendWithOldStateEnum() throws Exception {
		String s = TestSupport.getResourceAsString("amend_old_state_enum.json");
		BookingRequestContract amend = (BookingRequestContract)new ContractTypeConverter().unconvert(s);
		Assert.assertNotNull(amend);
		Assert.assertEquals(amend.getBookingState(), BookingState.AMEND);
	}

}
