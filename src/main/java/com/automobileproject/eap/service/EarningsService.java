package com.automobileproject.eap.service;

import com.automobileproject.eap.dto.response.EarningsPeriodDTO;
import com.automobileproject.eap.dto.response.EarningsSummaryDTO;
import com.automobileproject.eap.dto.response.TechHoursDTO;

import java.util.List;
import java.util.UUID;

public interface EarningsService {
    EarningsSummaryDTO getSummary(UUID shopId);
    List<EarningsPeriodDTO> getWeeklyBreakdown(UUID shopId);
    List<EarningsPeriodDTO> getMonthlyBreakdown(UUID shopId);
    List<EarningsPeriodDTO> getYearlyBreakdown(UUID shopId);
    List<TechHoursDTO> getTechHours(UUID shopId);
}
