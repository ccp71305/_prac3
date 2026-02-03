package com.inttra.mercury.sifeed.impl;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.module.jakarta.xmlbind.JakartaXmlBindAnnotationIntrospector;
import com.fasterxml.jackson.module.jakarta.xmlbind.JakartaXmlBindAnnotationModule;
import com.inttra.mercury.common.schema.sivalidate.v1.ChannelTypeValues;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSI;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSIIPayloadBodyType;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSITransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSIPartInt;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.shippinginstruction.model.request.types.Channel;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import com.inttra.mercury.sifeed.util.CSIReportDetails;
import com.inttra.mercury.sifeed.util.CSISubscriptionDetail;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CanonicalBuilderTest {
    private String XML_SOURCE_PART_1 =
            "<?xml version=\"1.0\" encoding=\"ISO-8859-1\" standalone=\"yes\"?>\n" +
                    "<ns2:ExportSIPartInt xmlns:ns2=\"http://xml.inttra.com/core/services/01\">\n" +
                    " <Header>\n" +
                    "  <SenderId>INTTRA</SenderId>\n" +
                    "  <PayloadId>a3403af1-9f2d-4c69-b103-4a6df904746e</PayloadId>\n" +
                    "  <DateTimeStamp>2020-04-08T18:21:14.686Z</DateTimeStamp>\n" +
                    "  <ExportXlogId>xlog-id</ExportXlogId>\n" +
                    "  <TracingTokens>\n" +
                    "   <TracingToken label=\"label-1\">value-1</TracingToken>\n" +
                    "  </TracingTokens>\n" +
                    " </Header>\n" +
                    " <Transactions>\n" +
                    "  <Transaction>\n" +
                    "   <CoreTransactionType>ShippingInstruction</CoreTransactionType>\n" +
                    "   <ContentSchemaVersion>1.0</ContentSchemaVersion>\n" +
                    "   <PartiesWithAccess>\n" +
                    "    <PartyIdentifier Type=\"INTTRACompanyID\">800920</PartyIdentifier>\n" +
                    "    <PartyIdentifier Type=\"INTTRACompanyID\" Role=\"Shipper\">802441</PartyIdentifier>\n" +
                    "    <PartyIdentifier Type=\"INTTRACompanyID\" Role=\"Consignee\" TransactionType=\"SI\">802457</PartyIdentifier>\n" +
                    "   </PartiesWithAccess>\n" +
                    "   <Content>\n" +
                    "    <Properties>\n" +
                    "     <SIType>ConsolidatedShipment</SIType>\n" +
                    "     <SITransactionIdentifiers Type=\"INTTRAReference\">136943</SITransactionIdentifiers>\n" +
                    "     <SITransactionIdentifiers Type=\"CurrentVersionIdentifier\">136960</SITransactionIdentifiers>\n" +
                    "     <SITransactionSequence>7</SITransactionSequence>\n" +
                    "     <SITransactionState>SIReplace</SITransactionState>\n" +
                    "     <SIDocumentVersion>SI Doc Version</SIDocumentVersion>\n" +
                    "     <SITransactionDate Type=\"CreationDate\" Format=\"CCYYMMDDHHMMSS\">20200408130201</SITransactionDate>\n" +
                    "     <SITransactionDate Type=\"MessageDate\" Format=\"CCYYMMDDHHMMSS\">20200408182110</SITransactionDate>\n" +
                    "     <Comments>\n" +
                    "      <Comment Type=\"GeneralComments\">Line2 - Free text description</Comment>\n" +
                    "     </Comments>\n" +
                    "     <ControlTotals>\n" +
                    "      <TotalEquipmentCount>2</TotalEquipmentCount>\n" +
                    "      <TotalPackageCount>4000</TotalPackageCount>\n" +
                    "      <TotalGrossWeight UOM=\"KGM\">30000.000</TotalGrossWeight>\n" +
                    "      <TotalGrossVolume UOM=\"MTQ\">5000.0000</TotalGrossVolume>\n" +
                    "     </ControlTotals>\n" +
                    "     <MoveType>PortToPort</MoveType>\n" +
                    "     <ServiceType>FCL</ServiceType>\n" +
                    "     <Locations>\n" +
                    "      <LocationDetails>\n" +
                    "       <LocationType>PlaceOfPayment</LocationType>\n" +
                    "       <Location>\n" +
                    "        <LocationIdentifier Type=\"UNLOC\">DEHAM</LocationIdentifier>\n" +
                    "        <City>City Name-HAMBURG</City>\n" +
                    "        <Country>DE</Country>\n" +
                    "        <LocationSystemLiteral>HAMBURG,HAMBURG,GERMANY</LocationSystemLiteral>\n" +
                    "       </Location>\n" +
                    "      </LocationDetails>\n" +
                    "      <LocationDetails>\n" +
                    "       <LocationType>BLReleaseOffice</LocationType>\n" +
                    "       <Location>\n" +
                    "        <LocationIdentifier Type=\"UNLOC\">DEBRV</LocationIdentifier>\n" +
                    "        <City>Brevenhaven</City>\n" +
                    "        <Country>Germany</Country>\n" +
                    "        <LocationSystemLiteral>BREMERHAVEN,BREMEN,GERMANY</LocationSystemLiteral>\n" +
                    "       </Location>\n" +
                    "       <LocationDate Type=\"BillOfLadingDate\" Format=\"CCYYMMDD\">20200303</LocationDate>\n" +
                    "      </LocationDetails>\n" +
                    "     </Locations>\n" +
                    "     <Charges>\n" +
                    "      <Charge>\n" +
                    "       <ChargeType>Additional</ChargeType>\n" +
                    "       <PaymentTerm>Prepaid</PaymentTerm>\n" +
                    "      </Charge>\n" +
                    "      <Charge>\n" +
                    "       <ChargeType>OceanFreight</ChargeType>\n" +
                    "       <PaymentTerm>Collect</PaymentTerm>\n" +
                    "      </Charge>\n" +
                    "      <Charge>\n" +
                    "       <ChargeType>DestinationHaulage</ChargeType>\n" +
                    "       <PaymentTerm>PayableElsewhere</PaymentTerm>\n" +
                    "      </Charge>\n" +
                    "      <Charge>\n" +
                    "       <ChargeType>DestinationTerminalHandling</ChargeType>\n" +
                    "       <PaymentTerm>ThirdPartyToPay</PaymentTerm>\n" +
                    "      </Charge>\n" +
                    "      <Charge>\n" +
                    "       <ChargeType>OriginTerminalHandling</ChargeType>\n" +
                    "       <PaymentTerm>Prepaid</PaymentTerm>\n" +
                    "      </Charge>\n" +
                    "      <Charge>\n" +
                    "       <ChargeType>OriginHaulage</ChargeType>\n" +
                    "       <PaymentTerm>Collect</PaymentTerm>\n" +
                    "      </Charge>\n" +
                    "     </Charges>\n" +
                    "     <Amounts>\n" +
                    "      <Amount Type=\"ShipmentDeclaredValue\">\n" +
                    "       <Value>10000.00</Value>\n" +
                    "       <Currency Type=\"ISO\">USD</Currency>\n" +
                    "      </Amount>\n" +
                    "     </Amounts>\n" +
                    "     <ComplianceDetails>\n" +
                    "      <ManifestFilingStatus>\n" +
                    "       <Filer>Carrier</Filer>\n" +
                    "       <FilerID>SCAC</FilerID>\n" +
                    "       <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "      </ManifestFilingStatus>\n" +
                    "      <ManifestFilingStatus>\n" +
                    "       <Filer>NotCarrier</Filer>\n" +
                    "       <FilerID>NOSCAC</FilerID>\n" +
                    "       <FilingCountry Type=\"ISO\">FR</FilingCountry>\n" +
                    "      </ManifestFilingStatus>\n" +
                    "     </ComplianceDetails>\n" +
                    "     <BLClauses>\n" +
                    "      <Clause>SHIPPERS FREE TEXT CLAUSE INFORMATION HERE</Clause>\n" +
                    "      <Clause Type=\"1\">Shippers Load and Count</Clause>\n" +
                    "      <Clause Type=\"2\">Shippers Load, Stowage and Count</Clause>\n" +
                    "      <Clause Type=\"3\">Laden on Board</Clause>\n" +
                    "      <Clause Type=\"4\">Laden on Board Vessel</Clause>\n" +
                    "      <Clause Type=\"5\">Vessel Not Responsible for Freezing</Clause>\n" +
                    "      <Clause Type=\"6\">Container(s) Sealed by Shipper</Clause>\n" +
                    "      <Clause Type=\"7\">On Deck at Shippers Risk</Clause>\n" +
                    "      <Clause Type=\"8\">Short-Shipped 09 Sea Waybill</Clause>\n" +
                    "      <Clause Type=\"10\">This Shipment is Effected under a Sea Waybill</Clause>\n" +
                    "      <Clause Type=\"11\">Memo Bill of Lading Only</Clause>\n" +
                    "      <Clause Type=\"12\">Refrigerated Cargo</Clause>\n" +
                    "      <Clause Type=\"13\">Cool Cargo</Clause>\n" +
                    "      <Clause Type=\"14\">Freeze Cargo</Clause>\n" +
                    "      <Clause Type=\"15\">Inland Transportation Arranged as Agents Only</Clause>\n" +
                    "      <Clause Type=\"16\">Sea-Air Cargo</Clause>\n" +
                    "      <Clause Type=\"17\">Freight Prepaid</Clause>\n" +
                    "      <Clause Type=\"18\">Freight Collect</Clause>\n" +
                    "      <Clause Type=\"19\">Freight as Agreed</Clause>\n" +
                    "      <Clause Type=\"20\">No Shippers Export Declaration Required</Clause>\n" +
                    "      <Clause Type=\"21\">Reserves the Right to Place Container(s) in Heated Warehouse at a Set Cost\n" +
                    "      </Clause>\n" +
                    "      <Clause Type=\"22\">On Board Rail</Clause>\n" +
                    "      <Clause Type=\"23\">On Board Truck</Clause>\n" +
                    "      <Clause Type=\"24\">On Board Vessel</Clause>\n" +
                    "      <Clause Type=\"25\">Received For Shipment</Clause>\n" +
                    "      <Clause Type=\"26\">On Board Container</Clause>\n" +
                    "      <Clause Type=\"27\">Emergency Response Statement</Clause>\n" +
                    "      <Clause Type=\"28\">International Maritime Organization Certification</Clause>\n" +
                    "      <Clause Type=\"29\">Destination Control Statements</Clause>\n" +
                    "      <Clause Type=\"30\">Producing Country of Origin</Clause>\n" +
                    "      <Clause Type=\"31\">Laden on Board Named Vessel</Clause>\n" +
                    "      <Clause Type=\"32\">Age of Vessel</Clause>\n" +
                    "      <Clause Type=\"33\">Statements</Clause>\n" +
                    "      <Clause Type=\"34\">Destination Country Final destination of the shipment</Clause>\n" +
                    "      <Clause Type=\"35\">Title Passage Clause</Clause>\n" +
                    "      <Clause Type=\"36\">Container Safety Act</Clause>\n" +
                    "      <Clause Type=\"37\">General Agreement on Tariff and Trade (GATT)</Clause>\n" +
                    "      <Clause Type=\"38\">Prior Damage Remarks</Clause>\n" +
                    "      <Clause Type=\"39\">Caribbean Basin Initiative (CBI)</Clause>\n" +
                    "      <Clause Type=\"40\">Custom</Clause>\n" +
                    "      <Clause Type=\"41\">Container Packing Certificate D</Clause>\n" +
                    "      <Clause Type=\"42\">Disclaimer</Clause>\n" +
                    "      <Clause Type=\"43\">Delivery Order Liability Clause</Clause>\n" +
                    "      <Clause Type=\"44\"> System of Preferences (GSP)</Clause>\n" +
                    "      <Clause Type=\"45\"> Free Trade Agreement</Clause>\n" +
                    "      <Clause Type=\"46\">North American Free Trade Agreement (NAFTA)</Clause>\n" +
                    "     </BLClauses>\n" +
                    "    </Properties>\n" +
                    "    <Details>\n" +
                    "     <References>\n" +
                    "      <Reference Type=\"BrokerReferenceNumber\">SMI-HDR-ADU-Ref Number</Reference>\n" +
                    "      <Reference Type=\"BookingNumber\">SGSIN/AUMEL/SMI-HDR-BN-Ref Number</Reference>\n" +
                    "      <Reference Type=\"BillOfLadingNumber\">SMI-HDR-BM-Ref Number</Reference>\n" +
                    "      <Reference Type=\"ConsigneeOrderNumber\">SMI-HDR-CG-Ref Number</Reference>\n" +
                    "      <Reference Type=\"ContractNumber\">SMI-HDR-CT-Ref Number</Reference>\n" +
                    "      <Reference Type=\"ExportersReferenceNumber\">SMI-HDR-ERN-Ref Number</Reference>\n" +
                    "      <Reference Type=\"ExportLicenseNumber\" DateFormat=\"CCYYMMDD\" IssueDate=\"20200306\"\n" +
                    "       ExpiryDate=\"20210306\">SMI-HDR-EX-Ref Number</Reference>\n" +
                    "      <Reference Type=\"FreightForwarderRefNumber\">SMI-HDR-FF-Ref Number</Reference>\n" +
                    "      <Reference Type=\"GovtAssignedIdentifier\">SMI-HDR-GN-Ref Number</Reference>\n" +
                    "      <Reference Type=\"InvoiceNumber\">SMI-HDR-IV-Ref Number</Reference>\n" +
                    "      <Reference Type=\"LetterOfCreditNumber\" DateFormat=\"CCYYMMDD\" IssueDate=\"20200307\"\n" +
                    "       ExpiryDate=\"20210307\">SMI-HDR-LC-Ref Number</Reference>\n" +
                    "      <Reference Type=\"PurchaseOrderNumber\">SMI-HDR-ON-Ref Number</Reference>\n" +
                    "      <Reference Type=\"ShipperReferenceNumber\">SMI-HDR-SI-Ref Number</Reference>\n" +
                    "      <Reference Type=\"InternalTransactionNumber\">SMI-HDR-TN-Ref Number</Reference>\n" +
                    "      <Reference Type=\"ShipmentID\">SMI-HDR-ShipmentIDr</Reference>\n" +
                    "     </References>\n" +
                    "     <Parties>\n" +
                    "      <Party>\n" +
                    "       <Role>Carrier</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">878281</PartyIdentifier>\n" +
                    "       <PartyName>Carrier1</PartyName>\n" +
                    "       <PartyName>Carrier2</PartyName>\n" +
                    "       <Address>\n" +
                    "        <UnstructuredAddress>\n" +
                    "         <AddressLine>Addr1</AddressLine>\n" +
                    "         <AddressLine>Addr2</AddressLine>\n" +
                    "         <AddressLine>Addr3</AddressLine>\n" +
                    "         <AddressLine>Addr4</AddressLine>\n" +
                    "        </UnstructuredAddress>\n" +
                    "        <StructuredAddress>\n" +
                    "         <Street>Street1</Street>\n" +
                    "         <Street>Street1</Street>\n" +
                    "         <City>City</City>\n" +
                    "         <State>State</State>\n" +
                    "         <PostalCode>Zip</PostalCode>\n" +
                    "         <Country Type=\"ISO\">US</Country>\n" +
                    "        </StructuredAddress>\n" +
                    "       </Address>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>Consignee</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">878821</PartyIdentifier>\n" +
                    "       <PartyName>Consignee1</PartyName>\n" +
                    "       <PartyName>Consignee2</PartyName>\n" +
                    "       <Contacts>\n" +
                    "        <Contact Type=\"InformationContact\">\n" +
                    "         <Name>Contact 1 - IC Type</Name>\n" +
                    "         <CommunicationDetails>\n" +
                    "          <Phone>111-111-1111</Phone>\n" +
                    "          <Fax>222-222-2222</Fax>\n" +
                    "          <Email>pb1@email.com</Email>\n" +
                    "         </CommunicationDetails>\n" +
                    "        </Contact>\n" +
                    "        <Contact Type=\"AlternateContact\">\n" +
                    "         <Name>Contact 1 - IC Type</Name>\n" +
                    "         <CommunicationDetails>\n" +
                    "          <Phone>111-111-1111</Phone>\n" +
                    "          <Fax>222-222-2222</Fax>\n" +
                    "          <Email>pb1@email.com</Email>\n" +
                    "         </CommunicationDetails>\n" +
                    "        </Contact>\n" +
                    "       </Contacts>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>Consolidator</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">878821</PartyIdentifier>\n" +
                    "       <PartyName>Consolidator1</PartyName>\n" +
                    "       <PartyName>Consolidato2</PartyName>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>Shipper</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">877517</PartyIdentifier>\n" +
                    "       <PartyName>Consignor1</PartyName>\n" +
                    "       <PartyName>Consignor2</PartyName>\n" +
                    "       <RequestedDocuments>\n" +
                    "        <Document>\n" +
                    "         <BLType>SeaWayBill</BLType>\n" +
                    "         <BLStatus>Freighted</BLStatus>\n" +
                    "         <Quantity>10</Quantity>\n" +
                    "        </Document>\n" +
                    "       </RequestedDocuments>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>Exporter</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">800920</PartyIdentifier>\n" +
                    "       <PartyName>Exporter1</PartyName>\n" +
                    "       <PartyName>Exporter2</PartyName>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>ContractParty</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">816389</PartyIdentifier>\n" +
                    "       <PartyName>Contract Party</PartyName>\n" +
                    "       <PartyName>Contract2</PartyName>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>FreightPayer</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">802441</PartyIdentifier>\n" +
                    "       <PartyName>Freight Payer</PartyName>\n" +
                    "       <PartyName>Freight2</PartyName>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>Forwarder</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">816551</PartyIdentifier>\n" +
                    "       <PartyName>Freight forwarder</PartyName>\n" +
                    "       <PartyName>forwarder2</PartyName>\n" +
                    "       <RegulatoryIdentifiers>\n" +
                    "        <RegulatoryIdentifier Type=\"TaxIDNumber\">CNPJ not available</RegulatoryIdentifier>\n" +
                    "       </RegulatoryIdentifiers>\n" +
                    "       <RequestedDocuments>\n" +
                    "        <Document>\n" +
                    "         <BLType>BillOfLadingOriginal</BLType>\n" +
                    "         <BLStatus>Freighted</BLStatus>\n" +
                    "         <Quantity>11</Quantity>\n" +
                    "        </Document>\n" +
                    "        <Document>\n" +
                    "         <BLType>BillOfLadingCopy</BLType>\n" +
                    "         <BLStatus>NotFreighted</BLStatus>\n" +
                    "         <Quantity>12</Quantity>\n" +
                    "        </Document>\n" +
                    "       </RequestedDocuments>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>UltimateConsignee</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">802457</PartyIdentifier>\n" +
                    "       <PartyName>Ultimate Consignee</PartyName>\n" +
                    "       <PartyName>Ultimate2</PartyName>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>Requestor</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">802441</PartyIdentifier>\n" +
                    "       <PartyName>KUEHNE &amp; NAGEL S.A.</PartyName>\n" +
                    "       <Address>\n" +
                    "        <UnstructuredAddress>\n" +
                    "         <AddressLine>ANTARTIC, 13-19</AddressLine>\n" +
                    "         <AddressLine>08040 BARCELONA (ZAL)</AddressLine>\n" +
                    "         <AddressLine>SPAIN</AddressLine>\n" +
                    "         <AddressLine>AGENT OF BLUE ANCHOR LINE</AddressLine>\n" +
                    "        </UnstructuredAddress>\n" +
                    "       </Address>\n" +
                    "       <Contacts>\n" +
                    "        <Contact Type=\"InformationContact\">\n" +
                    "         <Name>JAMES</Name>\n" +
                    "         <CommunicationDetails>\n" +
                    "          <Phone>040-303331354</Phone>\n" +
                    "          <Email>JAMES@email.COM</Email>\n" +
                    "         </CommunicationDetails>\n" +
                    "        </Contact>\n" +
                    "       </Contacts>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>Importer</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">816576</PartyIdentifier>\n" +
                    "       <PartyName>Importer</PartyName>\n" +
                    "       <PartyName>Importer2</PartyName>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>MessageRecipient</Role>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>FirstAdditionalNotifyParty</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">816626</PartyIdentifier>\n" +
                    "       <PartyName>Notify party no. 1</PartyName>\n" +
                    "       <PartyName>Notify1-2</PartyName>\n" +
                    "       <Contacts>\n" +
                    "        <Contact Type=\"InformationContact\">\n" +
                    "         <Name>Contact 2- NT-DU</Name>\n" +
                    "         <CommunicationDetails>\n" +
                    "          <Phone>333-333-3333</Phone>\n" +
                    "          <Fax>444-444-4444</Fax>\n" +
                    "          <Email>p0123456789@email.com</Email>\n" +
                    "         </CommunicationDetails>\n" +
                    "        </Contact>\n" +
                    "        <Contact Type=\"NotificationContact\">\n" +
                    "         <Name>Contact 3- NT-DU</Name>\n" +
                    "         <CommunicationDetails>\n" +
                    "          <Phone>333-333-3333</Phone>\n" +
                    "          <Fax>444-444-4444</Fax>\n" +
                    "          <Email>p0123456789@email.com</Email>\n" +
                    "         </CommunicationDetails>\n" +
                    "        </Contact>\n" +
                    "       </Contacts>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>SecondAdditionalNotifyParty</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">802726</PartyIdentifier>\n" +
                    "       <PartyName>Notify party no. 2</PartyName>\n" +
                    "       <PartyName>Notify2-2</PartyName>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>MainNotifyParty</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">802999</PartyIdentifier>\n" +
                    "       <PartyName>Notify party</PartyName>\n" +
                    "       <PartyName>Notify</PartyName>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>ShipToDoor</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">803455</PartyIdentifier>\n" +
                    "       <PartyName>Shipto party</PartyName>\n" +
                    "       <PartyName>Shipto</PartyName>\n" +
                    "       <Contacts>\n" +
                    "        <Contact Type=\"InformationContact\">\n" +
                    "         <Name>Contact 2- NT-BU</Name>\n" +
                    "         <CommunicationDetails>\n" +
                    "          <Fax>8888-8888-88888</Fax>\n" +
                    "          <Email>p_nt__bu_ct2@email.com</Email>\n" +
                    "         </CommunicationDetails>\n" +
                    "        </Contact>\n" +
                    "       </Contacts>\n" +
                    "      </Party>\n" +
                    "      <Party>\n" +
                    "       <Role>Supplier</Role>\n" +
                    "       <PartyIdentifier Type=\"INTTRACompanyID\">816850</PartyIdentifier>\n" +
                    "       <PartyName>Supplier party</PartyName>\n" +
                    "       <PartyName>Supplier</PartyName>\n" +
                    "      </Party>\n" +
                    "     </Parties>\n" +
                    "     <Transport>\n" +
                    "      <Carriage>\n" +
                    "       <TransportStage>MainCarriage</TransportStage>\n" +
                    "       <CarrierSCAC>SUDU</CarrierSCAC>\n" +
                    "       <Mode>MaritimeTransport</Mode>\n" +
                    "       <Vessel>\n" +
                    "        <VesselName>Vessel Name</VesselName>\n" +
                    "        <LloydsCode>9090909</LloydsCode>\n" +
                    "        <VesselFlagCountryCode Type=\"ISO\">GR</VesselFlagCountryCode>\n" +
                    "       </Vessel>\n" +
                    "       <ConveyanceNumber>VOYAGE_NUM</ConveyanceNumber>\n" +
                    "      </Carriage>\n" +
                    "      <Locations>\n" +
                    "       <LocationDetails>\n" +
                    "        <LocationType>PlaceOfDelivery</LocationType>\n" +
                    "        <Location>\n" +
                    "         <LocationIdentifier Type=\"UNLOC\">ITGOA</LocationIdentifier>\n" +
                    "         <City>GENOA(GENOVA</City>\n" +
                    "         <Country>IT</Country>\n" +
                    "         <LocationSystemLiteral>GENOA,,ITALY</LocationSystemLiteral>\n" +
                    "        </Location>\n" +
                    "       </LocationDetails>\n" +
                    "       <LocationDetails>\n" +
                    "        <LocationType>PlaceOfReceipt</LocationType>\n" +
                    "        <Location>\n" +
                    "         <LocationIdentifier Type=\"UNLOC\">CNSHA</LocationIdentifier>\n" +
                    "         <City>Shanghai,CHINA</City>\n" +
                    "         <LocationSystemLiteral>SHANGHAI,SHANGHAI,CHINA</LocationSystemLiteral>\n" +
                    "        </Location>\n" +
                    "       </LocationDetails>\n" +
                    "       <LocationDetails>\n" +
                    "        <LocationType>GoodsOrigin</LocationType>\n" +
                    "        <Location>\n" +
                    "         <LocationIdentifier Type=\"UNLOC\">JPTYO</LocationIdentifier>\n" +
                    "         <City>Tokyo</City>\n" +
                    "         <Country>JAPAN</Country>\n" +
                    "         <LocationSystemLiteral>TOKYO,TOKYO,JAPAN</LocationSystemLiteral>\n" +
                    "        </Location>\n" +
                    "       </LocationDetails>\n" +
                    "       <LocationDetails>\n" +
                    "        <LocationType>PortOfLoad</LocationType>\n" +
                    "        <Location>\n" +
                    "         <LocationIdentifier Type=\"UNLOC\">SGSIN</LocationIdentifier>\n" +
                    "         <City>Singapore</City>\n" +
                    "         <Country>SINGAPORE</Country>\n" +
                    "         <LocationSystemLiteral>SINGAPORE,,SINGAPORE</LocationSystemLiteral>\n" +
                    "        </Location>\n" +
                    "       </LocationDetails>\n" +
                    "       <LocationDetails>\n" +
                    "        <LocationType>PortOfDischarge</LocationType>\n" +
                    "        <Location>\n" +
                    "         <LocationIdentifier Type=\"UNLOC\">HKHKG</LocationIdentifier>\n" +
                    "         <City>Hong Kong</City>\n" +
                    "         <Country>HK</Country>\n" +
                    "         <LocationSystemLiteral>HONG KONG,,HONG KONG</LocationSystemLiteral>\n" +
                    "        </Location>\n" +
                    "       </LocationDetails>\n" +
                    "      </Locations>\n" +
                    "     </Transport>\n" +
                    "     <Cargo>\n" +
                    "      <CargoLine LineNumber=\"1\">\n" +
                    "       <OuterPackage>\n" +
                    "        <PackageDetails>\n" +
                    "         <PackageCount>10</PackageCount>\n" +
                    "         <PackageType Code=\"PX\">Pallet(s)</PackageType>\n" +
                    "         <GoodsDescription>CARGO 1-OUTER DESC 1</GoodsDescription>\n" +
                    "         <GoodsClassification>\n" +
                    "          <Classification Type=\"WCO\">851520</Classification>\n" +
                    "          <Classification Type=\"NCM\">23121</Classification>\n" +
                    "         </GoodsClassification>\n" +
                    "         <GoodsGrossWeight UOM=\"KGM\">550000.000</GoodsGrossWeight>\n" +
                    "         <GoodsGrossVolume UOM=\"MTQ\">77000.0000</GoodsGrossVolume>\n" +
                    "         <GoodsReferences>\n" +
                    "          <Reference Type=\"StockKeepingUnit\">SKU number</Reference>\n" +
                    "          <Reference Type=\"BrokerReferenceNumber\">Customs House Broker Reference Num\n" +
                    "          </Reference>\n" +
                    "          <Reference Type=\"FreightTariffNumber\">Tariff number</Reference>\n" +
                    "          <Reference Type=\"VehicleIdentificationNumber\">VIN number</Reference>\n" +
                    "          <Reference Type=\"BookingNumber\">Cargo 1-o1-bn</Reference>\n" +
                    "          <Reference Type=\"ConsigneeOrderNumber\">Cargo 1-o1-cn</Reference>\n" +
                    "          <Reference Type=\"ConsigneeOrderNumber\">consolidator House Bill of Lading\n" +
                    "          </Reference>\n" +
                    "          <Reference Type=\"ContractNumber\">Contract Number</Reference>\n" +
                    "          <Reference Type=\"ContractNumber\">Master Bill of Lading</Reference>\n" +
                    "          <Reference Type=\"PurchaseOrderNumber\">PO number</Reference>\n" +
                    "          <Reference Type=\"PurchaseOrderNumber\">import House Bill of Lading</Reference>\n" +
                    "          <Reference Type=\"ExportersReferenceNumber\">Brazil Export Registry Number\n" +
                    "          </Reference>\n" +
                    "          <Reference Type=\"InternalTransactionNumber\">Internal Transaction number\n" +
                    "          </Reference>\n" +
                    "         </GoodsReferences>\n" +
                    "         <PackageMarks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 1</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 2</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 3</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 4</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 5</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 6</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 7</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 8</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 9</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 10</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 11</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 12</Marks>\n" +
                    "          <Marks>CARGO 1-OUTER-MARKS 13</Marks>\n" +
                    "         </PackageMarks>\n" +
                    "         <SplitGoodsDetails>\n" +
                    "          <SplitGoods>\n" +
                    "           <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "           <PackageCount>1</PackageCount>\n" +
                    "           <GrossWeight UOM=\"KGM\">23000.000</GrossWeight>\n" +
                    "           <GrossVolume UOM=\"MTQ\">120000.0000</GrossVolume>\n" +
                    "          </SplitGoods>\n" +
                    "         </SplitGoodsDetails>\n" +
                    "         <ExportDeclarationType>PCI</ExportDeclarationType>\n" +
                    "        </PackageDetails>\n" +
                    "        <HouseBillDetails>\n" +
                    "         <HouseBillNumber>Cargo 1-o1-bh</HouseBillNumber>\n" +
                    "         <CarrierBookingNumber>Cargo 1-o1-bn</CarrierBookingNumber>\n" +
                    "         <ComplianceDetails>\n" +
                    "          <ManifestFilingStatus>\n" +
                    "           <Filer>Carrier</Filer>\n" +
                    "           <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "          </ManifestFilingStatus>\n" +
                    "          <ManifestFilingStatus>\n" +
                    "           <Filer>NotCarrier</Filer>\n" +
                    "           <FilerID>SCAC</FilerID>\n" +
                    "           <FilingCountry Type=\"ISO\">IT</FilingCountry>\n" +
                    "          </ManifestFilingStatus>\n" +
                    "         </ComplianceDetails>\n" +
                    "         <GoodsParties>\n" +
                    "          <Party>\n" +
                    "           <Role>UltimateConsignee</Role>\n" +
                    "           <PartyIdentifier Type=\"INTTRACompanyID\">802411</PartyIdentifier>\n" +
                    "           <PartyName>ULTIMATE CONSIGNEE 1</PartyName>\n" +
                    "           <PartyName>ULTIMATE CONSIGNEE 2</PartyName>\n" +
                    "           <Address>\n" +
                    "            <AddressLine>UC ADDRESS 1</AddressLine>\n" +
                    "            <AddressLine>UC ADDRESS 2</AddressLine>\n" +
                    "            <AddressLine>UC ADDRESS 3</AddressLine>\n" +
                    "            <AddressLine>UC ADDRESS 4</AddressLine>\n" +
                    "           </Address>\n" +
                    "          </Party>\n" +
                    "          <Party>\n" +
                    "           <Role>OriginalShipper</Role>\n" +
                    "           <PartyName>ORIGINAL SHIPPER 1</PartyName>\n" +
                    "           <PartyName>ORIGINAL SHIPPER 2</PartyName>\n" +
                    "           <Address>\n" +
                    "            <AddressLine>OS ADDRESS 11</AddressLine>\n" +
                    "            <AddressLine>OS ADDRESS 12</AddressLine>\n" +
                    "            <AddressLine>OS ADDRESS 13</AddressLine>\n" +
                    "            <AddressLine>OS ADDRESS 14</AddressLine>\n" +
                    "           </Address>\n" +
                    "          </Party>\n" +
                    "         </GoodsParties>\n" +
                    "        </HouseBillDetails>\n" +
                    "        <InnerPackage>\n" +
                    "         <PackageDetails>\n" +
                    "          <PackageCount>50</PackageCount>\n" +
                    "          <PackageType Code=\"CR\">Crate</PackageType>\n" +
                    "          <GoodsDescription>CARGO 1-INNER 1 DESC</GoodsDescription>\n" +
                    "          <GoodsClassification>\n" +
                    "           <Classification Type=\"WCO\">851520</Classification>\n" +
                    "          </GoodsClassification>\n" +
                    "          <GoodsGrossWeight UOM=\"KGM\">100000.000</GoodsGrossWeight>\n" +
                    "          <GoodsGrossVolume UOM=\"MTQ\">20000.0000</GoodsGrossVolume>\n" +
                    "          <GoodsReferences>\n" +
                    "           <Reference Type=\"BookingNumber\">Cargo 1-o1-i1-bn</Reference>\n" +
                    "           <Reference Type=\"ConsigneeOrderNumber\">Cargo 1-o1-i1-cn</Reference>\n" +
                    "          </GoodsReferences>\n" +
                    "          <PackageMarks>\n" +
                    "           <Marks>CARGO 1-INNER 1 MARKS</Marks>\n" +
                    "          </PackageMarks>\n" +
                    "          <SplitGoodsDetails>\n" +
                    "           <SplitGoods>\n" +
                    "            <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "            <PackageCount>2</PackageCount>\n" +
                    "            <GrossWeight UOM=\"KGM\">560.000</GrossWeight>\n" +
                    "            <GrossVolume UOM=\"MTQ\">340.0000</GrossVolume>\n" +
                    "           </SplitGoods>\n" +
                    "          </SplitGoodsDetails>\n" +
                    "         </PackageDetails>\n" +
                    "         <HouseBillDetails>\n" +
                    "          <HouseBillNumber>Cargo 1-o1-i1-bh</HouseBillNumber>\n" +
                    "          <CarrierBookingNumber>Cargo 1-o1-i1-bn</CarrierBookingNumber>\n" +
                    "          <ComplianceDetails>\n" +
                    "           <ManifestFilingStatus>\n" +
                    "            <Filer>Carrier</Filer>\n" +
                    "            <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "           </ManifestFilingStatus>\n" +
                    "          </ComplianceDetails>\n" +
                    "         </HouseBillDetails>\n" +
                    "         <InnerInnerPackage>\n" +
                    "          <PackageDetails>\n" +
                    "           <PackageCount>1234</PackageCount>\n" +
                    "           <PackageType Code=\"BG\">Bags</PackageType>\n" +
                    "           <GoodsDescription>CARGO 1-INNER 1-INNER INNER 1 DESC</GoodsDescription>\n" +
                    "           <GoodsClassification>\n" +
                    "            <Classification Type=\"WCO\">851520</Classification>\n" +
                    "           </GoodsClassification>\n" +
                    "           <GoodsGrossWeight UOM=\"KGM\">40000.000</GoodsGrossWeight>\n" +
                    "           <GoodsGrossVolume UOM=\"MTQ\">14000.0000</GoodsGrossVolume>\n" +
                    "           <GoodsReferences>\n" +
                    "            <Reference Type=\"BookingNumber\">Cargo 1-o1-i1-ii1-bn</Reference>\n" +
                    "            <Reference Type=\"ConsigneeOrderNumber\">Cargo 1-o1-i1-ii1-cn</Reference>\n" +
                    "           </GoodsReferences>\n" +
                    "           <PackageMarks>\n" +
                    "            <Marks>CARGO 1-INNER 1-INNER INNER 1 MARKS</Marks>\n" +
                    "           </PackageMarks>\n" +
                    "           <SplitGoodsDetails>\n" +
                    "            <SplitGoods>\n" +
                    "             <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "             <PackageCount>3</PackageCount>\n" +
                    "             <GrossWeight UOM=\"KGM\">780.000</GrossWeight>\n" +
                    "             <GrossVolume UOM=\"MTQ\">670.0000</GrossVolume>\n" +
                    "            </SplitGoods>\n" +
                    "           </SplitGoodsDetails>\n" +
                    "          </PackageDetails>\n" +
                    "          <HouseBillDetails>\n" +
                    "           <HouseBillNumber>Cargo 1-o1-i1-ii1-bh</HouseBillNumber>\n" +
                    "           <CarrierBookingNumber>Cargo 1-o1-i1-ii1-bn</CarrierBookingNumber>\n" +
                    "           <ComplianceDetails>\n" +
                    "            <ManifestFilingStatus>\n" +
                    "             <Filer>Carrier</Filer>\n" +
                    "             <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "            </ManifestFilingStatus>\n" +
                    "           </ComplianceDetails>\n" +
                    "          </HouseBillDetails>\n" +
                    "         </InnerInnerPackage>\n" +
                    "         <InnerInnerPackage>\n" +
                    "          <PackageDetails>\n" +
                    "           <PackageCount>5656</PackageCount>\n" +
                    "           <PackageType Code=\"BX\">Boxes</PackageType>\n" +
                    "           <GoodsDescription>CARGO 1-INNER 1-INNER INNER 2 DESC</GoodsDescription>\n" +
                    "           <GoodsClassification>\n" +
                    "            <Classification Type=\"WCO\">851520</Classification>\n" +
                    "           </GoodsClassification>\n" +
                    "           <GoodsGrossWeight UOM=\"KGM\">60000.000</GoodsGrossWeight>\n" +
                    "           <GoodsGrossVolume UOM=\"MTQ\">6000.0000</GoodsGrossVolume>\n" +
                    "           <GoodsReferences>\n" +
                    "            <Reference Type=\"BookingNumber\">Cargo 1-o1-i1-ii2-bn</Reference>\n" +
                    "            <Reference Type=\"ConsigneeOrderNumber\">Cargo 1-o1-i1-ii2-cn</Reference>\n" +
                    "           </GoodsReferences>\n" +
                    "           <PackageMarks>\n" +
                    "            <Marks>CARGO 1-INNER 1-INNER INNER 2 MARKS</Marks>\n" +
                    "           </PackageMarks>\n" +
                    "           <SplitGoodsDetails>\n" +
                    "            <SplitGoods>\n" +
                    "             <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "             <PackageCount>4</PackageCount>\n" +
                    "             <GrossWeight UOM=\"KGM\">900.000</GrossWeight>\n" +
                    "             <GrossVolume UOM=\"MTQ\">890.0000</GrossVolume>\n" +
                    "            </SplitGoods>\n" +
                    "           </SplitGoodsDetails>\n" +
                    "          </PackageDetails>\n" +
                    "          <HouseBillDetails>\n" +
                    "           <HouseBillNumber>Cargo 1-o1-i1-ii2-bh</HouseBillNumber>\n" +
                    "           <CarrierBookingNumber>Cargo 1-o1-i1-ii2-bn</CarrierBookingNumber>\n" +
                    "           <ComplianceDetails>\n" +
                    "            <ManifestFilingStatus>\n" +
                    "             <Filer>Carrier</Filer>\n" +
                    "             <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "            </ManifestFilingStatus>\n" +
                    "           </ComplianceDetails>\n" +
                    "          </HouseBillDetails>\n" +
                    "         </InnerInnerPackage>\n" +
                    "        </InnerPackage>\n" +
                    "        <InnerPackage>\n" +
                    "         <PackageDetails>\n" +
                    "          <PackageCount>75</PackageCount>\n" +
                    "          <PackageType Code=\"QG\">Drums</PackageType>\n" +
                    "          <GoodsDescription>CARGO 1-INNER 2 DESC</GoodsDescription>\n" +
                    "          <GoodsClassification>\n" +
                    "           <Classification Type=\"WCO\">851520</Classification>\n" +
                    "          </GoodsClassification>\n" +
                    "          <GoodsGrossWeight UOM=\"KGM\">20000.000</GoodsGrossWeight>\n" +
                    "          <GoodsGrossVolume UOM=\"MTQ\">3000.0000</GoodsGrossVolume>\n" +
                    "          <GoodsReferences>\n" +
                    "           <Reference Type=\"BookingNumber\">Cargo 1-o1-i2-bn</Reference>\n" +
                    "           <Reference Type=\"ConsigneeOrderNumber\">Cargo 1-o1-i2-cn</Reference>\n" +
                    "          </GoodsReferences>\n" +
                    "          <PackageMarks>\n" +
                    "           <Marks>CARGO 1-INNER 2 MARKS</Marks>\n" +
                    "          </PackageMarks>\n" +
                    "          <SplitGoodsDetails>\n" +
                    "           <SplitGoods>\n" +
                    "            <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "            <PackageCount>5</PackageCount>\n" +
                    "            <GrossWeight UOM=\"KGM\">456.000</GrossWeight>\n" +
                    "            <GrossVolume UOM=\"MTQ\">123.0000</GrossVolume>\n" +
                    "           </SplitGoods>\n" +
                    "          </SplitGoodsDetails>\n" +
                    "         </PackageDetails>\n" +
                    "         <HouseBillDetails>\n" +
                    "          <HouseBillNumber>Cargo 1-o1-i2-bh</HouseBillNumber>\n" +
                    "          <CarrierBookingNumber>Cargo 1-o1-i2-bn</CarrierBookingNumber>\n" +
                    "          <ComplianceDetails>\n" +
                    "           <ManifestFilingStatus>\n" +
                    "            <Filer>Carrier</Filer>\n" +
                    "            <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "           </ManifestFilingStatus>\n" +
                    "          </ComplianceDetails>\n" +
                    "         </HouseBillDetails>\n" +
                    "         <InnerInnerPackage>\n" +
                    "          <PackageDetails>\n" +
                    "           <PackageCount>65</PackageCount>\n" +
                    "           <PackageType Code=\"FL\">flasks</PackageType>\n" +
                    "           <GoodsDescription>CARGO 1-INNER 2-INNER INNER 1 DESC</GoodsDescription>\n" +
                    "           <GoodsClassification>\n" +
                    "            <Classification Type=\"WCO\">851520</Classification>\n" +
                    "           </GoodsClassification>\n" +
                    "           <GoodsGrossWeight UOM=\"KGM\">13000.000</GoodsGrossWeight>\n" +
                    "           <GoodsGrossVolume UOM=\"MTQ\">1200.0000</GoodsGrossVolume>\n" +
                    "           <GoodsReferences>\n" +
                    "            <Reference Type=\"BookingNumber\">Cargo 1-o1-i2-ii1-bn</Reference>\n" +
                    "            <Reference Type=\"ConsigneeOrderNumber\">Cargo 1-o1-i2-ii1-cn</Reference>\n" +
                    "           </GoodsReferences>\n" +
                    "           <PackageMarks>\n" +
                    "            <Marks>CARGO 1-INNER 2-INNER INNER 1 MARKS</Marks>\n" +
                    "           </PackageMarks>\n" +
                    "           <SplitGoodsDetails>\n" +
                    "            <SplitGoods>\n" +
                    "             <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "             <PackageCount>6</PackageCount>\n" +
                    "             <GrossWeight UOM=\"KGM\">606.000</GrossWeight>\n" +
                    "             <GrossVolume UOM=\"MTQ\">505.0000</GrossVolume>\n" +
                    "            </SplitGoods>\n" +
                    "           </SplitGoodsDetails>\n" +
                    "          </PackageDetails>\n" +
                    "          <HouseBillDetails>\n" +
                    "           <HouseBillNumber>Cargo 1-o1-i2-ii1-bh</HouseBillNumber>\n" +
                    "           <CarrierBookingNumber>Cargo 1-o1-i2-ii1-bn</CarrierBookingNumber>\n" +
                    "           <ComplianceDetails>\n" +
                    "            <ManifestFilingStatus>\n" +
                    "             <Filer>Carrier</Filer>\n" +
                    "             <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "            </ManifestFilingStatus>\n" +
                    "           </ComplianceDetails>\n" +
                    "          </HouseBillDetails>\n" +
                    "         </InnerInnerPackage>\n" +
                    "         <InnerInnerPackage>\n" +
                    "          <PackageDetails>\n" +
                    "           <PackageCount>5656</PackageCount>\n" +
                    "           <PackageType Code=\"BX\">Boxes</PackageType>\n" +
                    "           <GoodsDescription>CARGO 1-INNER 2-INNER INNER 2 DESC</GoodsDescription>\n" +
                    "           <GoodsClassification>\n" +
                    "            <Classification Type=\"WCO\">851520</Classification>\n" +
                    "           </GoodsClassification>\n" +
                    "           <GoodsGrossWeight UOM=\"KGM\">60000.000</GoodsGrossWeight>\n" +
                    "           <GoodsGrossVolume UOM=\"MTQ\">6000.0000</GoodsGrossVolume>\n" +
                    "           <GoodsReferences>\n" +
                    "            <Reference Type=\"BookingNumber\">Cargo 1-o1-i2-ii2-bn</Reference>\n" +
                    "            <Reference Type=\"ConsigneeOrderNumber\">Cargo 1-o1-i2-ii2-cn</Reference>\n" +
                    "           </GoodsReferences>\n" +
                    "           <PackageMarks>\n" +
                    "            <Marks>CARGO 1-INNER 2-INNER INNER 2 MARKS</Marks>\n" +
                    "           </PackageMarks>\n" +
                    "           <SplitGoodsDetails>\n" +
                    "            <SplitGoods>\n" +
                    "             <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "             <PackageCount>7</PackageCount>\n" +
                    "             <GrossWeight UOM=\"KGM\">808.000</GrossWeight>\n" +
                    "             <GrossVolume UOM=\"MTQ\">707.0000</GrossVolume>\n" +
                    "            </SplitGoods>\n" +
                    "           </SplitGoodsDetails>\n" +
                    "          </PackageDetails>\n" +
                    "          <HouseBillDetails>\n" +
                    "           <HouseBillNumber>Cargo 1-o1-i2-ii2-bh</HouseBillNumber>\n" +
                    "           <CarrierBookingNumber>Cargo 1-o1-i2-ii2-bn</CarrierBookingNumber>\n" +
                    "           <ComplianceDetails>\n" +
                    "            <ManifestFilingStatus>\n" +
                    "             <Filer>Carrier</Filer>\n" +
                    "             <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "            </ManifestFilingStatus>\n" +
                    "           </ComplianceDetails>\n" +
                    "          </HouseBillDetails>\n" +
                    "         </InnerInnerPackage>\n" +
                    "        </InnerPackage>\n" +
                    "       </OuterPackage>\n" +
                    "      </CargoLine>\n" +
                    "      <CargoLine LineNumber=\"2\">\n" +
                    "       <OuterPackage>\n" +
                    "        <PackageDetails>\n" +
                    "         <PackageCount>6</PackageCount>\n" +
                    "         <PackageType Code=\"PX\">Pallet(s)</PackageType>\n" +
                    "         <GoodsDescription>CARGO 2 OUTER 1- DESC</GoodsDescription>\n" +
                    "         <GoodsClassification>\n" +
                    "          <Classification Type=\"WCO\">350190</Classification>\n" +
                    "         </GoodsClassification>\n" +
                    "         <GoodsGrossWeight UOM=\"KGM\">6250.000</GoodsGrossWeight>\n" +
                    "         <GoodsGrossVolume UOM=\"MTQ\">9.0000</GoodsGrossVolume>\n" +
                    "         <GoodsReferences>\n" +
                    "          <Reference Type=\"BookingNumber\">Cargo 2-o2-bn</Reference>\n" +
                    "          <Reference Type=\"ConsigneeOrderNumber\">Cargo 2-o2-cn</Reference>\n" +
                    "         </GoodsReferences>\n" +
                    "         <PackageMarks>\n" +
                    "          <Marks>CARGO 2 OUTER 1-MARKS 1</Marks>\n" +
                    "          <Marks>CARGO 2 OUTER 1-MARKS 2</Marks>\n" +
                    "          <Marks>CARGO 2 OUTER 1-MARKS 3</Marks>\n" +
                    "         </PackageMarks>\n" +
                    "         <SplitGoodsDetails>\n" +
                    "          <SplitGoods>\n" +
                    "           <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "           <PackageCount>8</PackageCount>\n" +
                    "           <GrossWeight UOM=\"KGM\">222.000</GrossWeight>\n" +
                    "           <GrossVolume UOM=\"MTQ\">111.0000</GrossVolume>\n" +
                    "          </SplitGoods>\n" +
                    "          <SplitGoods>\n" +
                    "           <EquipmentIdentifier>KKNU2222222</EquipmentIdentifier>\n" +
                    "           <PackageCount>9</PackageCount>\n" +
                    "           <GrossWeight UOM=\"KGM\">321.000</GrossWeight>\n" +
                    "           <GrossVolume UOM=\"MTQ\">543.0000</GrossVolume>\n" +
                    "          </SplitGoods>\n" +
                    "         </SplitGoodsDetails>\n" +
                    "        </PackageDetails>\n" +
                    "        <HouseBillDetails>\n" +
                    "         <HouseBillNumber>Cargo 2-o2-bh</HouseBillNumber>\n" +
                    "         <CarrierBookingNumber>Cargo 2-o2-bn</CarrierBookingNumber>\n" +
                    "         <ComplianceDetails>\n" +
                    "          <ManifestFilingStatus>\n" +
                    "           <Filer>Carrier</Filer>\n" +
                    "           <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "          </ManifestFilingStatus>\n" +
                    "         </ComplianceDetails>\n" +
                    "        </HouseBillDetails>\n" +
                    "        <InnerPackage>\n" +
                    "         <PackageDetails>\n" +
                    "          <PackageCount>60</PackageCount>\n" +
                    "          <PackageType Code=\"CR\">Crate</PackageType>\n" +
                    "          <GoodsDescription>CARGO 2 -INNER 1 DESC</GoodsDescription>\n" +
                    "          <GoodsClassification>\n" +
                    "           <Classification Type=\"WCO\">350190</Classification>\n" +
                    "          </GoodsClassification>\n" +
                    "          <GoodsGrossWeight UOM=\"KGM\">6250.000</GoodsGrossWeight>\n" +
                    "          <GoodsGrossVolume UOM=\"MTQ\">9.0000</GoodsGrossVolume>\n" +
                    "          <GoodsReferences>\n" +
                    "           <Reference Type=\"BookingNumber\">Cargo 2-o2-i1-bn</Reference>\n" +
                    "           <Reference Type=\"ConsigneeOrderNumber\">Cargo 2-o2-i1-cn</Reference>\n" +
                    "          </GoodsReferences>\n" +
                    "          <PackageMarks>\n" +
                    "           <Marks>CARGO 2-INNER 1-MARKS 1</Marks>\n" +
                    "           <Marks>CARGO 2-INNER 1-MARKS 2</Marks>\n" +
                    "          </PackageMarks>\n" +
                    "          <SplitGoodsDetails>\n" +
                    "           <SplitGoods>\n" +
                    "            <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "            <PackageCount>10</PackageCount>\n" +
                    "            <GrossWeight UOM=\"KGM\">888.000</GrossWeight>\n" +
                    "            <GrossVolume UOM=\"MTQ\">999.0000</GrossVolume>\n" +
                    "           </SplitGoods>\n" +
                    "           <SplitGoods>\n" +
                    "            <EquipmentIdentifier>KKNU2222222</EquipmentIdentifier>\n" +
                    "            <PackageCount>11</PackageCount>\n" +
                    "            <GrossWeight UOM=\"KGM\">654.000</GrossWeight>\n" +
                    "            <GrossVolume UOM=\"MTQ\">987.0000</GrossVolume>\n" +
                    "           </SplitGoods>\n" +
                    "          </SplitGoodsDetails>\n" +
                    "         </PackageDetails>\n" +
                    "         <HouseBillDetails>\n" +
                    "          <HouseBillNumber>Cargo 2-o2-i1-bh</HouseBillNumber>\n" +
                    "          <CarrierBookingNumber>Cargo 2-o2-i1-bn</CarrierBookingNumber>\n" +
                    "          <ComplianceDetails>\n" +
                    "           <ManifestFilingStatus>\n" +
                    "            <Filer>Carrier</Filer>\n" +
                    "            <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "           </ManifestFilingStatus>\n" +
                    "          </ComplianceDetails>\n" +
                    "         </HouseBillDetails>\n" +
                    "        </InnerPackage>\n" +
                    "       </OuterPackage>\n" +
                    "      </CargoLine>\n" +
                    "      <CargoLine LineNumber=\"3\">\n" +
                    "       <OuterPackage>\n" +
                    "        <PackageDetails>\n" +
                    "         <PackageCount>10</PackageCount>\n" +
                    "         <PackageType Code=\"PX\">Pallet(s)</PackageType>\n" +
                    "         <GoodsDescription>CARGO 3-OUTER 1 DESC</GoodsDescription>\n" +
                    "         <GoodsClassification>\n" +
                    "          <Classification Type=\"WCO\">400690</Classification>\n" +
                    "         </GoodsClassification>\n" +
                    "         <GoodsGrossWeight UOM=\"KGM\">18500.000</GoodsGrossWeight>\n" +
                    "         <GoodsGrossVolume UOM=\"MTQ\">25.0000</GoodsGrossVolume>\n" +
                    "         <GoodsReferences>\n" +
                    "          <Reference Type=\"BookingNumber\">Cargo 3-o3-bn</Reference>\n" +
                    "          <Reference Type=\"ConsigneeOrderNumber\">Cargo 3-o3-cn</Reference>\n" +
                    "         </GoodsReferences>\n" +
                    "         <PackageMarks>\n" +
                    "          <Marks>CARGO 3-OUTER 1-MARKS 1</Marks>\n" +
                    "          <Marks>CARGO 3-OUTER 1-MARKS 2</Marks>\n" +
                    "          <Marks>CARGO 3-OUTER 1-MARKS 3</Marks>\n" +
                    "         </PackageMarks>\n" +
                    "         <SplitGoodsDetails>\n" +
                    "          <SplitGoods>\n" +
                    "           <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "           <PackageCount>12</PackageCount>\n" +
                    "           <GrossWeight UOM=\"KGM\">666.000</GrossWeight>\n" +
                    "           <GrossVolume UOM=\"MTQ\">777.0000</GrossVolume>\n" +
                    "          </SplitGoods>\n" +
                    "          <SplitGoods>\n" +
                    "           <EquipmentIdentifier>KKNU2222222</EquipmentIdentifier>\n" +
                    "           <PackageCount>13</PackageCount>\n" +
                    "           <GrossWeight UOM=\"KGM\">565.000</GrossWeight>\n" +
                    "           <GrossVolume UOM=\"MTQ\">545.0000</GrossVolume>\n" +
                    "          </SplitGoods>\n" +
                    "         </SplitGoodsDetails>\n" +
                    "        </PackageDetails>\n" +
                    "        <HouseBillDetails>\n" +
                    "         <HouseBillNumber>Cargo 3-o3-bh</HouseBillNumber>\n" +
                    "         <CarrierBookingNumber>Cargo 3-o3-bn</CarrierBookingNumber>\n" +
                    "         <ComplianceDetails>\n" +
                    "          <ManifestFilingStatus>\n" +
                    "           <Filer>Carrier</Filer>\n" +
                    "           <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "          </ManifestFilingStatus>\n" +
                    "          <ManifestFilingStatus>\n" +
                    "           <Filer>NotCarrier</Filer>\n" +
                    "           <FilerID>CA20</FilerID>\n" +
                    "           <FilingCountry Type=\"ISO\">CA</FilingCountry>\n" +
                    "          </ManifestFilingStatus>\n" +
                    "         </ComplianceDetails>\n" +
                    "        </HouseBillDetails>\n" +
                    "        <InnerPackage>\n" +
                    "         <PackageDetails>\n" +
                    "          <PackageCount>1000</PackageCount>\n" +
                    "          <PackageType Code=\"PP\">Pieces</PackageType>\n" +
                    "          <GoodsDescription>CARGO 3 - INNER 1 DESC</GoodsDescription>\n" +
                    "          <GoodsClassification>\n" +
                    "           <Classification Type=\"WCO\">400690</Classification>\n" +
                    "          </GoodsClassification>\n" +
                    "          <GoodsGrossWeight UOM=\"KGM\">18500.000</GoodsGrossWeight>\n" +
                    "          <GoodsGrossVolume UOM=\"MTQ\">25.0000</GoodsGrossVolume>\n" +
                    "          <GoodsReferences>\n" +
                    "           <Reference Type=\"BookingNumber\">Cargo 3-o3-i1-bn</Reference>\n" +
                    "           <Reference Type=\"ConsigneeOrderNumber\">Cargo 3-o3-i1-cn</Reference>\n" +
                    "          </GoodsReferences>\n" +
                    "          <PackageMarks>\n" +
                    "           <Marks>CARGO 3-INNER 1 MARKS 1</Marks>\n" +
                    "           <Marks>CARGO 3-INNER 1 MARKS 2</Marks>\n" +
                    "           <Marks>CARGO 3-INNER 1 MARKS 3</Marks>\n" +
                    "          </PackageMarks>\n" +
                    "          <SplitGoodsDetails>\n" +
                    "           <SplitGoods>\n" +
                    "            <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "            <PackageCount>14</PackageCount>\n" +
                    "            <GrossWeight UOM=\"KGM\">444.000</GrossWeight>\n" +
                    "            <GrossVolume UOM=\"MTQ\">555.0000</GrossVolume>\n" +
                    "           </SplitGoods>\n" +
                    "           <SplitGoods>\n" +
                    "            <EquipmentIdentifier>KKNU2222222</EquipmentIdentifier>\n" +
                    "            <PackageCount>15</PackageCount>\n" +
                    "            <GrossWeight UOM=\"KGM\">878.000</GrossWeight>\n" +
                    "            <GrossVolume UOM=\"MTQ\">787.0000</GrossVolume>\n" +
                    "           </SplitGoods>\n" +
                    "          </SplitGoodsDetails>\n" +
                    "          <HazardousDetails>\n" +
                    "           <HazardousGoods>\n" +
                    "            <IMOClassCode>3.2</IMOClassCode>\n" +
                    "            <IMDGPageNumber>456</IMDGPageNumber>\n" +
                    "            <PackingGroupCode>MediumDanger</PackingGroupCode>\n" +
                    "            <UNDGNumber>4056</UNDGNumber>\n" +
                    "            <ProperShippingName>HAZARDOUS SHIPPING NAME</ProperShippingName>\n" +
                    "            <FlashpointTemperature UOM=\"FAH\">98</FlashpointTemperature>\n" +
                    "            <EMSNumber>EMSNBR</EMSNumber>\n" +
                    "            <PlacardInformation>Specific Comments</PlacardInformation>\n" +
                    "            <HazardousGoodsComments>General HAZARDOUS Comments\n" +
                    "            </HazardousGoodsComments>\n" +
                    "            <Contacts>\n" +
                    "             <Contact>\n" +
                    "              <Name>HAZARDOUS CONTACT NAME</Name>\n" +
                    "              <Phone>800 555-7777</Phone>\n" +
                    "             </Contact>\n" +
                    "            </Contacts>\n" +
                    "           </HazardousGoods>\n" +
                    "          </HazardousDetails>\n" +
                    "         </PackageDetails>\n" +
                    "         <HouseBillDetails>\n" +
                    "          <HouseBillNumber>Cargo 3-o3-i1-bh</HouseBillNumber>\n" +
                    "          <CarrierBookingNumber>Cargo 3-o3-i1-bn</CarrierBookingNumber>\n" +
                    "          <ComplianceDetails>\n" +
                    "           <ManifestFilingStatus>\n" +
                    "            <Filer>Carrier</Filer>\n" +
                    "            <FilingCountry Type=\"ISO\">US</FilingCountry>\n" +
                    "           </ManifestFilingStatus>\n" +
                    "           <ManifestFilingStatus>\n" +
                    "            <Filer>NotCarrier</Filer>\n" +
                    "            <FilerID>CA20</FilerID>\n" +
                    "            <FilingCountry Type=\"ISO\">CA</FilingCountry>\n" +
                    "           </ManifestFilingStatus>\n" +
                    "          </ComplianceDetails>\n" +
                    "         </HouseBillDetails>\n" +
                    "        </InnerPackage>\n" +
                    "       </OuterPackage>\n" +
                    "      </CargoLine>\n" +
                    "     </Cargo>\n" +
                    "     <Equipments>\n" +
                    "      <Equipment>\n" +
                    "       <EquipmentIdentifier>KKNU1111111</EquipmentIdentifier>\n" +
                    "       <EquipmentSizeType>\n" +
                    "        <Code Type=\"ISO\">22G0</Code>\n" +
                    "        <Description>20 Standard Dry (22G0)</Description>\n" +
                    "       </EquipmentSizeType>\n" +
                    "       <EquipmentSupplier>CarrierSupplied</EquipmentSupplier>\n" +
                    "       <EquipmentTareWeight UOM=\"KGM\">10500.000</EquipmentTareWeight>\n" +
                    "       <EquipmentGrossWeight UOM=\"KGM\">12500.000</EquipmentGrossWeight>\n" +
                    "       <EquipmentGrossVolume UOM=\"MTQ\">18.0000</EquipmentGrossVolume>\n" +
                    "       <EquipmentSeals>\n" +
                    "        <EquipmentSeal SealingParty=\"Veterinary\">111</EquipmentSeal>\n" +
                    "        <EquipmentSeal SealingParty=\"Carrier\">222</EquipmentSeal>\n" +
                    "        <EquipmentSeal SealingParty=\"Customs\">333</EquipmentSeal>\n" +
                    "        <EquipmentSeal SealingParty=\"Shipper\">444</EquipmentSeal>\n" +
                    "        <EquipmentSeal SealingParty=\"TerminalOperator\">555</EquipmentSeal>\n" +
                    "       </EquipmentSeals>\n" +
                    "       <EquipmentReferences>\n" +
                    "        <Reference Type=\"CustomsReleaseCode\">Ref 2</Reference>\n" +
                    "       </EquipmentReferences>\n" +
                    "       <Comments>\n" +
                    "        <Comment Type=\"EquipmentComments\">EQUIPMENT COMMENTS</Comment>\n" +
                    "       </Comments>\n" +
                    "       <EquipmentLocations>\n" +
                    "        <Location>\n" +
                    "         <LocationType>ContainerStuffingLocation</LocationType>\n" +
                    "         <Location>\n" +
                    "          <LocationIdentifier Type=\"UNLOC\">DEHAM</LocationIdentifier>\n" +
                    "          <City>HAMBURG</City>\n" +
                    "          <Country Type=\"ISO\">DE</Country>\n" +
                    "          <LocationSystemLiteral>HAMBURG,HAMBURG,GERMANY</LocationSystemLiteral>\n" +
                    "         </Location>\n" +
                    "        </Location>\n" +
                    "       </EquipmentLocations>\n" +
                    "      </Equipment>\n" +
                    "      <Equipment>\n" +
                    "       <EquipmentIdentifier>KKNU2222222</EquipmentIdentifier>\n" +
                    "       <EquipmentSizeType>\n" +
                    "        <Code Type=\"ISO\">42R1</Code>\n" +
                    "        <Description>40 Reefer</Description>\n" +
                    "       </EquipmentSizeType>\n" +
                    "       <EquipmentSupplier>ShipperSupplied</EquipmentSupplier>\n" +
                    "       <EquipmentTareWeight UOM=\"KGM\">10000.000</EquipmentTareWeight>\n" +
                    "       <EquipmentGrossWeight UOM=\"KGM\">18500.000</EquipmentGrossWeight>\n" +
                    "       <EquipmentGrossVolume UOM=\"MTQ\">25.0000</EquipmentGrossVolume>\n" +
                    "       <EquipmentSeals>\n" +
                    "        <EquipmentSeal SealingParty=\"Shipper\">787</EquipmentSeal>\n" +
                    "       </EquipmentSeals>\n" +
                    "       <EquipmentReferences>\n" +
                    "        <Reference Type=\"CustomsReleaseCode\">CUSTOMS RELEASE CODE-01</Reference>\n" +
                    "       </EquipmentReferences>\n" +
                    "       <Comments>\n" +
                    "        <Comment Type=\"EquipmentComments\">EQUIPMENT COMMENTS</Comment>\n" +
                    "       </Comments>\n" +
                    "       <EquipmentLocations>\n" +
                    "        <Location>\n" +
                    "         <LocationType>ContainerStuffingLocation</LocationType>\n" +
                    "         <Location>\n" +
                    "          <LocationIdentifier Type=\"UNLOC\">DEHAM</LocationIdentifier>\n" +
                    "          <City>DE</City>\n" +
                    "          <LocationSystemLiteral>HAMBURG,HAMBURG,GERMANY</LocationSystemLiteral>\n" +
                    "         </Location>\n" +
                    "        </Location>\n" +
                    "       </EquipmentLocations>\n" +
                    "       <ReeferDetails>\n" +
                    "        <InactiveReeferIndicator>False</InactiveReeferIndicator>\n" +
                    "        <Temperature UOM=\"CEL\">-3</Temperature>\n" +
                    "        <AirFlow UOM=\"CBM\">10.000</AirFlow>\n" +
                    "        <TemperatureControlInstructions>TEMP COMMENTS</TemperatureControlInstructions>\n" +
                    "       </ReeferDetails>\n" +
                    "      </Equipment>\n" +
                    "     </Equipments>\n" +
                    "    </Details>\n" +
                    "   </Content>\n" +
                    "  </Transaction>\n" +
                    " </Transactions>\n" +
                    "</ns2:ExportSIPartInt>";
    private ExportSIPartInt exportSIPartInt;
    private CanonicalBuilder canonicalBuilder;
    private ObjectMapper mapper = new XmlMapper();

    public CanonicalBuilderTest() throws Exception {
        AnnotationIntrospector introspector =
                new JakartaXmlBindAnnotationIntrospector(mapper.getTypeFactory());
        mapper.setAnnotationIntrospector(introspector);

        JakartaXmlBindAnnotationModule module = new JakartaXmlBindAnnotationModule();
        mapper.registerModule(module);

    }

    @Before
    public void setUp() throws Exception {
        exportSIPartInt = mapper.readValue(XML_SOURCE_PART_1, ExportSIPartInt.class);
        canonicalBuilder = new CanonicalBuilder();
    }


    @Test
    public void buildContract() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertEquals(siContract.getChannel(), Channel.WEB);
    }

    @Test
    public void buildContractAsString() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        String siContract = canonicalBuilder.buildContractAsString(exportSIPartInt, validateSI, csiBuilderVO);
        assertTrue(siContract.contains(Channel.WEB.name()));
    }

    private ValidateSI createValidateSI() {
        ValidateSITransactionType validateSITransactionType = new ValidateSITransactionType();
        validateSITransactionType.setChannel(ChannelTypeValues.I_ACT);
        List<ValidateSITransactionType> transactions = List.of(validateSITransactionType);

        ValidateSIIPayloadBodyType.Transactions validateSIIPayloadBodyTypeTransactions = mock(ValidateSIIPayloadBodyType.Transactions.class);
        ValidateSIIPayloadBodyType body = new ValidateSIIPayloadBodyType();
        body.setTransactions(validateSIIPayloadBodyTypeTransactions);

        ValidateSI validateSI = new ValidateSI();
        validateSI.setIPayloadBody(body);
        when(validateSIIPayloadBodyTypeTransactions.getTransaction()).thenReturn(transactions);

        return validateSI;
    }

    private CSIBuilderVO createCSIBuilderVO() {
        CSIReportDetails reportDetails = new CSIReportDetails();

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);
        return csiBuilderVO;
    }

    // Tests for different Channel types
    @Test
    public void buildContract_WithChannelILink_ShouldSetChannelEdi() throws Exception {
        ValidateSI validateSI = createValidateSIWithChannel(ChannelTypeValues.I_LINK);
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertEquals(Channel.EDI, siContract.getChannel());
    }

    @Test
    public void buildContract_WithChannelIDesktop_ShouldSetChannelDesktop() throws Exception {
        ValidateSI validateSI = createValidateSIWithChannel(ChannelTypeValues.I_DESKTOP);
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertEquals(Channel.DESKTOP, siContract.getChannel());
    }

    @Test
    public void buildContract_WithChannelIWebservice_ShouldSetChannelApi() throws Exception {
        ValidateSI validateSI = createValidateSIWithChannel(ChannelTypeValues.I_WEBSERVICE);
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertEquals(Channel.API, siContract.getChannel());
    }

    private ValidateSI createValidateSIWithChannel(ChannelTypeValues channelType) {
        ValidateSITransactionType validateSITransactionType = new ValidateSITransactionType();
        validateSITransactionType.setChannel(channelType);
        List<ValidateSITransactionType> transactions = List.of(validateSITransactionType);

        ValidateSIIPayloadBodyType.Transactions validateSIIPayloadBodyTypeTransactions = mock(ValidateSIIPayloadBodyType.Transactions.class);
        ValidateSIIPayloadBodyType body = new ValidateSIIPayloadBodyType();
        body.setTransactions(validateSIIPayloadBodyTypeTransactions);

        ValidateSI validateSI = new ValidateSI();
        validateSI.setIPayloadBody(body);
        when(validateSIIPayloadBodyTypeTransactions.getTransaction()).thenReturn(transactions);

        return validateSI;
    }

    // Tests for IllegalArgumentException scenarios
    @Test(expected = IllegalArgumentException.class)
    public void buildContract_WithNullExportSIPartInt_ShouldThrowException() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        canonicalBuilder.buildContract(null, validateSI, csiBuilderVO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildContract_WithNullValidateSI_ShouldThrowException() throws Exception {
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        canonicalBuilder.buildContract(exportSIPartInt, null, csiBuilderVO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildContract_WithNullCSIBuilderVO_ShouldThrowException() throws Exception {
        ValidateSI validateSI = createValidateSI();
        canonicalBuilder.buildContract(exportSIPartInt, validateSI, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildContract_WithNullReportDetails_ShouldThrowException() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(null);
        canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildContract_WithNullPayloadBody_ShouldThrowException() throws Exception {
        ValidateSI validateSI = new ValidateSI();
        validateSI.setIPayloadBody(null);
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildContract_WithNullTransactions_ShouldThrowException() throws Exception {
        ValidateSI validateSI = new ValidateSI();
        ValidateSIIPayloadBodyType body = new ValidateSIIPayloadBodyType();
        body.setTransactions(null);
        validateSI.setIPayloadBody(body);
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildContract_WithEmptyTransactionsList_ShouldThrowException() throws Exception {
        ValidateSIIPayloadBodyType.Transactions validateSIIPayloadBodyTypeTransactions = mock(ValidateSIIPayloadBodyType.Transactions.class);
        ValidateSIIPayloadBodyType body = new ValidateSIIPayloadBodyType();
        body.setTransactions(validateSIIPayloadBodyTypeTransactions);

        ValidateSI validateSI = new ValidateSI();
        validateSI.setIPayloadBody(body);
        when(validateSIIPayloadBodyTypeTransactions.getTransaction()).thenReturn(new ArrayList<>());

        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildContract_WithNullTransactionInList_ShouldThrowException() throws Exception {
        List<ValidateSITransactionType> transactions = new ArrayList<>();
        transactions.add(null);

        ValidateSIIPayloadBodyType.Transactions validateSIIPayloadBodyTypeTransactions = mock(ValidateSIIPayloadBodyType.Transactions.class);
        ValidateSIIPayloadBodyType body = new ValidateSIIPayloadBodyType();
        body.setTransactions(validateSIIPayloadBodyTypeTransactions);

        ValidateSI validateSI = new ValidateSI();
        validateSI.setIPayloadBody(body);
        when(validateSIIPayloadBodyTypeTransactions.getTransaction()).thenReturn(transactions);

        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
    }

    // Tests for setDataSource with actual data source values
    @Test
    public void buildContract_WithDataSourceGEN2_ShouldSetDataSource() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setDataSource("GEN2");

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getDataSource());
    }

    @Test
    public void buildContract_WithDataSourceLEGACY_ShouldSetDataSource() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setDataSource("LEGACY");

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getDataSource());
    }

    @Test
    public void buildContract_WithNullDataSource_ShouldNotSetDataSource() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setDataSource(null);

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNull(siContract.getDataSource());
    }

    @Test
    public void buildContract_WithEmptyDataSource_ShouldNotSetDataSource() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setDataSource("");

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNull(siContract.getDataSource());
    }

    // Tests for setShipmentId
    @Test
    public void buildContract_WithShipmentId_ShouldSetShipmentId() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setShipmentId("SHIP123");

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertEquals("SHIP123", siContract.getShipmentId());
    }

    @Test
    public void buildContract_WithNullShipmentId_ShouldHaveNullShipmentId() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setShipmentId(null);

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNull(siContract.getShipmentId());
    }

    // Tests for setIssueDate
    @Test
    public void buildContract_WithIssueDateAndFormat_ShouldSetIssueDate() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setIssueDatetime("20200408");
        reportDetails.setIssueDatetimeFormat("CCYYMMDD");

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getIssueDatetime());
    }

    @Test
    public void buildContract_WithNullIssueDatetime_ShouldNotSetIssueDate() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setIssueDatetime(null);
        reportDetails.setIssueDatetimeFormat("CCYYMMDD");

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNull(siContract.getIssueDatetime());
    }

    @Test
    public void buildContract_WithEmptyIssueDatetime_ShouldNotSetIssueDate() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setIssueDatetime("");
        reportDetails.setIssueDatetimeFormat("CCYYMMDD");

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNull(siContract.getIssueDatetime());
    }

    @Test
    public void buildContract_WithNullIssueDatetimeFormat_ShouldNotSetIssueDate() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setIssueDatetime("20200408");
        reportDetails.setIssueDatetimeFormat(null);

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNull(siContract.getIssueDatetime());
    }

    @Test
    public void buildContract_WithEmptyIssueDatetimeFormat_ShouldNotSetIssueDate() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setIssueDatetime("20200408");
        reportDetails.setIssueDatetimeFormat("");

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNull(siContract.getIssueDatetime());
    }

    // Tests for setAdditionalDetails with subscription details
    @Test
    public void buildContract_WithSubscriptionDetail_ShouldSetSubscriptionDetail() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setRoutingInstructions("Route via West Coast");
        reportDetails.setCreationMethod("API");
        reportDetails.setProductVersion("1.0");
        reportDetails.setTransactionFormat("XML");
        reportDetails.setTransactionFormatVersion("2.0");
        reportDetails.setTransactionVersion("3");

        CSISubscriptionDetail subscriptionDetail = new CSISubscriptionDetail();
        subscriptionDetail.setId("SUB123");
        subscriptionDetail.setInttraCompanyId("COMP456");
        subscriptionDetail.setInttraCompanyName("Test Company");
        subscriptionDetail.setSenderDetail("Sender Detail");
        subscriptionDetail.setSenderEdiId("EDI789");
        reportDetails.setCsiSubscriptionDetail(subscriptionDetail);

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);

        assertNotNull(siContract.getAdditionalDetails());
        assertEquals("Route via West Coast", siContract.getAdditionalDetails().getRoutingInstructions());
        assertEquals("API", siContract.getAdditionalDetails().getCreationMethod());
        assertEquals("1.0", siContract.getAdditionalDetails().getProductVersion());
        assertEquals("XML", siContract.getAdditionalDetails().getTransactionFormat());
        assertEquals("2.0", siContract.getAdditionalDetails().getTransactionFormatVersion());
        assertEquals("3", siContract.getAdditionalDetails().getTransactionVersion());

        assertNotNull(siContract.getAdditionalDetails().getSubscriptionDetail());
        assertEquals("SUB123", siContract.getAdditionalDetails().getSubscriptionDetail().getId());
        assertEquals("COMP456", siContract.getAdditionalDetails().getSubscriptionDetail().getInttraCompanyId());
        assertEquals("Test Company", siContract.getAdditionalDetails().getSubscriptionDetail().getInttraCompanyName());
        assertEquals("Sender Detail", siContract.getAdditionalDetails().getSubscriptionDetail().getSenderDetail());
        assertEquals("EDI789", siContract.getAdditionalDetails().getSubscriptionDetail().getSenderEdiId());
    }

    @Test
    public void buildContract_WithNullSubscriptionDetail_ShouldNotSetSubscriptionDetail() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIReportDetails reportDetails = new CSIReportDetails();
        reportDetails.setCsiSubscriptionDetail(null);

        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setReportDetails(reportDetails);

        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);

        assertNotNull(siContract.getAdditionalDetails());
        assertNull(siContract.getAdditionalDetails().getSubscriptionDetail());
    }

    // Tests for contract general verification
    @Test
    public void buildContract_ShouldSetSIType() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getSiType());
    }

    @Test
    public void buildContract_ShouldSetIdentifiers() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getInttraReference());
    }

    @Test
    public void buildContract_ShouldSetParties() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getParties());
        assertFalse(siContract.getParties().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetTransport() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getTransport());
    }

    @Test
    public void buildContract_ShouldSetCargo() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getCargo());
        assertFalse(siContract.getCargo().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetEquipment() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getEquipment());
        assertFalse(siContract.getEquipment().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetCharges() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getCharges());
        assertFalse(siContract.getCharges().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetComments() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getComments());
        assertFalse(siContract.getComments().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetControlTotals() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getControlTotal());
    }

    @Test
    public void buildContract_ShouldSetMoveType() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getMoveType());
    }

    @Test
    public void buildContract_ShouldSetServiceType() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getServiceType());
    }

    @Test
    public void buildContract_ShouldSetTransactionLocations() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getTransactionLocations());
        assertFalse(siContract.getTransactionLocations().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetReferences() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getReferences());
        assertFalse(siContract.getReferences().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetBillOfLadingClauses() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getBillOfLadingClauses());
        assertFalse(siContract.getBillOfLadingClauses().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetComplianceDetails() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getManifestFilingDetails());
        assertFalse(siContract.getManifestFilingDetails().isEmpty());
    }

    @Test
    public void buildContract_ShouldSetShipmentDeclaredValue() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        SIContract siContract = canonicalBuilder.buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        assertNotNull(siContract.getShipmentDeclaredValue());
    }

    @Test
    public void buildContractAsString_ShouldContainSIType() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        String siContractJson = canonicalBuilder.buildContractAsString(exportSIPartInt, validateSI, csiBuilderVO);
        assertTrue(siContractJson.contains("siType"));
    }

    @Test
    public void buildContractAsString_ShouldContainParties() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        String siContractJson = canonicalBuilder.buildContractAsString(exportSIPartInt, validateSI, csiBuilderVO);
        assertTrue(siContractJson.contains("parties"));
    }

    @Test
    public void buildContractAsString_ShouldContainEquipment() throws Exception {
        ValidateSI validateSI = createValidateSI();
        CSIBuilderVO csiBuilderVO = createCSIBuilderVO();
        String siContractJson = canonicalBuilder.buildContractAsString(exportSIPartInt, validateSI, csiBuilderVO);
        assertTrue(siContractJson.contains("equipment"));
    }
}