package com.automobileproject.eap.service.impl;

import com.automobileproject.eap.dto.response.EarningsPeriodDTO;
import com.automobileproject.eap.dto.response.EarningsSummaryDTO;
import com.automobileproject.eap.dto.response.TechHoursDTO;
import com.automobileproject.eap.entity.Appointment;
import com.automobileproject.eap.entity.ROLE_TYPES;
import com.automobileproject.eap.entity.TimeLog;
import com.automobileproject.eap.entity.User;
import com.automobileproject.eap.repo.AppointmentRepo;
import com.automobileproject.eap.repo.TimeLogRepo;
import com.automobileproject.eap.repo.UserRepo;
import com.automobileproject.eap.service.EarningsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EarningsServiceImpl implements EarningsService {

    private final AppointmentRepo appointmentRepo;
    private final TimeLogRepo timeLogRepo;
    private final UserRepo userRepo;

    // ── Helper: sum service costs for a list of appointments ──────────────

    private double sumRevenue(List<Appointment> appointments) {
        return appointments.stream()
                .flatMap(a -> a.getServices().stream())
                .mapToDouble(s -> s.getEstimatedCost() != null ? s.getEstimatedCost() : 0.0)
                .sum();
    }

    // ── Summary ────────────────────────────────────────────────────────────

    @Override
    public EarningsSummaryDTO getSummary(UUID shopId) {
        LocalDate today = LocalDate.now();

        // Week: Mon – Sun
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = today.with(DayOfWeek.SUNDAY);

        // Month: 1st – last
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        // Year: Jan 1 – Dec 31
        LocalDate yearStart = today.withDayOfYear(1);
        LocalDate yearEnd = today.withDayOfYear(today.lengthOfYear());

        List<Appointment> weekAppts = appointmentRepo.findCompletedByShopAndDateRange(shopId, weekStart, weekEnd);
        List<Appointment> monthAppts = appointmentRepo.findCompletedByShopAndDateRange(shopId, monthStart, monthEnd);
        List<Appointment> yearAppts = appointmentRepo.findCompletedByShopAndDateRange(shopId, yearStart, yearEnd);
        long totalCompleted = appointmentRepo.countCompletedByShop(shopId);

        return EarningsSummaryDTO.builder()
                .weekTotal(sumRevenue(weekAppts))
                .monthTotal(sumRevenue(monthAppts))
                .yearTotal(sumRevenue(yearAppts))
                .totalCompletedOrders(totalCompleted)
                .weekCompletedOrders(weekAppts.size())
                .monthCompletedOrders(monthAppts.size())
                .yearCompletedOrders(yearAppts.size())
                .build();
    }

    // ── Weekly breakdown: Mon–Sun for current week ─────────────────────────

    @Override
    public List<EarningsPeriodDTO> getWeeklyBreakdown(UUID shopId) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = today.with(DayOfWeek.SUNDAY);

        List<Appointment> appts = appointmentRepo.findCompletedByShopAndDateRange(shopId, weekStart, weekEnd);

        Map<LocalDate, List<Appointment>> byDay = appts.stream()
                .collect(Collectors.groupingBy(a -> a.getAppointmentDateTime().toLocalDate()));

        List<EarningsPeriodDTO> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            List<Appointment> dayAppts = byDay.getOrDefault(day, Collections.emptyList());
            result.add(EarningsPeriodDTO.builder()
                    .label(day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                    .total(sumRevenue(dayAppts))
                    .completedCount(dayAppts.size())
                    .build());
        }
        return result;
    }

    // ── Monthly breakdown: week-by-week for current month ─────────────────

    @Override
    public List<EarningsPeriodDTO> getMonthlyBreakdown(UUID shopId) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());

        List<Appointment> appts = appointmentRepo.findCompletedByShopAndDateRange(shopId, monthStart, monthEnd);

        Map<Integer, List<Appointment>> byWeek = appts.stream().collect(Collectors.groupingBy(a -> {
            LocalDate date = a.getAppointmentDateTime().toLocalDate();
            return date.get(WeekFields.ISO.weekOfMonth());
        }));

        List<EarningsPeriodDTO> result = new ArrayList<>();
        // Iterate across weeks in the month
        LocalDate cursor = monthStart;
        int weekNum = 1;
        while (!cursor.isAfter(monthEnd)) {
            final int wn = cursor.get(WeekFields.ISO.weekOfMonth());
            List<Appointment> weekAppts = byWeek.getOrDefault(wn, Collections.emptyList());
            result.add(EarningsPeriodDTO.builder()
                    .label("Week " + weekNum)
                    .total(sumRevenue(weekAppts))
                    .completedCount(weekAppts.size())
                    .build());
            cursor = cursor.plusWeeks(1);
            weekNum++;
        }
        return result;
    }

    // ── Yearly breakdown: Jan–Dec for current year ─────────────────────────

    @Override
    public List<EarningsPeriodDTO> getYearlyBreakdown(UUID shopId) {
        LocalDate today = LocalDate.now();
        LocalDate yearStart = today.withDayOfYear(1);
        LocalDate yearEnd = today.withDayOfYear(today.lengthOfYear());

        List<Appointment> appts = appointmentRepo.findCompletedByShopAndDateRange(shopId, yearStart, yearEnd);

        Map<Month, List<Appointment>> byMonth = appts.stream()
                .collect(Collectors.groupingBy(a -> a.getAppointmentDateTime().getMonth()));

        List<EarningsPeriodDTO> result = new ArrayList<>();
        for (Month month : Month.values()) {
            List<Appointment> monthAppts = byMonth.getOrDefault(month, Collections.emptyList());
            result.add(EarningsPeriodDTO.builder()
                    .label(month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                    .total(sumRevenue(monthAppts))
                    .completedCount(monthAppts.size())
                    .build());
        }
        return result;
    }

    // ── Technician hours: current week & month ─────────────────────────────

    @Override
    public List<TechHoursDTO> getTechHours(UUID shopId) {
        // Get all employees for this shop
        List<User> employees = userRepo.findByShopIdAndRole(shopId, ROLE_TYPES.EMPLOYEE);

        LocalDate today = LocalDate.now();
        LocalDateTime weekStart = today.with(DayOfWeek.MONDAY).atStartOfDay();
        LocalDateTime weekEnd = today.with(DayOfWeek.SUNDAY).atTime(23, 59, 59);
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = today.withDayOfMonth(today.lengthOfMonth()).atTime(23, 59, 59);

        OffsetDateTime weekStartOdt = weekStart.atOffset(ZoneOffset.UTC);
        OffsetDateTime weekEndOdt = weekEnd.atOffset(ZoneOffset.UTC);
        OffsetDateTime monthStartOdt = monthStart.atOffset(ZoneOffset.UTC);
        OffsetDateTime monthEndOdt = monthEnd.atOffset(ZoneOffset.UTC);

        List<TechHoursDTO> result = new ArrayList<>();
        for (User emp : employees) {
            List<TimeLog> allLogs = timeLogRepo.findByEmployeeIdWithRelations(emp.getId());

            double weekHours = allLogs.stream()
                    .filter(tl -> tl.getEndTime() != null)
                    .filter(tl -> !tl.getStartTime().isBefore(weekStartOdt) && !tl.getStartTime().isAfter(weekEndOdt))
                    .mapToDouble(tl -> Duration.between(tl.getStartTime(), tl.getEndTime()).toMinutes() / 60.0)
                    .sum();

            double monthHours = allLogs.stream()
                    .filter(tl -> tl.getEndTime() != null)
                    .filter(tl -> !tl.getStartTime().isBefore(monthStartOdt) && !tl.getStartTime().isAfter(monthEndOdt))
                    .mapToDouble(tl -> Duration.between(tl.getStartTime(), tl.getEndTime()).toMinutes() / 60.0)
                    .sum();

            result.add(TechHoursDTO.builder()
                    .technicianName(emp.getFirstName() + " " + emp.getLastName())
                    .weekHours(Math.round(weekHours * 10.0) / 10.0)
                    .monthHours(Math.round(monthHours * 10.0) / 10.0)
                    .build());
        }
        return result;
    }
}
