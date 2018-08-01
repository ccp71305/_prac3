<#if (roles?contains("3034") || roles?contains("3035") || roles?contains("800101") || roles?contains("800102") || roles?contains("3001") || roles?contains("3002") || roles?contains("3003") || roles?contains("3004") || roles?contains("3006") || roles?contains("3007") || roles?contains("3008") || roles?contains("3009") || roles?contains("3010"))>
  - itemName: administration
    itemLabel: Administration
    childItems:
      - itemName: accounts
        itemLabel: Accounts
        childItems:
          - itemName: myCompanyAccount
            itemLabel: My Company's Account
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/profile
          - itemName: myCompanyUsers
            itemLabel: Company Users
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/users/{ts}
          - itemName: childCompanies
            itemLabel: Child Companies
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/childCompanies/{ts}
      - itemName: connections
        itemLabel: Connections
        childItems:
  <#if (companyFunction?contains("Carrier_VO") || companyFunction?contains("Carrier_NVO")) && !(inttraCompanyId?contains("1000"))>
    <#if (roles?contains("3034") || roles?contains("3001") || roles?contains("3006"))>
          - itemName: customerConnections
            itemLabel: Customer Connections
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/customerConnections/{ts}
    </#if>
    <#if (roles?contains("3034") || roles?contains("3001") || roles?contains("3006"))>
          - itemName: connectionRequests
            itemLabel: Connection Requests
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/connectionRequests/{ts}
    </#if>
    <#if (roles?contains("3002") || roles?contains("3006") || roles?contains("3008"))>
          - itemName: connectionRules
            itemLabel: Connection Rules
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/connectionRules/{ts}
    </#if>
  </#if>
  <#if (!companyFunction?contains("Carrier_VO") && !companyFunction?contains("Carrier_NVO"))>
          - itemName: carrierConnections
            itemLabel: Carrier Connections
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/carrierConnections/{ts}
          - itemName: newCarrierConnections
            itemLabel: New Carrier Connections
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/carrierConnFromDashBoard?searchType=newCarrierConnection&hashValues=/adminAccount/companyAccount/carrierConnections/{ts}
          - itemName: partnerConnections
            itemLabel: Partner Connections
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/partnerConnections/{ts}
  </#if>
  <#if roles?contains("3008") || roles?contains("3006") || roles?contains("3007") || roles?contains("3010") || roles?contains("3003") || roles?contains("3000") || roles?contains("3002") || roles?contains("3001")>
      - itemName: search
        itemLabel: Search
        itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/search/companies/{ts}
      - itemName: tools
        itemLabel: Tools
        itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/tools
  </#if>
</#if>
  - itemName: profile
    itemLabel: ${(userName)!}
    childItems: 
      - itemName: companyName
        itemLabel: ${(companyName)!}
        itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/profile
      - itemName: companyLocation
        itemLabel: ${(companyLocation)!}
      - itemName: inttraCompanyId
        itemLabel: INTTRA ID ${(inttraCompanyId)!}
      - itemName: myAccount
        itemLabel: My Account
        itemLinkUrl: ${environmentConfig.myAccountPortalURL}
      - itemName: logout
        itemLabel: Logout
        itemLinkUrl: ${environmentConfig.shipmentPortalURL}/portal/login?logout=true
  - itemName: support
    itemLabel: Support
    childItems: 
      - itemName: liveChat
        itemLabel: LiveChat
        itemLinkUrl: http://inttra.force.com/liveagent
      - itemName: customerService
        itemLabel: Customer Service Center
        itemLinkUrl: https://na8.salesforce.com/home/home.jsp
