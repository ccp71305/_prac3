package com.inttra.mercury.rates.api.infrastructure.application;

public interface RequestHandler<RequestT extends Request<ResponseT>, ResponseT> {
    ResponseT handle(RequestT request);
}
