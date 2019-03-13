'use strict';

const ALLOW_ORIGIN_HEADER = {
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Credentials': true
};

function Response(statusCode, body = {}, cors = false, customHeaders = null) {

    let response = {
        statusCode,
        body: JSON.stringify(body)
    };

    if (cors) {
        response["headers"] = ALLOW_ORIGIN_HEADER
    }

    if (customHeaders) {
        let headers = response["headers"];
        headers = {
            ...headers,
            ...customHeaders
        };
        response["headers"] = headers;
    }
    console.log(response);
    return response;
}

function Error(statusCode, error, description, cors = false) {
    console.log(error, (error instanceof Error), error.toString());

    let errorMessage = "";
    let errorName = "Error";
    let errorStack = "";

    if (error.hasOwnProperty("message")) {
        errorMessage = error.message;
    }
    if (error.hasOwnProperty("name")) {
        errorName = error.name;
    }
    if (error.hasOwnProperty("stack")) {
        errorStack = error.stack;
    }

    let response = {
        statusCode,
        body: JSON.stringify({
            errorMessage: description,
            _error: {
                message: errorMessage,
                name: errorName,
                stack: errorStack
            }
        })
    };

    if (cors) {
        response["headers"] = ALLOW_ORIGIN_HEADER
    }

    console.log("Error:", response);
    return response;
}

const Responder = {
    Response,
    Error
};

export {Responder}
