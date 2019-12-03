package com.inttra.mercury.rates.spot.mapping;

import com.google.inject.Inject;
import com.inttra.mercury.rates.networkservices.containertype.ContainerTypeClient;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskContainerClient;
import com.inttra.mercury.rates.spot.model.maersk.Container;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Optional;

@Slf4j
public class ContainerMapper {
    private final MaerskContainerClient maerskContainerClient;
    private final ContainerTypeClient inttraContainerTypeClient;

    @Inject
    public ContainerMapper(MaerskContainerClient maerskContainerClient,
                           ContainerTypeClient inttraContainerTypeClient) {
        this.maerskContainerClient = maerskContainerClient;
        this.inttraContainerTypeClient = inttraContainerTypeClient;
    }

    public String getContainerNameFromIsoType(String isoCode) {
        if (StringUtils.isBlank(isoCode)) {
            throw new IllegalArgumentException("ISO Container Code cannot be blank");
        }
        Container maerskContainer = getMaerskContainerFromIsoCode(isoCode);
        if (maerskContainer != null && StringUtils.isNotBlank(maerskContainer.getName())) {
            return maerskContainer.getName();
        }
        log.warn("Could not find ISO Code '{}' in MAERSK Container list. Searching by INTTRA Container Type", isoCode);

        ContainerType inttraContainerType = getInttraContainerTypeFromIsoCode(isoCode);
        if (inttraContainerType == null || StringUtils.isBlank(inttraContainerType.getGroupCode())) {
            throw new IllegalArgumentException("INTTRA Container Type with ISO code '" + isoCode + "' is missing a group code");
        }

        maerskContainer = getMaerskContainerFromInttraContainerType(inttraContainerType);
        if (maerskContainer != null && StringUtils.isNotBlank(maerskContainer.getName())) {
            return maerskContainer.getName();
        }
        throw new IllegalArgumentException("Could not resolve ISO code '" + isoCode + "' to a MAERSK Container");
    }

    public Container getMaerskContainerFromIsoCode(String isoCode) {
        return maerskContainerClient.getContainers()
                .stream()
                .filter(container -> {
                    String maerskIsoCode = container.getIso();
                    String maerskName = container.getName();
                    return (StringUtils.isNotBlank(maerskIsoCode) &&
                            maerskIsoCode.equalsIgnoreCase(isoCode)) ||
                            (StringUtils.isNotBlank(maerskName) &&
                                    maerskName.equalsIgnoreCase(isoCode))
                            ;
                })
                .findFirst()
                .orElse(null);
    }

    public ContainerType getInttraContainerTypeFromIsoCode(String isoCode) {
        Optional<ContainerType> containerType = inttraContainerTypeClient.getContainerGroupType(isoCode);
        return containerType.orElse(null);
    }

    public Container getMaerskContainerFromInttraContainerType(ContainerType containerType) {
        return maerskContainerClient.getContainers()
                .stream()
                .filter(Objects::nonNull)
                .filter(maerskContainer -> maerskContainer.getGroupCode() != null)
                .filter(maerskContainer -> maerskContainer.getGroupCode().equalsIgnoreCase(containerType.getGroupCode()))
                .findFirst()
                .orElse(null);
    }
}
