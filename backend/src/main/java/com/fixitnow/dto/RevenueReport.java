package com.fixitnow.dto;

import java.util.List;

/** Platform-wide payments. "Revenue" is the total of all customer payments recorded. */
public record RevenueReport(int totalRevenue, int paidCount, int awaitingAmount, int awaitingCount,
                            List<Line> byService, List<Line> byProvider) {

    public record Line(String label, int count, int amount) {
    }
}
