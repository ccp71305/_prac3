# Rates Project

The purpose of the project to ingest rates (location to location transportation charge)
and provides API for searching the rates.

## Development Conventions
 - Branch name convention: jira number _ description, like: `TRIOB-51_RatesReadme`. It helps jira to track branches and reconcile them to issues.


 - Pull Request title should begin with jira number in title like `TRIOB-78` and contain meaningful release note.
 The PR should be assigned to Project `rates` and may have a label. The purpose it to generate release notes from merged PRs.

 - No wildcard imports. Please make sure you IDE configured properly:
 for Intellij Idea go to `Settings -> Editor -> Code Style -> Java -> Imports` and check `Use single imports`,
  increase wildcard imports count to big number.
  
 ![idea settings](rates-api/readme-assets/idea-import-settings.png)
 
## Thank you!
 