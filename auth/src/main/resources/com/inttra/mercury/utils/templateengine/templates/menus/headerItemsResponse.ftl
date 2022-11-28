<#if (roles?contains("3034") || roles?contains("3035") || roles?contains("800101") || roles?contains("800102") || roles?contains("3001") || roles?contains("3002") || roles?contains("3003") || roles?contains("3004") || roles?contains("3006") || roles?contains("3007") || roles?contains("3008") || roles?contains("3009") || roles?contains("3010"))>
  - itemName: administration
    itemLabel: ${langBundle['header.label.admin']}
    childItems:
      - itemName: accounts
        itemLabel: ${langBundle['header.label.accounts']}
        childItems:
          - itemName: myCompanyAccount
            itemLabel: ${langBundle['header.label.myCompanysAccount']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/profile
          - itemName: myCompanyUsers
            itemLabel: ${langBundle['header.label.adminCompanysUsersLabel']}
            itemLinkUrl: ${environmentConfig.myAdminPortalURL}
          - itemName: childCompanies
            itemLabel: ${langBundle['header.label.adminChildCompaniesLabel']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/childCompanies/{ts}
      - itemName: connections
        itemLabel: ${langBundle['header.label.adminconnectionLabel']}
        childItems:
  <#if (companyFunction?contains("Carrier_VO") || companyFunction?contains("Carrier_NVO")) && !(inttraCompanyId?contains("1000"))>
    <#if (roles?contains("3034") || roles?contains("3001") || roles?contains("3006") || roles?contains("3008"))>
          - itemName: customerConnections
            itemLabel: ${langBundle['header.label.customerConnectionsLabel']}
      <#if carrierConnectionsV2Enabled>
            itemLinkUrl: ${environmentConfig.myAdminHarmonizedPortalURL}/customer-connections
      <#else>
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/customerConnections/{ts}
      </#if>
    </#if>
    <#if (roles?contains("3034") || roles?contains("3001") || roles?contains("3006"))>
          - itemName: connectionRequests
            itemLabel: ${langBundle['header.label.connectionRequestsLabel']}
      <#if carrierConnectionsV2Enabled>
            itemLinkUrl: ${environmentConfig.myAdminHarmonizedPortalURL}/customer-connections
      <#else>
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/connectionRequests/{ts}
      </#if>
    </#if>
    <#if (roles?contains("3002") || roles?contains("3006") || roles?contains("3008"))>
          - itemName: connectionRules
            itemLabel: ${langBundle['header.label.connectionRulesLabel']}
      <#if carrierConnectionsV2Enabled>
            itemLinkUrl: ${environmentConfig.myAdminHarmonizedPortalURL}/connection-rules
      <#else>
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/connectionRules/{ts}
      </#if>
    </#if>
  </#if>
  <#if (!companyFunction?contains("Carrier_VO") && !companyFunction?contains("Carrier_NVO"))>
          - itemName: carrierConnections
            itemLabel: ${langBundle['header.label.adminCarrierConnectionsLabel']}
    <#if carrierConnectionsV2Enabled>
            itemLinkUrl: ${environmentConfig.myAdminHarmonizedPortalURL}/connection-requests
    <#else>
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/carrierConnections/{ts}
    </#if>
          - itemName: newCarrierConnections
            itemLabel: ${langBundle['header.label.adminNewCarrierConnectionLabel']}
    <#if carrierConnectionsV2Enabled>
            itemLinkUrl: ${environmentConfig.myAdminHarmonizedPortalURL}/connection-requests/new
    <#else>
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/carrierConnFromDashBoard?searchType=newCarrierConnection&hashValues=/adminAccount/companyAccount/carrierConnections/{ts}
    </#if>
          - itemName: partnerConnections
            itemLabel: ${langBundle['header.label.partnerConnectionLabel']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/partnerConnections/{ts}
  </#if>
  <#if roles?contains("3008") || roles?contains("3006") || roles?contains("3007") || roles?contains("3010") || roles?contains("3003") || roles?contains("3000") || roles?contains("3002") || roles?contains("3001")>
      - itemName: search
        itemLabel: ${langBundle['header.label.search']}
        itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/search/companies/{ts}
      - itemName: tools
        itemLabel: ${langBundle['header.label.toolsLabel']}
        itemLinkUrl: ${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/tools
  </#if>
</#if>
  - itemName: support
    itemLabel: ${langBundle['header.label.support']}
    childItems:
      - itemName: liveChat
        itemLabel: ${langBundle['header.label.live.chat']}
        itemLinkUrl: https://e2open.secure.force.com/liveagent
      - itemName: customerService
        itemLabel: ${langBundle['header.label.customer.service.center']}
        itemLinkUrl: https://www.inttra.com/services/customer-service
  - itemName: profile<#if switchedContext>Switched</#if>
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
        itemLabel: ${langBundle['header.label.myAccount']}
        itemLinkUrl: ${environmentConfig.myAccountPortalURL}
      <#if showSwitchCompanyLink>
      - itemName: switchCompanyLink
        itemLabel: Switch Company
        itemLinkUrl: ${environmentConfig.myAccountPortalURL}?openSwitchCompanyModal=true&redirect_url=ORIGIN_BASE_64
      </#if>
      - itemName: logout
        itemLabel: ${langBundle['header.label.log.out']}
        itemLinkUrl: ${environmentConfig.authApiURL}/invalidate?redirect=true
