package com.ha.api.admin;

import java.math.BigDecimal;

public record AdminDashboardResponse(
        long totalOrders,
        long placedOrders,
        long cancelledOrders,
        BigDecimal placedRevenue,
        long totalProducts,
        long lowStockProducts
) {}
