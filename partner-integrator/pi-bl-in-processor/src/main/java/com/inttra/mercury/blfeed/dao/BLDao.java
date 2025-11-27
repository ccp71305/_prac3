package com.inttra.mercury.blfeed.dao;

import com.google.inject.Inject;
import com.inttra.mercury.blfeed.model.AirFlow;
import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.blfeed.model.Charge;
import com.inttra.mercury.blfeed.model.ChargeLocation;
import com.inttra.mercury.blfeed.model.ChargeReference;
import com.inttra.mercury.blfeed.model.Contact;
import com.inttra.mercury.blfeed.model.ContainerSeal;
import com.inttra.mercury.blfeed.model.Country;
import com.inttra.mercury.blfeed.model.DangerousGoods;
import com.inttra.mercury.blfeed.model.Equipment;
import com.inttra.mercury.blfeed.model.EquipmentReference;
import com.inttra.mercury.blfeed.model.GoodsClassification;
import com.inttra.mercury.blfeed.model.GoodsReference;
import com.inttra.mercury.blfeed.model.Location;
import com.inttra.mercury.blfeed.model.LocationDate;
import com.inttra.mercury.blfeed.model.PackageDetails;
import com.inttra.mercury.blfeed.model.Reference;
import com.inttra.mercury.blfeed.model.SplitGoodsDetails;
import com.inttra.mercury.blfeed.model.Temperature;
import com.inttra.mercury.blfeed.model.TransactionParty;
import com.inttra.mercury.blfeed.model.Transport;
import com.inttra.mercury.blfeed.model.Volume;
import com.inttra.mercury.blfeed.model.Weight;
import com.inttra.mercury.blfeed.model.types.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.Handle;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class BLDao {
    private final Jdbi jdbi;

    @Inject
    public BLDao(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    public BLContract loadBL(String blId) {
        BLContract blContract = new BLContract();
        blContract.setVersionId(blId);
        setDocumentType(blContract);
        setHeaderValues(blContract);
        setReferences(blContract);
        setParties(blContract);
        setTransports(blContract);
        setLocations(blContract);
        setLineItems(blContract);
        setContainers(blContract);
        return blContract;
    }

    private void setHeaderValues(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int statusId = resultSet.getInt("status_id");
                blContract.setState(State.fromValue(statusId));
                blContract.setChannel(Channel.EDI);
                blContract.setShipmentId(resultSet.getString("shipment_id"));
                com.inttra.mercury.blfeed.model.Date date = new com.inttra.mercury.blfeed.model.Date();
                date.setDateValue(resultSet.getString("creation_date"));
                date.setDateFormat(DateFormat.CCYYMMDDHHMMSS);
                blContract.setCreationDate(date);
                if(resultSet.getInt("service_type_id") != 0)
                    blContract.setServiceType(ServiceType.fromValue(resultSet.getInt("service_type_id")));
                blContract.setDeclaredValue(resultSet.getString("declared_value"));
                if(resultSet.getInt("move_type_id") != 0)
                    blContract.setMoveType(MoveType.fromValue(resultSet.getInt("move_type_id")));
                blContract.setVersionId(resultSet.getString("si_id"));
                blContract.setInttraReference(resultSet.getString("original_si_id"));
                if (resultSet.getString("comments") != null) {
                    String[] comments = resultSet.getString("comments").split("\r");
                    blContract.setGeneralComments(new ArrayList<>(Arrays.asList(comments)));
                }
                setBLDates(blContract);
                setSummary(blContract, resultSet.getInt("summary_id"));
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setBLDates(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.BL_DATE);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int dateTypeId = resultSet.getInt("date_type_id");
                int dateFormatId = resultSet.getInt("date_format_id");
                com.inttra.mercury.blfeed.model.Date date = new com.inttra.mercury.blfeed.model.Date();
                date.setDateValue(resultSet.getString("bl_date"));
                if (dateFormatId == 1) {
                    date.setDateFormat(DateFormat.CCYYMMDD);
                } else if (dateFormatId == 2) {
                    date.setDateFormat(DateFormat.CCYYMMDDHHMM);
                } else {
                    date.setDateFormat(DateFormat.CCYYMMDDHHMMSS);
                }
                if (dateTypeId == 1) {
                    blContract.setReceivedForShipmentDate(date);
                } else {
                    blContract.setShippedOnBoardDate(date);
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setSummary(BLContract blContract, int summaryId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_SUMMARY);
            preparedStatement.setInt(1, summaryId);
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                if (resultSet.getInt("total_weight_uom_id") != 0)
                    blContract.setTotalGrossWeight(new Weight(WeightType.fromValue(resultSet.getInt("total_weight_uom_id")),
                            resultSet.getString("total_weight")));

                if (resultSet.getInt("total_volume_uom_id") != 0)
                    blContract.setTotalGrossVolume(new Volume(VolumeType.fromValue(resultSet.getInt("total_volume_uom_id")),
                            resultSet.getString("total_volume")));

                if (resultSet.getBigDecimal("total_container_count") != null)
                    blContract.setTotalEquipmentCount(resultSet.getBigDecimal("total_container_count").toBigInteger());

                if (resultSet.getBigDecimal("total_package_count") != null)
                    blContract.setTotalPackageCount(resultSet.getBigDecimal("total_package_count").toBigInteger());
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setReferences(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_REFERENCE);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();
            List<Reference> references = new ArrayList<>();
            while (resultSet.next()) {
                String value = resultSet.getString("value");
                int refTypeId = resultSet.getInt("reference_type_id");
                ReferenceType refType;
                if (refTypeId == 28) {
                    refType = ReferenceType.INTTRASINumber;
                } else {
                    refType = ReferenceType.fromValue(refTypeId);
                }
                Date issueDate = resultSet.getDate("issuance_date");
                Date expiryDate = resultSet.getDate("expiration_date");
                Reference siReference = new Reference(refType, value, DateFormat.CCYYMMDD,
                        issueDate != null ? issueDate.toString() : "",
                        expiryDate != null ? expiryDate.toString() : "");
                references.add(siReference);
            }
            blContract.setReferences(references);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setParties(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.BL_COMPANY);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();
            List<TransactionParty> transactionParties = new ArrayList<>();

            while (resultSet.next()) {
                int companyTypeId = resultSet.getInt("company_type_id");
                TransactionParty party = new TransactionParty();
                if(companyTypeId != 0)
                    if (companyTypeId == 28) {
                        party.setPartyRole(CompanyPartyType.BillOfLadingRecipient);
                    }
                else {
                        party.setPartyRole(CompanyPartyType.fromValue(companyTypeId));
                    }
                    party.setPartyRole(CompanyPartyType.fromValue(companyTypeId));
                party.setPartyINTTRACompanyId(resultSet.getString("es_company_id"));
                party.setPartyName(resultSet.getString("company_name"));
                party.setAddress(resultSet.getString("address"));
                transactionParties.add(party);
                String cmpId = resultSet.getString("company_id");
                setCompanyContacts(party, cmpId);
                setPartyCharges(party, cmpId);
            }
            blContract.setParties(transactionParties);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setCompanyContacts(TransactionParty party, String companyId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            List<Contact> contacts = new ArrayList<>();
            preparedStatement = conn.prepareStatement(SQL.BL_COMPANY_CONTACT);
            preparedStatement.setString(1, companyId);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Contact contact = new Contact();
                contact.setName(resultSet.getString("contact_name"));
                int companyContactTypeId = resultSet.getInt("company_contact_type_id");
                if(companyContactTypeId != 0)
                    contact.setContactType(ContactType.fromValue(companyContactTypeId));
                String cmpContactId = resultSet.getString("company_contact_id");
                setCommunication(contact, cmpContactId);
                contacts.add(contact);
            }
            party.setContacts(contacts);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setCommunication(Contact contact, String companyContactId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.BL_COMPANY_COMMUNICATION);
            preparedStatement.setString(1, companyContactId);
            resultSet = preparedStatement.executeQuery();
            List<String> telephone = new ArrayList<>();
            List<String> fax = new ArrayList<>();
            List<String> email = new ArrayList<>();
            while (resultSet.next()) {
                if (resultSet.getInt("communication_type_id") == 1) {
                    telephone.add(resultSet.getString("details"));
                } else if (resultSet.getInt("communication_type_id") == 2) {
                    fax.add(resultSet.getString("details"));
                } else {
                    email.add(resultSet.getString("details"));
                }
            }
            contact.setEmails(email);
            contact.setFaxes(fax);
            contact.setPhones(telephone);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setLineItems(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_LINE_ITEM);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();
            ArrayList<PackageDetails> packageDetailList = new ArrayList<>();
            Map<Integer, PackageDetails> map = new HashMap<>();
            while (resultSet.next()) {
                PackageDetails packageDetails = new PackageDetails();
                packageDetails.setLineNumber(resultSet.getInt("sequence"));
                int packageLevelTypeId = resultSet.getInt("package_level_type_id");
                if(packageLevelTypeId != 0)
                    packageDetails.setPackageType(PackageType.fromValue(packageLevelTypeId));
                if (packageDetails.getPackageType() == PackageType.OUTER) {
                    packageDetails.setCount(resultSet.getInt("package_count"));
                    packageDetails.setTypeCode(resultSet.getString("description"));
                    packageDetails.setTypeDescription(resultSet.getString("package_type_description"));
                } else if (packageDetails.getPackageType() == PackageType.INNER) {
                    packageDetails.setInCount(resultSet.getInt("package_count"));
                    packageDetails.setInTypeCode(resultSet.getString("description"));
                    packageDetails.setInTypeDescription(resultSet.getString("package_type_description"));
                    PackageDetails outerPackage = map.get(resultSet.getInt("parent_line_item_id"));
                    packageDetails.setCount(outerPackage.getCount());
                    packageDetails.setTypeCode(outerPackage.getTypeCode());
                    packageDetails.setTypeDescription(outerPackage.getTypeDescription());
                } else if (packageDetails.getPackageType() == PackageType.INNERINNER) {
                    packageDetails.setInInCount(resultSet.getInt("package_count"));
                    packageDetails.setInInTypeCode(resultSet.getString("description"));
                    packageDetails.setInInTypeDescription(resultSet.getString("package_type_description"));
                    PackageDetails outerPackage = map.get(resultSet.getInt("overall_line_item_id"));
                    packageDetails.setCount(outerPackage.getCount());
                    packageDetails.setTypeCode(outerPackage.getTypeCode());
                    packageDetails.setTypeDescription(outerPackage.getTypeDescription());
                    PackageDetails innerPackage = map.get(resultSet.getInt("parent_line_item_id"));
                    packageDetails.setInCount(innerPackage.getCount());
                    packageDetails.setInTypeCode(innerPackage.getTypeCode());
                    packageDetails.setInTypeDescription(innerPackage.getTypeDescription());
                }
                packageDetails.setMarks(Collections.singletonList(resultSet.getString("marks_and_numbers")));
                packageDetails.setGoodsDescription(resultSet.getString("cargo_description"));
                setGoodsClassifications(packageDetails, resultSet.getInt("line_item_id"));
                setLineItemMea(resultSet.getInt("line_item_id"), packageDetails);
                setSplitGoodDetails(resultSet.getInt("line_item_id"), packageDetails);
                setPackageReferences(packageDetails, resultSet.getInt("line_item_id"));
                setPackageDangerousGoods(packageDetails, resultSet.getInt("line_item_id"));
                packageDetailList.add(packageDetails);
                map.put(packageDetails.getLineNumber(), packageDetails);
            }
            blContract.setPackageDetails(packageDetailList);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setEquipmentMea(Equipment equipment, String containerId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_CONTAINER_MEA);
            preparedStatement.setString(1, containerId);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int containerMeaTypeId = resultSet.getInt("container_mea_type_id");
                int uomCategoryValueId = resultSet.getInt("uom_category_value_id");
                String value = resultSet.getString("value");
                if(uomCategoryValueId != 0 ) {
                    if (containerMeaTypeId == 5) {
                        equipment.setNetWeight(new Weight(WeightType.fromValue(uomCategoryValueId), value));
                    } else if (containerMeaTypeId == 2) {
                        equipment.setNetVolume(new Volume(VolumeType.fromValue(uomCategoryValueId), value));
                    } else if (containerMeaTypeId == 3) {
                        equipment.setAirFlow(new AirFlow(AirFlowType.fromValue(uomCategoryValueId), Double.valueOf(value)));
                    } else if (containerMeaTypeId == 4) {
                        equipment.setTemperature(new Temperature(TemperatureType.fromValue(uomCategoryValueId), value));
                    }
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setContainers(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_CONTAINER);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();
            List<Equipment> equipments = new ArrayList<>();
            while (resultSet.next()) {
                Equipment equipment = new Equipment();
                String containerInitial = resultSet.getString("container_initial");
                String containerNumber = resultSet.getString("container_number");
                if (StringUtils.isNotBlank(containerInitial)) {
                    equipment.setContainerNumber(containerInitial+containerNumber);
                } else {
                    equipment.setContainerNumber(containerNumber);
                }
                equipment.setContainerProfileCode(resultSet.getString("container_profile_code"));
                int suppliedType = resultSet.getInt("container_supplier_type_id");
                if (suppliedType == 1)
                    equipment.setSupplierType("ShipperSupplied");
                else
                    equipment.setSupplierType("CarrierSupplied");
                equipment.setNonActiveReefer(resultSet.getString("reefer_ind") != null);
                setContainerReferences(equipment, resultSet.getString("container_id"));
                setContainerSeals(equipment, resultSet.getString("container_id"));
                setEquipmentMea(equipment, resultSet.getString("container_id"));
                setDangerousGoods(equipment, resultSet.getString("container_id"));
                equipments.add(equipment);
            }
            blContract.setEquipments(equipments);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setPartyCharges(TransactionParty party, String companyId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.BL_PARTY_CHARGE);
            preparedStatement.setString(1, companyId);
            resultSet = preparedStatement.executeQuery();
            List<Charge> charges = new ArrayList<>();
            while (resultSet.next()) {
                Charge charge = new Charge();
                int freight_term_type_id = resultSet.getInt("freight_term_type_id");
                if(freight_term_type_id != 0)
                    charge.setPaymentTermType(PaymentTermType.fromValue(freight_term_type_id));
                charge.setChargeType(resultSet.getString("chargetype"));
                charge.setAmount(resultSet.getInt("amount"));
                charge.setCurrentType(resultSet.getString("currencycode"));
                setChargeLocation(charge, resultSet.getString("charge_id"));
                setChargeReference(charge, resultSet.getString("charge_id"));
                charges.add(charge);
            }
            party.setCharges(charges);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setChargeLocation(Charge charge, String chargeId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.BL_CHARGE_LOCATION);
            preparedStatement.setString(1, chargeId);
            resultSet = preparedStatement.executeQuery();
            List<ChargeLocation> chargeLocations = new ArrayList<>();
            while (resultSet.next()) {
                ChargeLocation chargeLocation = new ChargeLocation();
                chargeLocation.setIdentifierType(LocationIdentifierType.UNLOC);
                chargeLocation.setIdentifierValue(resultSet.getString("uncode"));
                chargeLocation.setCity(resultSet.getString("city"));
                Country country = new Country();
                if (resultSet.getString("country") != null) {
                    country.setCountryCodeType(CountryCodeType.ISO);
                    country.setCountryCodeValue(resultSet.getString("country"));
                    chargeLocation.setCountry(country);
                }
                chargeLocation.setSubdivision(resultSet.getString("subdivision"));
                chargeLocations.add(chargeLocation);
            }
            charge.setChargeLocations(chargeLocations);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setChargeReference(Charge charge, String chargeId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.BL_CHARGE_REFERENCE);
            preparedStatement.setString(1, chargeId);
            resultSet = preparedStatement.executeQuery();
            List<ChargeReference> chargeReferences = new ArrayList<>();
            while (resultSet.next()) {
                ChargeReference chargeReference = new ChargeReference();
                int chargeReferenceTypeId = resultSet.getInt("charge_reference_type_id");
                if(chargeReferenceTypeId != 0)
                    chargeReference.setReferenceType(ChargeReferenceType.fromValue(chargeReferenceTypeId));
                chargeReference.setValue(resultSet.getString("value"));
                chargeReferences.add(chargeReference);
            }
            charge.setChargeReferences(chargeReferences);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setTransports(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_TRANSPORTATION);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();
            List<Transport> transports = new ArrayList<>();
            while (resultSet.next()) {
                Transport transport = new Transport();
                transport.setCarrierScac(resultSet.getString("carrier_scac_code"));
                transport.setConveyanceNumber(resultSet.getString("conveyance_number"));
                transport.setVesselName(resultSet.getString("transport_name"));
                int transMeansTypeId = resultSet.getInt("transportation_means_type_id");
                if (transMeansTypeId != 0)
                    transport.setMeans(TransportMeansType.fromValue(transMeansTypeId));
                int transModeId = resultSet.getInt("transportation_mode_id");
                if(transModeId != 0)
                    transport.setMode(TransportModeType.fromValue(transModeId));
                transport.setServiceName(resultSet.getString("transportation_service"));
                transport.setCode(resultSet.getString("transport_code"));
                transport.setVesselFlagCountry(resultSet.getString("vessel_country_code"));
                int transTypeId = resultSet.getInt("transportation_type_id");
                if(transTypeId != 0)
                    transport.setStage(TransportStageType.fromValue(transTypeId));
                setTransportLocation(transport, resultSet.getInt("transportation_id"));
                transports.add(transport);
            }
            blContract.setTransports(transports);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setTransportLocation(Transport transport, int transportationId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_TRANS_LOCATION);
            preparedStatement.setInt(1, transportationId);
            resultSet = preparedStatement.executeQuery();
            List<Location> locations = buildLocations(resultSet);
            transport.setLocations(locations);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private List<Location> buildLocations(ResultSet resultSet) throws Exception {
        List<Location> locations = new ArrayList<>();

        while (resultSet.next()) {
            Location location = new Location();
            int type = resultSet.getInt("location_type_id");
            if(type != 0)
                location.setLocationType(LocationType.fromValue(type));
            location.setIdentifierType(LocationIdentifierType.UNLOC);
            location.setIdentifierValue(resultSet.getString("uncode"));
            location.setCity(resultSet.getString("city"));
            Country country = new Country();
            if (resultSet.getString("country") != null) {
                country.setCountryCodeType(CountryCodeType.ISO);
                country.setCountryCodeValue(resultSet.getString("country"));
                location.setCountry(country);
            }
            location.setSubdivision(resultSet.getString("sub_division_name"));
            location.setLocationDates(buildLocationDate(resultSet.getString("location_id")));
            locations.add(location);
        }
        return locations;
    }

    private void setLocations(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_LOCATION);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();
            List<Location> locations = buildLocations(resultSet);
            blContract.setTransactionLocations(locations);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private List<LocationDate> buildLocationDate(String locationId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        List<LocationDate> locationDates = new ArrayList<>();

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_LOCATION_DATE);
            preparedStatement.setString(1, locationId);
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                int locationDateTypeId = resultSet.getInt("location_date_type_id");
                if(locationDateTypeId != 0) {
                    LocationDate locationDate = new LocationDate(LocationDateType.fromValue(locationDateTypeId),
                            resultSet.getString("location_date"),
                            DateFormat.CCYYMMDD
                    );
                    locationDates.add(locationDate);
                }
            }
            return locationDates;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setLineItemMea(int lineItemId, PackageDetails packageDetails) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_LINE_ITEM_MEA);
            preparedStatement.setInt(1, lineItemId);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int lineItemMeaTypeId = resultSet.getInt("line_item_mea_type_id");
                int uomCatValueId = resultSet.getInt("uom_category_value_id");
                if(uomCatValueId != 0) {
                    if (lineItemMeaTypeId == 2) {
                        Volume vol = new Volume(VolumeType.fromValue(uomCatValueId),
                                resultSet.getString("value"));
                        packageDetails.setGoodsGrossVolume(vol);
                    } else if (lineItemMeaTypeId == 3) {
                        Weight weight = new Weight(WeightType.fromValue(uomCatValueId),
                                resultSet.getString("value"));
                        packageDetails.setGoodsGrossWeight(weight);
                    }
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setSplitGoodDetails(int lineItemId, PackageDetails pd) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_CONTAINER_LINE_ITEM);
            preparedStatement.setInt(1, lineItemId);
            resultSet = preparedStatement.executeQuery();
            List<SplitGoodsDetails> splitGoodsDetails = new ArrayList<>();
            while (resultSet.next()) {
                SplitGoodsDetails splitGoodsDetail = new SplitGoodsDetails();
                splitGoodsDetail.setEquipmentIdentifier(resultSet.getString("container_number"));
                splitGoodsDetail.setPackageCount(resultSet.getInt("package_count"));
                setSplitGoodsMea(resultSet.getInt("container_line_item_id"), splitGoodsDetail);
                splitGoodsDetails.add(splitGoodsDetail);
            }
            pd.setSplitGoodsDetailsList(splitGoodsDetails);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setSplitGoodsMea(int containerLineItemId, SplitGoodsDetails splitGoodsDetail) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_CONTAINER_LINE_ITEM_MEA);
            preparedStatement.setInt(1, containerLineItemId);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int lineItemMeaTypeId = resultSet.getInt("cont_line_item_mea_type_id");
                int uomCatValueId = resultSet.getInt("uom_category_value_id");
                if(uomCatValueId != 0) {
                    if (lineItemMeaTypeId == 2) {
                        Volume volume = new Volume(VolumeType.fromValue(uomCatValueId),
                                resultSet.getString("value"));
                        splitGoodsDetail.setGrossVolume(volume);
                    } else if (lineItemMeaTypeId == 3) {
                        Weight weight = new Weight(WeightType.fromValue(uomCatValueId),
                                resultSet.getString("value"));
                        splitGoodsDetail.setGrossWeight(weight);
                    }
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setPackageDangerousGoods(PackageDetails packageDetails, int lineItemId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_HAZMAT);
            preparedStatement.setInt(1, lineItemId);
            resultSet = preparedStatement.executeQuery();
            List<DangerousGoods> dangerousGoods = buildDangerousGoods(resultSet);
            packageDetails.setDangerousGoods(dangerousGoods);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setContainerReferences(Equipment equipment, String containerId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_CONTAINER_REFERENCE);
            preparedStatement.setString(1, containerId);
            resultSet = preparedStatement.executeQuery();
            List<EquipmentReference> references = new ArrayList<>();
            while (resultSet.next()) {
                EquipmentReference reference = new EquipmentReference();
                reference.setEquipmentReferenceValue(resultSet.getString("value"));
                int containerReferenceTypeId = resultSet.getInt("container_reference_type_id");
                if(containerReferenceTypeId != 0)
                    reference.setEquipmentReferenceType(EquipmentReferenceType.fromValue(containerReferenceTypeId));
                references.add(reference);
            }
            equipment.setReferences(references);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setContainerSeals(Equipment equipment, String lineItemId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_CONTAINER_SEAL);
            preparedStatement.setString(1, lineItemId);
            resultSet = preparedStatement.executeQuery();
            List<ContainerSeal> containerSeals = new ArrayList<>();
            while (resultSet.next()) {
                ContainerSeal containerSeal = new ContainerSeal();
                containerSeal.setValue(resultSet.getString("seal_number"));
                int sealIssuerTypeId = resultSet.getInt("seal_issuer_type_id");
                if(sealIssuerTypeId != 0)
                    containerSeal.setSealIssuerType(SealIssuerType.fromValue(sealIssuerTypeId));
                containerSeals.add(containerSeal);
            }
            equipment.setContainerSeals(containerSeals);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setDangerousGoods(Equipment equipment, String containerId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.BL_CONTAINER_HAZMAT);
            preparedStatement.setString(1, containerId);
            resultSet = preparedStatement.executeQuery();
            List<DangerousGoods> dangerousGoods = buildDangerousGoods(resultSet);
            equipment.setDangerousGoods(dangerousGoods);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private List<DangerousGoods> buildDangerousGoods(ResultSet resultSet) throws Exception {
        List<DangerousGoods> dangerousGoods = new ArrayList<>();
        while (resultSet.next()) {
            DangerousGoods dangerousGood = new DangerousGoods();
            dangerousGood.setUndgNumber(resultSet.getString("un_number"));
            setIMOClass(dangerousGood, resultSet.getInt("imo_class_id"));
            dangerousGood.setSubstanceNumber(resultSet.getString("page_number"));
            dangerousGood.setShippingName(resultSet.getString("proper_shipping_name"));
            int dangerGroupId = resultSet.getInt("packing_group");
            if(dangerGroupId != 0)
                dangerousGood.setPackageDangerType(DangerType.fromValue(dangerGroupId));
            dangerousGood.setShipmentFlashpoint(resultSet.getString("flash_point"));
            int flashPointUOMId = resultSet.getInt("flash_point_uom_id");
            if(flashPointUOMId != 0)
                dangerousGood.setShipmentFlashPointType(TemperatureType.fromValue(flashPointUOMId));
            dangerousGood.setEmsNumber(resultSet.getString("ems_number"));
            dangerousGood.setHazardInformation(resultSet.getString("placard"));
            dangerousGood.setAdditionalInformation(resultSet.getString("comments"));
            setContainerHazmatContacts(dangerousGood, resultSet.getString("hazmat_id"));
            dangerousGoods.add(dangerousGood);
        }
        return dangerousGoods;
    }

    private void setContainerHazmatContacts(DangerousGoods dangerousGoods, String hazmatId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            List<Contact> contacts = new ArrayList<>();
            preparedStatement = conn.prepareStatement(SQL.BL_CONTAINER_HAZMAT_CONTACT);
            preparedStatement.setString(1, hazmatId);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Contact contact = new Contact();
                contact.setName(resultSet.getString("contact_name"));
                contact.setContactType(ContactType.EmergencyDangerousGoodsContact);
                String hazmatContactId = resultSet.getString("hazmat_contact_id");
                setContainerHazmatCommunication(contact, hazmatContactId);
                contacts.add(contact);
            }
            dangerousGoods.setContacts(contacts);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }


    private void setContainerHazmatCommunication(Contact contact, String hazmatContactId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.BL_CONT_HAZMAT_COMMUNICATION);
            preparedStatement.setString(1, hazmatContactId);
            resultSet = preparedStatement.executeQuery();
            List<String> telephone = new ArrayList<>();
            while (resultSet.next()) {
                telephone.add(resultSet.getString("details"));
            }
            contact.setPhones(telephone);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setPackageReferences(PackageDetails packageDetails, int lineItemId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_LINE_ITEM_REFERENCE);
            preparedStatement.setInt(1, lineItemId);
            resultSet = preparedStatement.executeQuery();
            List<GoodsReference> references = new ArrayList<>();
            while (resultSet.next()) {
                String value = resultSet.getString("value");
                int lineItemRefTypeId = resultSet.getInt("line_item_reference_type_id");
                if(lineItemRefTypeId != 0) {
                    GoodsReferenceType refType = GoodsReferenceType.fromValue(lineItemRefTypeId);
                    Date issueDate = resultSet.getDate("issuance_date");
                    Date expiryDate = resultSet.getDate("expiration_date");
                    GoodsReference goodReference = new GoodsReference(refType, value, DateFormat.CCYYMMDD,
                            issueDate != null ? issueDate.toString() : "",
                            expiryDate != null ? expiryDate.toString() : "");
                    references.add(goodReference);
                }
            }
            packageDetails.setGoodsReferences(references);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setIMOClass(DangerousGoods dangerousGoods, int imoClassId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement
                    (SQL.SI_IMO_CLASS);
            preparedStatement.setInt(1, imoClassId);
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                dangerousGoods.setImoClassCode(resultSet.getString("edifact_code"));
                dangerousGoods.setImoClassDescription(resultSet.getString("description"));
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void setGoodsClassifications(PackageDetails packageDetails, int lineItemId) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = conn.prepareStatement(SQL.SI_LINE_ITEM_ATTRIBUTE);
            preparedStatement.setInt(1, lineItemId);
            resultSet = preparedStatement.executeQuery();
            List<GoodsClassification> classifications = new ArrayList<>();
            while (resultSet.next()) {
                int lineItemAttrTypeId = resultSet.getInt("line_item_attribute_type_id");
                if(lineItemAttrTypeId != 0)
                    classifications.add(new GoodsClassification(GoodsClassificationType.fromValue(lineItemAttrTypeId),
                            resultSet.getString("value")));
            }
            packageDetails.setGoodsClassifications(classifications);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }

    private void close(Handle handle, Connection conn, PreparedStatement callStmt, ResultSet resultSet) {
        try {
            if (resultSet != null)
                resultSet.close();
        } catch (Exception ex) {
            log.info("Error in Close -" + ex.getMessage(), ex);
        }
        try {
            if (callStmt != null)
                callStmt.close();
        } catch (SQLException e) {
            log.error("Error while closing callable", e);
        }
        if (handle != null)
            try {
                if(conn != null)
                    conn.close();
                handle.close();
            } catch (Exception e) {
                log.error("Error while closing connection", e);
            }
    }

    private void setDocumentType(BLContract blContract) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            preparedStatement = conn.prepareStatement(SQL.BL_DOCUMENT_TYPE);
            preparedStatement.setString(1, blContract.getVersionId());
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                blContract.setDocumentType(DocumentType.fromValue(resultSet.getInt("bl_type_id")));
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            close(handle, conn, preparedStatement, resultSet);
        }
    }
}