package com.automobileproject.eap.service;

import com.automobileproject.eap.dto.request.TimeLogRequestDTO;
import com.automobileproject.eap.dto.response.PagedResponseDTO;
import com.automobileproject.eap.dto.response.TimeLogResponseDTO;

import java.util.List;
import java.util.UUID;

public interface TimeLogService {

    List<TimeLogResponseDTO> getTimeLogsByAppointmentId(UUID appointmentId);

    PagedResponseDTO<TimeLogResponseDTO> getMyTimeLogs(String employeeEmail, int page, int size);

    PagedResponseDTO<TimeLogResponseDTO> getAllTimeLogs(int page, int size);

    TimeLogResponseDTO createTimeLog(UUID appointmentId, TimeLogRequestDTO dto, String employeeEmail);
}
