package com.inttra.mercury.monitoring.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.monitoring.model.ApplicationStatus;
import com.inttra.mercury.monitoring.persistence.StatusDao;
import jakarta.ws.rs.WebApplicationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class StatusService {


    private final StatusDao statusDao;

    @Inject
    public StatusService(StatusDao statusDao) {
        this.statusDao = statusDao;
    }

    public ApplicationStatus insertApplicationStatus(ApplicationStatus applicationStatus, InttraPrincipal inttraPrincipal) {
        LocalDateTime now = LocalDateTime.now();
        applicationStatus.setApplicationName(applicationStatus.getApplicationName().trim()); //trim Leading and trailing spaces
        applicationStatus.setCreatedDate(now);
        applicationStatus.setLastModifiedDate(now);
        applicationStatus.setCreatedBy(inttraPrincipal.calcFullName());
        applicationStatus.setLastModifiedBy(inttraPrincipal.calcFullName());
        if (applicationStatus.getStatusDate() == null) {
            applicationStatus.setStatusDate(now);
        }
        statusDao.insertApplicationStatus(applicationStatus);
        return applicationStatus;
    }

    public List<ApplicationStatus> getAllApplicationStatus() {
        return statusDao.getApplicationStatus();
    }

    public List<ApplicationStatus> getApplicationStatus(String applicationName, String status, Boolean active, Boolean display) {
        List<ApplicationStatus> list = statusDao.getApplicationStatus();
        return list.stream()
                .filter(s -> applicationName == null || s.getApplicationName().equalsIgnoreCase(applicationName))
                .filter(s -> status == null || s.getStatus().equalsIgnoreCase(status))
                .filter(s -> active == null || s.getActive().equals(active))
                .filter(s -> display == null || s.getDisplay().equals(display))
                .collect(Collectors.toList());

    }

    public ApplicationStatus getApplicationStatusByID(int id) {
        ApplicationStatus status = statusDao.getApplicationStatusByID(id);
        if (status == null) {
            throw new WebApplicationException("ApplicationStatus with ID " + id + " not found.", HttpStatus.SC_BAD_REQUEST);
        }
        return status;
    }

    public ApplicationStatus updateApplicationStatus(ApplicationStatus applicationStatus, InttraPrincipal inttraPrincipal) {

        ApplicationStatus existingStatus = statusDao.getApplicationStatusByID(applicationStatus.getId());
        if (existingStatus == null) {
            throw new WebApplicationException("ApplicationStatus with ID " + applicationStatus.getId() + " does not exist.", HttpStatus.SC_BAD_REQUEST);
        }

        if (StringUtils.isNotEmpty(applicationStatus.getApplicationName())) {
            existingStatus.setApplicationName(applicationStatus.getApplicationName().trim());
        }
        if (applicationStatus.getActive() != null) {
            existingStatus.setActive(applicationStatus.getActive());
        }
        if (applicationStatus.getStatus() != null) {
            existingStatus.setStatus(applicationStatus.getStatus());
        }
        if (applicationStatus.getDisplay() != null) {
            existingStatus.setDisplay(applicationStatus.getDisplay());
        }
        LocalDateTime now = LocalDateTime.now();
        existingStatus.setLastModifiedDate(now);
        if (applicationStatus.getStatusDate() == null) {
            existingStatus.setStatusDate(now);
        }
        existingStatus.setLastModifiedBy(inttraPrincipal.calcFullName());

        statusDao.updateApplicationStatus(existingStatus);
        return existingStatus;
    }

    public void deleteApplicationStatus(Integer id) {
        int deletedCount=  statusDao.deleteApplicationStatus(id);
        log.info("Deleted ApplicationStatus with ID: {}, Rows affected: {}", id, deletedCount);
    }
}