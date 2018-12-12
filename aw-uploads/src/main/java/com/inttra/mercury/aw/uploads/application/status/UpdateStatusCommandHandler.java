package com.inttra.mercury.aw.uploads.application.status;

import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.reactor.CommandHandler;

@Singleton
public final class UpdateStatusCommandHandler implements CommandHandler<UpdateStatusCommand> {
    @Override
    public void handle(UpdateStatusCommand command) {
    }
}
