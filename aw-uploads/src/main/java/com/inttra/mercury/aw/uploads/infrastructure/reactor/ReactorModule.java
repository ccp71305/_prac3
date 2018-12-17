package com.inttra.mercury.aw.uploads.infrastructure.reactor;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.aw.uploads.application.status.UpdateStatusCommand;
import com.inttra.mercury.aw.uploads.application.status.UpdateStatusCommandHandler;

public final class ReactorModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(new TypeLiteral<ReactorQueue<UpdateStatusCommand>>() {
        }).to(new TypeLiteral<UniqueBlockingQueue<UpdateStatusCommand>>() {
        }).in(Singleton.class);
        bind(new TypeLiteral<CommandHandler<UpdateStatusCommand>>() {
        }).to(UpdateStatusCommandHandler.class).in(Singleton.class);
    }
}
