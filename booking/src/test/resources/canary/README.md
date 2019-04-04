A note on the files in this folder.

The test JsonSchemaTest is designed to detect changes made to the booking model. Specifically, changes in which old data can not be deserialized into new code.

To do this is will generate a schema for the booking classes and diff this against older schema versions. If a changes is detected the test will fail. Analyzing whether or not the change is compatible is beyond the scope of the test and requires human intervention.

If the test fails do the following:

1. Create a new directory under `booking/src/test/resources/canary` with the current date (e.g. `src/test/resource/canary/20190404`)

2. Run the the class `com.inttra.mercury.booking.model.JsonSchemaTest`. This will emit a JSON schema to standard out. Capture this output and save as a file named `schema.json` in the directory created in step #1.

3. From the latest previous version, copy the files `Request.json`, `Cancel.json`, `Confirm.json`, `Decline.json` to the directory created in step #1. For example, if the last version is 20181126, use the files in `booking/src/test/resources/canary/20181126`

4. Update the JsonSchemaTest.java file, adding your new date to the `ALL_VERSIONS` array and setting the `CURRENT_VERSION` to match.

5. The test should now pass. If it continues to fail, incompatible changes have been made and objects produced by earlier versions of the software will not deserialize into the current code model.
