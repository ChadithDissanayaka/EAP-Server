package com.automobileproject.eap.repo;

import com.automobileproject.eap.entity.APPOINTMENT_STATUS_TYPES;
import com.automobileproject.eap.entity.Appointment;
import com.automobileproject.eap.entity.SESSION_PERIOD_TYPES;
import com.automobileproject.eap.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepo extends JpaRepository<Appointment, UUID> {

    boolean existsByVehicleIdAndStatusIn(UUID vehicleId, List<APPOINTMENT_STATUS_TYPES> statuses);

    boolean existsByAppointmentSlotId(UUID slotId);

    List<Appointment> findByStatus(APPOINTMENT_STATUS_TYPES status);

    List<Appointment> findByStatusIn(List<APPOINTMENT_STATUS_TYPES> statuses);

    List<Appointment> findByVehicle_Owner(User owner);

    List<Appointment> findByAssignedEmployeesContainingAndStatus(User employee, APPOINTMENT_STATUS_TYPES status);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
            "FROM Appointment a " +
            "WHERE a.appointmentSlot.id = :slotId " +
            "AND CAST(a.appointmentDateTime AS date) = :date " +
            "AND a.status != 'CANCELLED'")
    boolean isSlotBookedOnDate(@Param("slotId") UUID slotId, @Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a " +
            "WHERE a.appointmentSlot.id = :slotId " +
            "AND CAST(a.appointmentDateTime AS date) = :date " +
            "AND a.status != 'CANCELLED'")
    List<Appointment> findBySlotIdAndDate(@Param("slotId") UUID slotId, @Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a " +
            "WHERE CAST(a.appointmentDateTime AS date) = :date " +
            "AND a.status != 'CANCELLED'")
    List<Appointment> findByDate(@Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a " +
            "LEFT JOIN FETCH a.appointmentSlot slot " +
            "WHERE CAST(a.appointmentDateTime AS date) = :date " +
            "AND slot IS NOT NULL " +
            "AND slot.sessionPeriod = :period " +
            "AND a.status != 'CANCELLED'")
    List<Appointment> findByAppointmentDateAndSessionPeriod(
            @Param("date") LocalDate date,
            @Param("period") SESSION_PERIOD_TYPES period
    );

    // ── Pagination & Search Queries ──────────────────────────────────────

    @Query("SELECT DISTINCT a FROM Appointment a " +
            "LEFT JOIN FETCH a.vehicle v " +
            "LEFT JOIN FETCH v.owner u " +
            "LEFT JOIN a.services s " +
            "WHERE (:searchText IS NULL OR :searchText = '' OR " +
            "       LOWER(v.model) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(s.name) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(a.customerNotes) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
            "AND (:status IS NULL OR a.status = :status) " +
            "ORDER BY a.updatedAt DESC, a.createdAt DESC")
    Page<Appointment> searchAppointments(
            @Param("searchText") String searchText,
            @Param("status") APPOINTMENT_STATUS_TYPES status,
            Pageable pageable
    );

    @Query("SELECT COUNT(DISTINCT a) FROM Appointment a " +
            "LEFT JOIN a.vehicle v " +
            "LEFT JOIN v.owner u " +
            "LEFT JOIN a.services s " +
            "WHERE (:searchText IS NULL OR :searchText = '' OR " +
            "       LOWER(v.model) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(s.name) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(a.customerNotes) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
            "AND (:status IS NULL OR a.status = :status)")
    long countSearchAppointments(
            @Param("searchText") String searchText,
            @Param("status") APPOINTMENT_STATUS_TYPES status
    );

    @Query("SELECT DISTINCT a FROM Appointment a " +
            "LEFT JOIN FETCH a.vehicle v " +
            "LEFT JOIN FETCH v.owner u " +
            "LEFT JOIN a.services s " +
            "WHERE (:searchText IS NULL OR :searchText = '' OR " +
            "       LOWER(v.model) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(s.name) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(a.customerNotes) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
            "AND (a.status = 'CANCELLED' OR a.status = 'REJECTED') " +
            "ORDER BY a.updatedAt DESC, a.createdAt DESC")
    Page<Appointment> searchCancelledOrRejectedAppointments(
            @Param("searchText") String searchText,
            Pageable pageable
    );

    @Query("SELECT COUNT(DISTINCT a) FROM Appointment a " +
            "LEFT JOIN a.vehicle v " +
            "LEFT JOIN v.owner u " +
            "LEFT JOIN a.services s " +
            "WHERE (:searchText IS NULL OR :searchText = '' OR " +
            "       LOWER(v.model) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(s.name) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "       LOWER(a.customerNotes) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
            "AND (a.status = 'CANCELLED' OR a.status = 'REJECTED')")
    long countSearchCancelledOrRejectedAppointments(
            @Param("searchText") String searchText
    );

    // ── Earnings Queries ───────────────────────────────────────────────────

    @Query("SELECT a FROM Appointment a " +
            "LEFT JOIN FETCH a.services " +
            "WHERE a.shop.id = :shopId " +
            "AND a.status = 'COMPLETED' " +
            "AND CAST(a.appointmentDateTime AS date) BETWEEN :fromDate AND :toDate")
    List<Appointment> findCompletedByShopAndDateRange(
            @Param("shopId") UUID shopId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query("SELECT COUNT(a) FROM Appointment a " +
            "WHERE a.shop.id = :shopId " +
            "AND a.status = 'COMPLETED'")
    long countCompletedByShop(@Param("shopId") UUID shopId);
}
