UPDATE Network.StatusEventCode
SET description = 'Estimated to Arrive at Transshipment Port'
WHERE eventCode = 'Z6'
  and description = 'Estimated to Arrive (En Route)';