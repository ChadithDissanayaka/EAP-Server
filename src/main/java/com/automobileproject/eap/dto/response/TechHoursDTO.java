package com.automobileproject.eap.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TechHoursDTO {
    private String technicianName;
    private double weekHours;
    private double monthHours;
}
