package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.util.MessageSupport;

import java.awt.print.Book;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PartyValidations {
  private static final MessageSupport messages = new MessageSupport("PartyValidations");

  private BookingDao bookingDao;

  @Inject
  public PartyValidations(BookingDao bookingDao) {
    this.bookingDao = bookingDao;
  }

  public List<ValidationError> checkPartyRoleCount(Contract contract, ValidationContext context ) {
    List<ValidationError> errors = new ArrayList<ValidationError>();
    List<BRTransactionParty> parties = ((BookingRequestContract)contract).getPartyList();
    for (PartyRole partyRole : PartyRole.values()) {
      if (getPartyCount(parties, partyRole) > 1) {
        errors.add(
            new ValidationError(
                "PV-1",
                messages.resolveMessage(
                    "PV-1", MessageSupport.newELContext("input", partyRole, "context", context))));
      }
    }
    return errors;
  }

  private long getPartyCount(List<BRTransactionParty> parties, PartyRole partyRole) {
    return parties.stream().filter(p -> p.getPartyRole() == partyRole).toArray().length;
  }
}
