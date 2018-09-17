  - itemName: plan
    itemLabel: Plan
    childItems:
      - itemName: oceanSchedules
        itemLabel: Ocean Schedules
        childItems:
          - itemName: scheduleSearch
            itemLabel: Search
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/schedules
<#if !migratedModules?contains("Booking") || companyFunction?contains("INTTRA") || companyFunction?contains("Carrier_VO") || companyFunction?contains("Carrier_NVO")>
  - itemName: booking
    itemLabel: Book
    childItems: 
      - itemName: bookingsub
        itemLabel: Booking
        childItems:
    <#if !(companyFunction?contains("Carrier_VO")) && !(companyFunction?contains("Carrier_NVO"))>
          - itemName: bookingCreateNew
            itemLabel: Create New
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/bkact/bkCreate#/bkCreate/{ts}
          - itemName: bookFromSchedule
            itemLabel: Book From Schedule
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/schedules
          - itemName: bookings
            itemLabel: My Bookings
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/bkact/bkWorkspace#/workspace/{ts}
          - itemName: bookingTemplates
            itemLabel: Templates
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/bkact/bkWorkspaceMenuClick?selectedPaneFromMenu=templates&hashParams=/workspace/{ts}
    </#if>
          - itemName: bookingSearch
            itemLabel: Search
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/bkact/bkSearch#/bkSearch/{ts}
    <#if companyFunction?contains("INTTRA") || companyFunction?contains("Carrier_VO") || companyFunction?contains("Carrier_NVO")>
      - itemName: bookingsub
        itemLabel: Booking (New)
        childItems:
        <#if roles?contains("BOOKING_RAC")>
          - itemName: bookingCreateNew
            itemLabel: Create New
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/#!/create
        </#if>
          - itemName: bookings
            itemLabel: My Bookings
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/#!/search
    </#if>
</#if>
<#if ((migratedModules?contains("Booking") && entitlements?contains("Booking")) && (!companyFunction?contains("INTTRA"))) && (!(companyFunction?contains("Carrier_VO") || companyFunction?contains("Carrier_NVO")))>
  - itemName: bookingNew
    itemLabel: Book
    childItems: 
      - itemName: bookingsub
        itemLabel: Booking
        childItems:
    <#if roles?contains("BOOKING_RAC")>
          - itemName: bookingCreateNew
            itemLabel: Create New
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/#!/create
    </#if>
          - itemName: bookings
            itemLabel: My Bookings
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/#!/search
</#if>
  - itemName: document
    itemLabel: Document
    childItems:
      - itemName: shippingInstructions
        itemLabel: Shipping Instructions
        childItems:
    <#if !(companyFunction?contains("Carrier_VO")) && !(companyFunction?contains("Carrier_NVO")) >
          - itemName: siCreateNew
            itemLabel: Create New
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/create#/create/{ts}
          - itemName: siShippingInstructions
            itemLabel: My Shipping Instructions
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/siWorkspaceMenuClick?selectedPaneFromMenu=mysi&hashParams=/workspace/{ts}
          - itemName: siTemplates
            itemLabel: Templates
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/siWorkspaceMenuClick?selectedPaneFromMenu=template&hashParams=/workspace/{ts}
          - itemName: siDrafts
            itemLabel: Drafts
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/siWorkspaceMenuClick?selectedPaneFromMenu=draft&hashParams=/workspace/{ts}
    </#if>
          - itemName: siSearch
            itemLabel: Search
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/searchSi#/search/{ts}
<#if roles?contains("3001") || roles?contains("3002") || roles?contains("3021") || roles?contains("3022") || roles?contains("3023") || roles?contains("3024") || roles?contains("3025") || roles?contains("3026") || roles?contains("3027") || roles?contains("3028")>
      - itemName: billOfLading
        itemLabel: Bill Of Lading
        childItems:
    <#if roles?contains("3026")>
          - itemName: blCreateNew
            itemLabel: Create New
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/blweb/create#/create/{ts}
    </#if>
          - itemName: blBillsOfLading
            itemLabel: My Bills Of Lading
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/blweb/workspace#/workspace/{ts}/myBL
    <#if roles?contains("3027")>
          - itemName: blSharedBillsOfLading
            itemLabel: BLs Shared with Me
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/blweb/workspace#/workspace/{ts}/sharedBL
    </#if>
          - itemName: blSearch
            itemLabel: Search
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/blweb/search#/search/{ts}
</#if>
<#if roles?contains("800151") || roles?contains("800153")>
      - itemName: eVgm
        itemLabel: eVGM
        childItems:
    <#if roles?contains("800151")>
          - itemName: evgmCreateNew
            itemLabel: Create New
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/evgm/create
          - itemName: evgmSpreadsheetUpload
            itemLabel: Spreadsheet Upload
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/evgm/createBulk
          - itemName: myEvgms
            itemLabel: My eVGMs
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/evgm/workSpace
    </#if>
    <#if roles?contains("800153") || roles?contains("800151")>
          - itemName: evgmSearch
            itemLabel: Search
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/evgm/search
    </#if>
</#if>
  - itemName: track
    itemLabel: Track
    childItems: 
      - itemName: containerTracking
        itemLabel: Container Tracking
        childItems: 
          - itemName: oneClickTracking
            itemLabel: One Click Tracking
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/track/trackView#/search/{ts}
          - itemName: advancedTracking
            itemLabel: Advanced Tracking
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/track/trackView#/advancedSearch/{ts}
<#if roles?contains("3020")>
  - itemName: analyze
    itemLabel: Analyze
    childItems: 
      - itemName: reports
        itemLabel: Reports
        childItems: 
          - itemName: analyzeCreateNew
            itemLabel: Create New
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/reports/workspace#/create
          - itemName: analyzeReports
            itemLabel: My Reports
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/reports/workspace#/workspace/myReports/{ts}
          - itemName: analyzeTemplates
            itemLabel: Templates
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/reports/workspace#/workspace/myTemplates/{ts}
</#if>
