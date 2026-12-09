package com.shopzy.order.dto;

import com.shopzy.order.entity.DeliveryOption;
import java.math.BigDecimal;
import java.util.List;

public record CheckoutSummaryDto(
        boolean readyForCheckout,
        List<String> stockIssues,
        int totalItemsCount,
        BigDecimal mrpTotal,
        BigDecimal productSavings,
        BigDecimal subtotal,
        String appliedCouponCode,
        String appliedCouponTitle,
        BigDecimal couponDiscount,
        String couponNotice,
        DeliveryOption deliveryOption,
        BigDecimal shippingFee,
        BigDecimal taxRatePercent,
        BigDecimal taxAmount,
        BigDecimal grandTotal,
        List<DeliveryOptionDto> deliveryOptions,
        boolean livePaymentGatewayConfigured,
        boolean simulatedPaymentsEnabled,
        List<String> availablePaymentMethods
) {
}
