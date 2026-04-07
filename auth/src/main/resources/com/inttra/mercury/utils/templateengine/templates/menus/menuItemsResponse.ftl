  - itemName: plan
    itemLabel: ${langBundle['header.label.plan']}
    childItems:
      - itemName: oceanSchedules
        itemLabel: ${langBundle['header.label.ocean.schedules']}
        childItems:
          - itemName: scheduleSearch
            itemLabel: ${langBundle['header.label.search']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/schedules
<#-- CargoSphere Rates link: show only if ratesLinkEnabled is true and ratesUrl is configured -->
<#if ratesLinkEnabled?? && ratesLinkEnabled>
      - itemName: rates
        itemLabel: ${langBundle['header.label.ocean.schedules.rates']}
        childItems:
          - itemName: ratesSearch
            itemLabel: ${langBundle['header.label.search']}
            itemLinkUrl: ${environmentConfig.ratesUrl}
</#if>
<#if !migratedModules?contains("Booking") || companyFunction?contains("INTTRA") || companyFunction?contains("Carrier_VO") || companyFunction?contains("Carrier_NVO")>
  - itemName: booking
    itemLabel: ${langBundle['header.label.book']}
    childItems:
    <#if !(companyFunction?contains("Carrier_VO")) && !(companyFunction?contains("Carrier_NVO"))>
      - itemName: bookingsub
        itemLabel: ${langBundle['header.label.booking']}
        childItems:
          - itemName: bookingCreateNew
            itemLabel: ${langBundle['header.label.new']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/bkact/bkCreate#/bkCreate/{ts}
          - itemName: bookFromSchedule
            itemLabel: ${langBundle['header.label.booking.os']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/schedules
          - itemName: bookingTemplates
            itemLabel: ${langBundle['header.label.templates']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/bkact/bkWorkspaceMenuClick?selectedPaneFromMenu=templates&hashParams=/workspace/{ts}
          - itemName: bookings
            itemLabel: ${langBundle['header.label.workspace']}
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/search
    </#if>
    <#if companyFunction?contains("INTTRA") || companyFunction?contains("Carrier_VO") || companyFunction?contains("Carrier_NVO")>
      - itemName: bookingnewsub
        itemLabel: ${langBundle['header.label.booking']}<#if companyFunction?contains("INTTRA")> (New)</#if>
        childItems:
        <#if roles?contains("BOOKING_RAC")>
          - itemName: bookingCreateNew
            itemLabel: ${langBundle['header.label.new']}
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/create
          - itemName: newTemplates
            itemLabel: ${langBundle['header.label.templates']}
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/templates
          - itemName: oldTemplates
            itemLabel: ${langBundle['header.label.templates.archived']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/bkact/bkWorkspaceMenuClick?selectedPaneFromMenu=templates&hashParams=/workspace/{ts}
        </#if>
          - itemName: bookings
            itemLabel: ${langBundle['header.label.workspace']}
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/search
    </#if>
</#if>
<#if ((migratedModules?contains("Booking") && entitlements?contains("Booking")) && (!companyFunction?contains("INTTRA"))) && (!(companyFunction?contains("Carrier_VO") || companyFunction?contains("Carrier_NVO")))>
  - itemName: booking
    itemLabel: ${langBundle['header.label.book']}
    childItems: 
      - itemName: bookingnewsub
        itemLabel: ${langBundle['header.label.booking']}
        childItems:
    <#if roles?contains("BOOKING_RAC")>
          - itemName: bookingCreateNew
            itemLabel: ${langBundle['header.label.new']}
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/create
          - itemName: newTemplates
            itemLabel: ${langBundle['header.label.templates']}
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/templates
          - itemName: oldTemplates
            itemLabel: ${langBundle['header.label.templates.archived']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/bkact/bkWorkspaceMenuClick?selectedPaneFromMenu=templates&hashParams=/workspace/{ts}
    </#if>
          - itemName: bookings
            itemLabel: ${langBundle['header.label.workspace']}
            itemLinkUrl: ${environmentConfig.bookingPortalURL}/search
</#if>
  - itemName: document
    itemLabel: ${langBundle['header.label.ship']}
    childItems:
      - itemName: shippingInstructions
        itemLabel: ${langBundle['header.label.shipping.instructions']}
        childItems:
    <#if !(companyFunction?contains("Carrier_VO")) && !(companyFunction?contains("Carrier_NVO")) >
          - itemName: siCreateNew
            itemLabel: ${langBundle['header.label.new']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/create#/create/{ts}
          - itemName: siShippingInstructions
            itemLabel: ${langBundle['header.label.workspace.shipping']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/siWorkspaceMenuClick?selectedPaneFromMenu=mysi&hashParams=/workspace/{ts}
          - itemName: siTemplates
            itemLabel: ${langBundle['header.label.templates']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/siWorkspaceMenuClick?selectedPaneFromMenu=template&hashParams=/workspace/{ts}
          - itemName: siDrafts
            itemLabel: ${langBundle['header.label.ship.drafts']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/siWorkspaceMenuClick?selectedPaneFromMenu=draft&hashParams=/workspace/{ts}
    </#if>
          - itemName: siSearch
            itemLabel: ${langBundle['header.label.search']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/siact/searchSi#/search/{ts}
<#if roles?contains("3001") || roles?contains("3002") || roles?contains("3021") || roles?contains("3022") || roles?contains("3023") || roles?contains("3024") || roles?contains("3025") || roles?contains("3026") || roles?contains("3027") || roles?contains("3028") || roles?contains("800020") || (inttraCompanyId?matches("1000")) || roles?contains("COMPANY_USER_ADMIN") || roles?contains("EBL_ACTION_USER")>
      - itemName: billOfLading
        itemLabel: ${langBundle['header.label.bill.of.lading']}
        childItems:
    <#if roles?contains("800020") || (inttraCompanyId?matches("1000")) || roles?contains("COMPANY_USER_ADMIN") || roles?contains("EBL_ACTION_USER")>
        <#if uiConfigurationFlags['eblDashboardEnabled']>
          - itemName: ebldashboard
            itemLabel: ${langBundle['header.label.bill.of.lading.ebill.of.lading']}
            itemLinkUrl: ${environmentConfig.eblDashboardUrl}/ebl/dashboard
        </#if>
    </#if>
    <#if roles?contains("3026")>
          - itemName: blCreateNew
            itemLabel: ${langBundle['header.label.new']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/blweb/create#/create/{ts}
    </#if>
          - itemName: blBillsOfLading
            itemLabel: ${langBundle['header.label.workspace.myBl']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/blweb/workspace#/workspace/{ts}/myBL
    <#if roles?contains("3027")>
          - itemName: blSharedBillsOfLading
            itemLabel: ${langBundle['header.label.workspace.shareBl']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/blweb/workspace#/workspace/{ts}/sharedBL
    </#if>
          - itemName: blSearch
            itemLabel: ${langBundle['header.label.search']}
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
    itemLabel: ${langBundle['header.label.track']}
    childItems: 
      - itemName: containerTracking
        itemLabel: ${langBundle['header.label.vision']}
        childItems:
    <#if (uiConfigurationFlags['premiumVisibilityEnabled']) || (inttraCompanyId?matches("1000"))>
          - itemName: lvByShippeo
            itemLabel: ${langBundle['header.label.track.logistics.visibility.shippeo']}
            itemLinkUrl: ${environmentConfig.shippeoUrl}
    </#if>
    <#if !(uiConfigurationFlags['premiumVisibilityEnabled']) || (inttraCompanyId?matches("1000"))>
          - itemName: oneClickTracking
            itemLabel: ${langBundle['header.label.vision.oneCLick']}
            itemLinkUrl: ${environmentConfig.visibilityPortalUrl}
    </#if>
    <#if showIntransitvisibilityLink>
          - itemName: intransitvisibility
            itemLabel: ${langBundle['header.label.intransitvisibility']}
            itemLinkUrl: ${intransitvisibilityLink}
    </#if>
    <#if showBlumeVisibilityLink?? && showBlumeVisibilityLink && blumeVisibilityLink?has_content>
          - itemName: blumeVisibility
            itemLabel: Blume Visibility
            itemLinkUrl: ${blumeVisibilityLink}
    </#if>
<#if roles?contains("3020")>
  - itemName: analyze
    itemLabel: ${langBundle['header.label.analyze']}
    childItems:
      - itemName: reports
        itemLabel: ${langBundle['header.label.reports']}
        childItems:
          - itemName: analyzeCreateNew
            itemLabel: ${langBundle['header.label.new']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/reports/workspace#/create
          - itemName: analyzeReports
            itemLabel: ${langBundle['header.label.workspace.reports']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/reports/workspace#/workspace/myReports/{ts}
          - itemName: analyzeTemplates
            itemLabel: ${langBundle['header.label.templates.reports']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/reports/workspace#/workspace/myTemplates/{ts}
</#if>
<#if showPaycargoPaymentLink>
  - itemName: payment
    itemLabel: ${langBundle['header.label.payment']}
    childItems:
      - itemName: freightPayments
        itemLabel: ${langBundle['header.label.freightPayments']}
        childItems:
          - itemName: paymentNow
            itemLabel: ${langBundle['header.label.payment.paymentNow']}
            itemLinkUrl: ${environmentConfig.paycargoPayNowUrl}
          - itemName: shipAndPay
            itemLabel: ${langBundle['header.label.payment.shipAndPay']}
            itemLinkUrl: ${environmentConfig.paycargoShipAndPayUrl}
</#if>