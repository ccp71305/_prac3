package com.inttra.mercury.message.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.message.model.Format;

public class FormatDao {

    private ITransact<Format> transact = null;

    @Inject
    public FormatDao(ITransact<Format> transact) {
        this.transact = transact;
    }

    public Format getFormatById(int id) {
        final Format format = Format.builder().id(id).build();
        return transact.select(format);
    }
}
