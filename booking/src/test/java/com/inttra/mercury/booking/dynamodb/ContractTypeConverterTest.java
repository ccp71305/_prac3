package com.inttra.mercury.booking.dynamodb;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.util.GZip;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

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


	@Test
	public void testConvertAndUnconvertUncompressed() {
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		ContractTypeConverter converter = new ContractTypeConverter();
		String serialized = converter.convert(contract);
		Assert.assertTrue(serialized.startsWith(BookingRequestContract.class.getName() + ":"));
		Contract deserialized = converter.unconvert(serialized);
		Assert.assertEquals(deserialized, contract);
	}

	@Test
	public void testConvertAndUnconvertCompressed() {
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		ContractTypeConverter converter = new ContractTypeConverter();
		// Force compression by mocking a large string
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 400_000; i++) sb.append("x");
		contract.setReferences(List.of(BRReference.builder()
				.referenceType(BRReferenceType.ContractNumber)
				.referenceValue(sb.toString())
				.build()));
		String serialized = converter.convert(contract);
		Assert.assertTrue(serialized.contains("|" + BookingRequestContract.class.getName() + ":"));
		Contract deserialized = converter.unconvert(serialized);
		Assert.assertEquals(deserialized, contract);
	}

	@Test
	public void testUnconvertDeclineMessageReturnsDeclineReplace() {
		DeclineMessage decline = new DeclineMessage();
		ContractTypeConverter converter = new ContractTypeConverter();
		String json = converter.convert(decline);
		// Replace class name with DeclineMessage to trigger conversion
		String modified = json.replace(DeclineReplaceMessage.class.getName(), DeclineMessage.class.getName());
		Contract result = converter.unconvert(modified);
		Assert.assertTrue(result instanceof DeclineReplaceMessage);
	}

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testUnconvertInvalidClassThrows() {
		ContractTypeConverter converter = new ContractTypeConverter();
		converter.unconvert("invalid.Class:someData");
	}

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testUnconvertMalformedStringThrows() {
		ContractTypeConverter converter = new ContractTypeConverter();
		converter.unconvert("justonepart");
	}

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testUnconvertInvalidCompressedDataThrows() {
		ContractTypeConverter converter = new ContractTypeConverter();
		// Simulate invalid base64/compressed data
		String s = "100|" + BookingRequestContract.class.getName() + ":notbase64";
		converter.unconvert(s);
	}

	@Test
	public void testConvertHandlesNullFields() {
		BookingRequestContract contract = new BookingRequestContract();
		ContractTypeConverter converter = new ContractTypeConverter();
		String serialized = converter.convert(contract);
		Assert.assertNotNull(serialized);
		Contract deserialized = converter.unconvert(serialized);
		Assert.assertNotNull(deserialized);
	}

	@Test
	public void testUnconvertCompressedBranch() throws Exception {
		BookingRequestContract contract = new BookingRequestContract();
		contract.setBookingState(BookingState.REQUEST);
		String json = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(contract);
		byte[] compressed = GZip.compress(json.getBytes(StandardCharsets.UTF_8));
		String base64 = Base64.getEncoder().encodeToString(compressed);
		String s = json.getBytes(StandardCharsets.UTF_8).length + "|" + BookingRequestContract.class.getName() + ":" + base64;
		ContractTypeConverter converter = new ContractTypeConverter();
		Contract result = converter.unconvert(s);
		Assert.assertTrue(result instanceof BookingRequestContract);
	}

}
