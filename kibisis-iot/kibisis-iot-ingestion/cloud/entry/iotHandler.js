'use strict'

const thingRepository = require('../repository/thingRepository');

module.exports.handler = function(event, context, callback) {
  console.log("Event", event)

  return thingRepository.updateThing(event)
    .then(() => {
      callback(null, "Processed")
    })
}

