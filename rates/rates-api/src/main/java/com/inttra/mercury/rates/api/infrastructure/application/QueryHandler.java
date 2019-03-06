package com.inttra.mercury.rates.api.infrastructure.application;

public interface QueryHandler<RequestT extends Query<ResponseT>, ResponseT> extends RequestHandler<RequestT, ResponseT> {
}
