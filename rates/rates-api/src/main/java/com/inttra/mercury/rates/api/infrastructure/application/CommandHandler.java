package com.inttra.mercury.rates.api.infrastructure.application;

public interface CommandHandler<RequestT extends Command<ResponseT>, ResponseT> extends RequestHandler<RequestT, ResponseT> {
}
