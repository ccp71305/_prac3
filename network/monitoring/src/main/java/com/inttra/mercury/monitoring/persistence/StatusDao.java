package com.inttra.mercury.monitoring.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.monitoring.model.ApplicationStatus;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class StatusDao {

    private StatusMapper statusMapper;

    @Inject
    public StatusDao(StatusMapper statusMapper) {
        this.statusMapper = statusMapper;
    }


    public int insertApplicationStatus(ApplicationStatus applicationStatus) {
        log.info("Inserting ApplicationStatus: {}", applicationStatus);
        int rowsAffected = statusMapper.insertApplicationStatus(applicationStatus);
        log.info("Inserted ApplicationStatus with ID: {}, Rows affected: {}", applicationStatus.getId(), rowsAffected);
        return rowsAffected;
    }

    public List<ApplicationStatus> getApplicationStatus() {
        return statusMapper.selectAllApplicationStatus();
    }

    public ApplicationStatus getApplicationStatusByID(int id) {
        return statusMapper.getApplicationStatusByID(id);
    }

    public List<ApplicationStatus> getApplicationStatus(String applicationName, String status, Boolean active, Boolean display) {
        return statusMapper.getApplicationStatus(applicationName, status, active, display);
    }

    public int updateApplicationStatus(ApplicationStatus applicationStatus) {
        return statusMapper.updateApplicationStatus(applicationStatus);
    }

    public int deleteApplicationStatus(Integer id) {
        return statusMapper.deleteApplicationStatus(id);

    }
}