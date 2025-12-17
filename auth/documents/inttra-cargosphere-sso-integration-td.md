# Technical Design: INTTRA ↔ CargoSphere SSO (SP‑Initiated SAML 2.0)

**Version:** 1.0
**Date:** 2025‑12‑11  
**Audience:** INTTRA Engineering, CargoSphere Engineering, Security & Operations  
**Author:** Sandeep Gonthkar (Sandeep.Gonthkar@wisetechglobal.com)

---

## 1. Purpose

Provide a comprehensive, implementation‑ready design for **SP‑initiated SAML 2.0** Single Sign‑On between **CargoSphere (SP)** and **INTTRA (IdP)**, enabling users with an active INTTRA portal session to seamlessly access CargoSphere Rates functionality via a single click. This design covers assertion contract, endpoints, user provisioning logic and error handling.

---

## 2. Scope

- **In scope (Phase‑1):**
  - INTTRA portal session-aware SP‑initiated SAML 2.0 flow
  - Rates link visibility based on WT Enterprise code assignment at company level
  - SP‑initiated SAML 2.0 authentication and session establishment
  - SAML assertion validation (signature, audience, conditions)
  - **User identification via mandatory `login_id` attribute** (primary user key)
  - Default authorizations (rate viewing)
  - Error pages and support guidance
  - Test, UAT, Production environments

- **Out of scope (Phase‑1):**
  - Role synchronization and fine‑grained authorization
  - Push callbacks/webhooks for rate selection (Phase‑2 candidate)
  - Automated provisioning of WiseTech Global (WTG) enterprise codes

---

## 3. Definitions

- **SP (Service Provider):** CargoSphere application that consumes SAML assertions.
- **IdP (Identity Provider):** INTTRA identity platform that issues SAML assertions.
- **WTG Enterprise Code:** Canonical WiseTech identifier (e.g., `DFO` for DHL).
- **SP‑Initiated SSO:** SSO starts at SP; SP sends `AuthnRequest`; IdP posts `Response` to SP ACS.
- **login_id:** **Mandatory** INTTRA attribute serving as the primary user identifier for matching and creating users in CargoSphere.

---

## 4. Architecture

### 4.1 User Journey & Components

**Entry Point Flow:**
1. User logs into **INTTRA Portal** (active session established)
2. Company has **WT Enterprise code** assigned at individual company level
3. **Rates link** is enabled/visible for companies with WT Enterprise code
4. User clicks **Rates link** (INTTRA-specific link for IdP discovery)
5. **SSO flow initiates** → CargoSphere SSO Entry

```mermaid
%%{init: {'themeVariables': {'fontSize': '25px', 'nodeTextSize': '25px', 'clusterTitleFontSize': '30px', 'clusterTitleFontFamily': 'Arial Black'}}}%%
flowchart LR
  subgraph "INTTRA Components"
    direction TB
    Portal[INTTRA Portal]
    Check{WT Enterprise<br/>Code Assigned?}
    RatesLink[Rates Link Enabled]
    Hidden[Rates Link Hidden]
    IdP[INTTRA IdP<br/>Session Reuse]
  end

  subgraph "CargoSphere Components"
    direction TB
    SP[CargoSphere<br/>SSO Entry]
    SSO[CargoSphere<br/>SSO Handler]
    Valid{Valid?}
    Prov[Provision<br/>Create Session]
    Err1[Error Page]
  end

  U([User<br/>Active Session]) --> Portal
  Portal --> Check
  Check -->|No| Hidden
  Check -->|Yes| RatesLink
  RatesLink --> SP
  SP -->|2. AuthnRequest| IdP
  IdP -->|3. SAML Response<br/>Signed + Attributes| SSO
  SSO -->|Validate| Valid
  Valid -->|Yes| Prov
  Valid -->|No| Err1
  Prov -->|4. Redirect| UI[Rates<br/>Dashboard]
    
  classDef inttraStyle fill:#4A90E2,stroke:#2E5C8A,stroke-width:2px,color:#fff
  classDef cargoStyle fill:#50C878,stroke:#2E7D4E,stroke-width:2px,color:#fff
  classDef errorStyle fill:#E74C3C,stroke:#C0392B,stroke-width:2px,color:#fff
  classDef successStyle fill:#9B59B6,stroke:#7D3C98,stroke-width:2px,color:#fff
  classDef decisionStyle fill:#F39C12,stroke:#D68910,stroke-width:2px,color:#fff
  classDef disabledStyle fill:#F44336,stroke:#B71C1C,stroke-width:2px,color:#fff
    
  class U,Portal,IdP,RatesLink inttraStyle
  class Check decisionStyle
  class Hidden disabledStyle
  class SP,SSO,Prov cargoStyle
  class Err1 errorStyle
  class UI successStyle
  class Valid decisionStyle
```

### 4.2 SP‑Initiated Sequence (Happy Path - INTTRA Portal Entry)

```plantuml
@startuml
title SP-Initiated SAML 2.0 Flow (INTTRA Portal → CargoSphere)

actor User as U
participant "INTTRA Portal" as Portal
participant "INTTRA (IdP)" as IdP
participant "CargoSphere (SP) SSO Entry" as SP
participant "CargoSphere SSO Handler" as SSO
participant "CargoSphere UI (Rates)" as UI

U -[#4A90E2]> Portal : Login to INTTRA Portal\n(Establish active session)
Portal -[#4A90E2]-> U : Session established

note over Portal
  Company has WT Enterprise code assigned
  Rates link is enabled/visible
end note

U -[#4A90E2]> Portal : Click **Rates** link\n(INTTRA-specific link for IdP discovery)
Portal -[#4A90E2]> SP : Redirect to CargoSphere SSO Entry\n/ptrade/jsp/sso/inttra/index.jsp\n(includes WT enterprise_code context)

SP -[#4A90E2]> IdP : SAML AuthnRequest (HTTP-Redirect or POST)\nIssuer=SP EntityID\nACS=SP ACS URL

note over IdP
  Active INTTRA session exists
  No re-authentication required
end note

IdP -[#4A90E2]> SSO : SAML Response (HTTP-POST)\nSigned Assertion\nNameID=emailAddress\nWT enterprise_code included

note over SSO
  **CargoSphere processes SAML Response:**
  
  • Validates SAML signature and assertion
  • Extracts user attributes and enterprise_code
  • Provisions or links user account
  • Creates application session
  • Redirects to Rates dashboard
end note

alt SAML Validation Failed
  SSO -[#E74C3C]> U : Redirect to error page (Invalid SAML Response)
  return
else User Email Mismatch (fuzzy match - different user_code)
  SSO -[#F39C12]> U : Send verification email\n(account-verification.jsp)
  return
else Success
  SSO -[#27AE60]> U : Redirect to CargoSphere Rates\n(or RelayState if provided)
  U -[#27AE60]> UI : Access Rates Dashboard
end

@enduml
```

### 4.3 INTTRA Portal Menu Integration

**Ocean Schedules Menu - Rates Link:**

INTTRA will add a new menu item under the **Ocean Schedules** section to provide direct access to CargoSphere Rates functionality.

**Architecture Overview:**

The INTTRA Auth application uses a **FreeMarker template-based menu system** with dynamic content generation based on user context. The menu implementation consists of:

1. **MenuResource** (`auth/src/main/java/com/inttra/mercury/menus/resources/MenuResource.java`)
   - REST endpoint: `GET /menus/menu-items`
   - Builds `MenuConfig` with user roles, entitlements, company functions, and UI flags
   - Processes FreeMarker template to generate menu structure

2. **FreeMarker Template** (`auth/src/main/resources/.../menus/menuItemsResponse.ftl`)
   - Defines menu structure in YAML-like format
   - Uses conditional logic based on roles, entitlements, migrated modules, and UI flags
   - Ocean Schedules section starts at line 4

3. **MenuConfig Model** (`auth/src/main/java/com/inttra/mercury/menus/model/MenuConfig.java`)
   - Contains: `inttraCompanyId`, `roles`, `entitlements`, `companyFunction`, `uiConfigurationFlags`

**Implementation Strategy:**

Add a company-level UI configuration flag to control Rates link visibility:

```java
// In MenuResource.java - getMenus() method
MenuConfig.builder()
    // ... existing fields
    .showCargoSphereRatesLink(hasWTEnterpriseCode(loggedInUser))
    .cargoSphereRatesUrl(getCargoSphereRatesUrl())
    .build();

// New helper method
private boolean hasWTEnterpriseCode(User loggedInUser) {
    // Query NetworkParticipant service/database
    // Check for identifier type = "WT_ENTERPRISE_CODE" with non-empty value
    return networkParticipantService.hasIdentifier(
        loggedInUser.getNetworkParticipantId(), 
        "WT_ENTERPRISE_CODE"
    );
}
```

**FreeMarker Template Update:**

Add to `menuItemsResponse.ftl` after line 8 (scheduleSearch):

```freemarker
  - itemName: plan
    itemLabel: ${langBundle['header.label.plan']}
    childItems:
      - itemName: oceanSchedules
        itemLabel: ${langBundle['header.label.ocean.schedules']}
        childItems:
          - itemName: scheduleSearch
            itemLabel: ${langBundle['header.label.search']}
            itemLinkUrl: ${environmentConfig.shipmentPortalURL}/#/schedules
<#if showCargoSphereRatesLink?? && showCargoSphereRatesLink>
          - itemName: cargoSphereRates
            itemLabel: ${langBundle['header.label.cargosphere.rates']}
            itemLinkUrl: ${cargoSphereRatesUrl}?inttra=true
</#if>
```

**Link Configuration (per environment):**

Environment variable or configuration property:

- **BETA (QA):** `cargoSphereRatesUrl=https://www.cargosphere.us/ptrade/landing/landing-page.jsp`
- **CVT (UAT):** `cargoSphereRatesUrl=https://www.cargosphere.co/ptrade/landing/landing-page.jsp`
- **PROD-1:** `cargoSphereRatesUrl=https://www.cargosphere.net/ptrade/landing/landing-page.jsp`
- **PROD-2:** `cargoSphereRatesUrl=https://www.cargosphere.biz/ptrade/landing/landing-page.jsp`

**Menu Structure:**

```
Ocean Schedules
├─ Schedule Search
├─ Rates  ← NEW (conditionally displayed)
└─ ...other items
```

**Implementation Components Required:**

1. **MenuConfig Enhancement:**
   ```java
   // Add to MenuConfig.java
   private Boolean showCargoSphereRatesLink;
   private String cargoSphereRatesUrl;
   ```

2. **NetworkParticipant Query Service:**
   ```java
   // New service or enhance existing UserService
   public boolean hasWTEnterpriseCode(Integer networkParticipantId) {
       // Query: SELECT COUNT(*) FROM Network.NetworkParticipantIdentifier 
       //        WHERE networkParticipantId = ? 
       //        AND type = 'WT_ENTERPRISE_CODE' 
       //        AND value IS NOT NULL 
       //        AND value != ''
   }
   ```

3. **Environment Configuration:**
   ```yaml
   # config.yaml or EnvironmentConfig.java
   cargoSphereRatesUrl: "https://www.cargosphere.us/ptrade/landing/landing-page.jsp"
   ```

4. **Language Bundle:**
   ```properties
   # Add to language resource files
   header.label.cargosphere.rates=Rates
   ```

**Query Parameter:**
- `inttra=true` - Indicates the entry point is from INTTRA portal, enabling proper SSO context handling

> **Note:** The Rates link triggers the SP-initiated SAML flow described in Section 4.2, redirecting to CargoSphere SSO Entry which initiates the authentication request to INTTRA IdP.

***

## 5. Protocol & Endpoints

### 5.1 Protocol & Binding

*   **Protocol:** SAML 2.0
*   **SP‑Initiated Binding:**
    *   AuthnRequest: HTTP‑Redirect (preferred) or POST
    *   Response: HTTP‑POST to ACS
*   **NameID Format:** `urn:oasis:names:tc:SAML:1.1:nameid-format:emailAddress` (Subject must be **email**)

### 5.2 CargoSphere SP Endpoints (per environment)

*   **SSO Entry / ACS (same URL):**
    *   **Test:** `https://www.cargosphere.us/ptrade/jsp/sso/inttra/index.jsp`
    *   **UAT:**  `https://www.cargosphere.co/ptrade/jsp/sso/inttra/index.jsp`
    *   **Prod‑1:** `https://www.cargosphere.net/ptrade/jsp/sso/inttra/index.jsp`
    *   **Prod‑2:** `https://www.cargosphere.biz/ptrade/jsp/sso/inttra/index.jsp`

*   **SP Entity ID:**
    *   **Test:** `https://www.cargosphere.us/sso/inttra`
    *   **UAT:**  `https://www.cargosphere.co/sso/inttra`
    *   **Prod‑1:** `https://www.cargosphere.net/sso/inttra`
    *   **Prod‑2:** `https://www.cargosphere.net/sso/inttra` *(confirm multi‑prod setup)*

*   **Logout URL:**
    *   `https://{domain}/ptrade/jsp/sso/inttra/logout.jsp`

### 5.3 INTTRA IdP Endpoints (per environment)

*   **Single Sign-On Service (POST Binding):**
    *   **PROD:** `https://api.inttra.com/auth/saml/idp/post/singlesignonservice`
    *   **CVT (UAT):** `https://api-test.inttra.com/auth/saml/idp/post/singlesignonservice`
    *   **BETA (QA):** `https://api-beta.inttra.com/auth/saml/idp/post/singlesignonservice`


***

## 6. Assertion Contract

### 6.1 Subject (NameID)

*   **Format:** `emailAddress`
*   **Value:** The user’s email (used for fuzzy match and uniqueness in environment)


### 6.2 Required Attributes (from INTTRA)

| Attribute         | Type   | Required | Description                                                                                                                                                                                                 | Example                |
|-------------------|--------|:--------:|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------|
| `enterprise_code` | string |   Yes    | WT Enterprise identifier for environment routing. INTTRA: Send correct WT Enterprise code (uppercase recommended). CargoSphere: Maintain mapping; handle unknown codes. Note: Assignment is a manual process requiring team coordination. | `DHL`                  |
| `user_code`       | string |   Yes    | INTTRA unique user identifier                                                                                                                                                                               | `USER_12345`           |
| `email`           | string |   Yes    | User email (must match NameID)                                                                                                                                                                              | `john.doe@example.com` |
| `name`            | string |   Yes    | Full name                                                                                                                                                                                                   | `John Doe`             |
| `company_name`    | string |   Yes    | Company display name                                                                                                                                                                                        | `Example Shipping Co.` |
| `login_id`        | string |   Yes    | INTTRA login identifier (primary user key)                                                                                                                                                                  | `john.doe@inttra.com`  |

**Optional Attributes**

*   `country_code` (ISO‑2), e.g., `US`, `GB`
*   `company_code` (numbers), e.g., `802441`, `802435`
*   `business_unit_code` (numbers - child company code), e.g., `802441`, `802435`
*   `business_unit_name` (String - child company name), e.g., `Shipping co`
*   `role[]` (array of strings), e.g., `standard_user`, `rate_viewer` (Phase‑1 defaults used)


#### 6.2.1 Mapping CargoSphere Required Attributes to Implementation

| CargoSphere Required | AssertionAttributeKey | SAML Attribute Name | Source                                 |
|----------------------|----------------------|---------------------|----------------------------------------|
| `enterprise_code`    | `WT_ENTERPRISE_CODE` | `enterprise_code`   | `user.getWTEnterpriseCode()`           |
| `login_id`           | `LOGIN_NAME`         | `login_id`          | `user.getLoginName()`                  |
| `user_code`          | `USER_ID`            | `user_code`         | `user.getId()`                         |
| `email`              | `EMAIL`              | `email`             | `user.getEmailAddress()`               |
| `name`               | `FULL_NAME`          | `name`              | `user.getFirstName()` + " " + `user.getSurName()` |
| `company_code`       | `COMPANY_ID`         | `company_code`      | `user.getCompanyId()`                  |
| `company_name`       | `COMPANY_NAME`       | `company_name`      | `user.getCompany().getName()`          |

#### 6.2.2 Implementation: ExtendedAttributeCustomizationHandler

The INTTRA Auth application implements a **configuration-driven** approach for SAML attribute injection using the `ExtendedAttributeCustomizationHandler` class. This provides flexibility to customize attributes per Service Provider (SP) without code changes.

**Key Components:**

1. **AssertionAttributeKey Enum** - Type-safe mapping of user attributes to SAML attributes:
   - `COMPANY_ID` → user.getCompanyId()
   - `FIRST_NAME` → user.getFirstName()
   - `LAST_NAME` → user.getSurName()
   - `PHONE` → user.getPrimaryPhone()
   - `EMAIL` → user.getEmailAddress()
   - `STREET_ADDRESS` → concatenated street1, street2, street3
   - `CITY`, `STATE`, `COUNTRY`, `POSTAL_CODE` → from user.getAddress()

2. **Customization Configuration** - Maps `AssertionAttributeKey` to SAML attribute names:
  ```java
  Map<AssertionAttributeKey, String> attributeMapping = {
    COMPANY_ID: "enterprise_code",
    EMAIL: "email",
    FIRST_NAME: "name",
    // ... additional mappings per SP
  }
  ```

3. **ExtendedAttributeCustomizationHandler** - Dynamically adds attributes:
  ```java
  public void customizeAssertion(InttraPrincipal principal, Assertion assertion) {
    User user = (User) principal;
    Map<AssertionAttributeKey, String> mapping = 
      customization.getAssertionAttributesKeyNameMapping();
    
    for (Map.Entry<AssertionAttributeKey, String> entry : mapping.entrySet()) {
      Object value = entry.getKey().extractValue(user);
      if (value != null) {
        Attribute attr = SAMLMessageBuilder.buildAttribute(
          entry.getValue(), Attribute.BASIC, 
          Collections.singletonList(value.toString()));
        attributeStatement.getAttributes().add(attr);
      }
    }
  }
  ```

4. **AssertionCustomizationHandlerFactory** - Factory pattern for handler creation:
  ```java
  public static CustomizationHandler getHandler(Customization customization) {
    switch (customization.getCustomizationType()) {
      case AppendIDPNameAsSuffix:
        return new AppendIdpNameCustomizationHandler(customization);
      case ExtendedAttributes:
        return new ExtendedAttributeCustomizationHandler(customization);
      default:
        throw new IllegalArgumentException("Invalid type");
    }
  }
  ```

**Benefits:**
- **Per-SP Customization**: Different SPs can receive different attribute sets
- **Configuration-Driven**: No code deployment needed to modify attributes
- **Type-Safe**: Enum-based extraction prevents runtime errors
- **Null-Safe**: Only non-null values added to assertion
- **Extensible**: New `CustomizationType` handlers can be added via factory pattern

**CargoSphere SP Configuration Example:**
```json
{
  "spEntityId": "https://www.cargosphere.us/sso/inttra",
  "customizationType": "ExtendedAttributes",
  "assertionAttributesKeyNameMapping": {
    "WT_ENTERPRISE_CODE": "enterprise_code",
    "LOGIN_NAME": "login_id",
    "USER_ID": "user_code",
    "EMAIL": "email",
    "FULL_NAME": "name",
    "COMPANY_ID": "company_code",
    "COMPANY_NAME": "company_name"
  }
}
```

> **Note**: The mapping uses enum keys from `AssertionAttributeKey` that correspond to the attribute extraction methods. The `FULL_NAME` enum concatenates first and last names, while `COMPANY_NAME` extracts from the user's company object.

### 6.3 SAML Conditions & Audience

*   `NotBefore` and `NotOnOrAfter` present; validity **\~5 minutes** with skew tolerance
*   `AudienceRestriction` must include the **SP Entity ID** of the targeted environment
*   `Recipient` must equal the **ACS** URL

### 6.4 Example SAML Response (fragment)

```xml
<saml2p:Response xmlns:saml2p="urn:oasis:names:tc:SAML:2.0:protocol"
                 xmlns:saml2="urn:oasis:names:tc:SAML:2.0:assertion"
                 Destination="https://www.cargosphere.us/ptrade/jsp/sso/inttra/index.jsp">
  <saml2:Issuer>https://idp.inttra.com</saml2:Issuer>
  <saml2p:Status><saml2p:StatusCode Value="urn:oasis:names:tc:SAML:2.0:status:Success"/></saml2p:Status>

  <saml2:Assertion>
    <saml2:Subject>
      <saml2:NameID Format="urn:oasis:names:tc:SAML:1.1:nameid-format:emailAddress">john.doe@example.com</saml2:NameID>
      <saml2:SubjectConfirmation Method="urn:oasis:names:tc:SAML:2.0:cm:bearer">
        <saml2:SubjectConfirmationData NotOnOrAfter="2025-12-10T22:35:00Z"
                                       Recipient="https://www.cargosphere.us/ptrade/jsp/sso/inttra/index.jsp"/>
      </saml2:SubjectConfirmation>
    </saml2:Subject>

    <saml2:Conditions NotBefore="2025-12-10T22:30:00Z" NotOnOrAfter="2025-12-10T22:35:00Z">
      <saml2:AudienceRestriction>
        <saml2:Audience>https://www.cargosphere.us/sso/inttra</saml2:Audience>
      </saml2:AudienceRestriction>
    </saml2:Conditions>

    <saml2:AttributeStatement>
      <saml2:Attribute Name="enterprise_code"><saml2:AttributeValue>DHL</saml2:AttributeValue></saml2:Attribute>
      <saml2:Attribute Name="user_code"><saml2:AttributeValue>USER_12345</saml2:AttributeValue></saml2:Attribute>
      <saml2:Attribute Name="email"><saml2:AttributeValue>john.doe@example.com</saml2:AttributeValue></saml2:Attribute>
      <saml2:Attribute Name="name"><saml2:AttributeValue>John Doe</saml2:AttributeValue></saml2:Attribute>
      <saml2:Attribute Name="login_id"><saml2:AttributeValue>john.doe@inttra.com</saml2:AttributeValue></saml2:Attribute>
      <saml2:Attribute Name="company_code"><saml2:AttributeValue>COMPANY_789</saml2:AttributeValue></saml2:Attribute>
      <saml2:Attribute Name="company_name"><saml2:AttributeValue>Example Shipping Co.</saml2:AttributeValue></saml2:Attribute>
      <saml2:Attribute Name="role"><saml2:AttributeValue>standard_user</saml2:AttributeValue></saml2:Attribute>
      <saml2:Attribute Name="loginId"><saml2:AttributeValue>jdoe_5678</saml2:AttributeValue></saml2:Attribute>
    </saml2:AttributeStatement>
  </saml2:Assertion>
</saml2p:Response>
```

***

## 7. User Provisioning & Linking

### 7.1 First‑Time Login

> **Prerequisite:** The company's WT Enterprise code must be **manually provisioned** and assigned in INTTRA before enabling SSO access. This requires coordination between INTTRA and CargoSphere teams.

*   **Environment:** Resolve by `enterprise_code` - CargoSphere maintains internal mapping between WT Enterprise codes and environment/tenant identifiers.

*   **User Matching:** User identification is based on **`login_id`** (mandatory attribute from INTTRA).
    *   CargoSphere queries existing users by `login_id` within the resolved environment.

*   **User Creation:** If no user with the given **`login_id`** exists in environment:
    *   Create user with `login_id`, `email`, `user_code`, `name`.
    *   Default permissions:
        *   ✅ View FCL Buy Rates (Worldwide)
        *   ✅ View LCL Buy Rates (Worldwide)
        *   ❌ Rate Management (Disabled)
        *   ✅ Sea mode enabled

*   **User Update:** If user with **`login_id`** exists:
    *   Update user profile with latest attributes (`email`, `name`, `user_code`).
    *   Maintain existing permissions and settings.

### 7.2 Subsequent Logins

*   If environment and user linkage exist → create session → redirect to **RelayState** or default landing.

***

## 8. Error Handling & UX

### 8.1 Pages

*   **401.jsp:** Unauthorized (missing required attributes including `login_id`, invalid signature, expired assertion, unknown enterprise when auto‑create disabled)
*   **invalid‑credentials.jsp:** Missing mandatory `login_id` attribute from INTTRA

### 8.2 Friendly Copy (example)

> **We couldn’t sign you in**\
> Your sign‑in token wasn’t accepted. Please try again.\
> If the issue persists, contact support and include **code: 401‑INTTRA‑SAML**.

***

## 9. Contacts

*   **CargoSphere Integration Team:**
    *   Ponnilatha Thangaraja — <p.thangaraja@wisetechglobal.com>
    *   Sanjai Thomas — <sanjai.thomas@wisetechglobal.com>

*   **INTTRA Integration Team:**
    *   Sandeep Gonthkar — <Sandeep.Gonthkar@wisetechglobal.com>
    *   Peter Bono - <peter.bono@wisetechglobal.com>

***

*End of Document*