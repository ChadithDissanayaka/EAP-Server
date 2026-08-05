package com.automobileproject.eap.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarningsPeriodDTO {
    private String label;      // e.g. "Mon", "Week 1", "January"
    private double total;
    private int completedCount;
}
