package com.automobileproject.eap.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarningsSummaryDTO {
    private double weekTotal;
    private double monthTotal;
    private double yearTotal;
    private long totalCompletedOrders;
    private int weekCompletedOrders;
    private int monthCompletedOrders;
    private int yearCompletedOrders;
}
