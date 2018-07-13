[
  <#if roles?contains("3003")>
  {
    "itemName": "administration",
    "itemLabel": "Administration",
    "childItems": [
      {
        "itemName": "accounts",
        "itemLabel": "Accounts",
        "childItems": [
          {
            "itemName": "myAccount",
            "itemLabel": "My Account",
            "itemLinkUrl": "${environmentConfig.myAdminPortalURL}"
          },
          {
            "itemName": "myCompanyAccount",
            "itemLabel": "My Company's Account",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/profile"
          },
          {
            "itemName": "myCompanyUsers",
            "itemLabel": "Company Users",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/users/{ts}"
          },
          {
            "itemName": "childCompanies",
            "itemLabel": "Child Companies",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/childCompanies/{ts}"
          }
        ]
      },
      {
        "itemName": "connections",
        "itemLabel": "Connections",
        "childItems": [
          {
            "itemName": "customerConnections",
            "itemLabel": "Customer Connections",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/customerConnections/{ts}"
          },
          {
            "itemName": "connectionRequests",
            "itemLabel": "Connection Requests",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/connectionRequests/{ts}"
          },
          {
            "itemName": "connectionRules",
            "itemLabel": "Connection Rules",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/connectionRules/{ts}"
          },
          {
            "itemName": "carrierConnections",
            "itemLabel": "Carrier Connections",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/carrierConnections/{ts}"
          },
          {
            "itemName": "newCarrierConnections",
            "itemLabel": "New Carrier Connections",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/carrierConnFromDashBoard?searchType=newCarrierConnection&hashValues=/adminAccount/companyAccount/carrierConnections/{ts}"
          },
          {
            "itemName": "partnerConnections",
            "itemLabel": "Partner Connections",
            "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/partnerConnections/{ts}"
          }
        ]
      },
      {
        "itemName": "search",
        "itemLabel": "Search",
        "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/search/companies/{ts}"
      },
      {
        "itemName": "tools",
        "itemLabel": "Tools",
        "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/tools"
      }
    ]
  },</#if>
  {
    "itemName": "profile",
    "itemLabel": "${(userName)!}",
    "childItems": [
      {
        "itemName": "companyName",
        "itemLabel": "${(companyName)!}",
        "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/companyAccount/profile"
      },
      {
        "itemName": "companyLocation",
        "itemLabel": "${(companyLocation)!}"
      },
      {
        "itemName": "inttraCompanyId",
        "itemLabel": "INTTRA ID: ${(inttraCompanyId)!}"
      },
      {
        "itemName": "myAccount",
        "itemLabel": "My Account",
        "itemLinkUrl": "${environmentConfig.myAccountPortalURL}"
      },
      {
        "itemName": "changePassword",
        "itemLabel": "Change Password",
        "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/admin/adminView#/adminAccount/myAccount/changePassword"
      },
      {
        "itemName": "logout",
        "itemLabel": "Logout",
        "itemLinkUrl": "${environmentConfig.shipmentPortalURL}/portal/login?logout=true"
      }
    ]
  },
  {
    "itemName": "support",
    "itemLabel": "Support",
    "childItems": [
      {
        "itemName": "liveChat",
        "itemLabel": "LiveChat",
        "itemLinkUrl": "http://inttra.force.com/liveagent"
      },
      {
        "itemName": "customerService",
        "itemLabel": "Customer Service Center",
        "itemLinkUrl": "https://na8.salesforce.com/home/home.jsp"
      }
    ]
  }
]