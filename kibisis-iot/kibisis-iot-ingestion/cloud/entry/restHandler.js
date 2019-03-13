'use strict'

const thingRepository = require('../repository/thingRepository')
const dataRepository = require('../repository/dataRepository')

const ALLOW_ORIGIN_HEADER = {
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Credentials': true
};

module.exports.getThings = function(event, context, callback) {
  console.log("Event", event)

  return thingRepository
    .getThings()
    .then(results => {

      callback(null, response(200, results))
    })
}

module.exports.getThing = function(event, context, callback) {
  console.log("Event", event)

  return thingRepository
    .getThings(event.pathParameters.thingId)
    .then(results => {

      callback(null, response(200, results))
    })
}

module.exports.getThingData = function(event, context, callback) {
  console.log("Event", event)

  var days = null
  let queryStringParameters = event["queryStringParameters"]
  if (queryStringParameters){
    days = queryStringParameters['days']
  }

  return dataRepository
    .getThingData(event.pathParameters.thingId, days)
    .then(results => {

      callback(null, response(200, results))
    })
}

function response(statusCode, body = {}, cors = true) {

    let response = {
        statusCode,
        body: JSON.stringify(body)
    };

    if (cors) {
        response["headers"] = ALLOW_ORIGIN_HEADER
    }

    return response;
}
