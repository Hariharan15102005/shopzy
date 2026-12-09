package com.shopzy.payment.gateway;

import com.shopzy.payment.entity.PaymentMethod;

/**
 * Adapter boundary for payment execution.
 * Live external gateways plug into this interface without changing CheckoutService or OrderService.
 */
public interface PaymentGatewayAdapter {

    PaymentMethod supportedMethod();

    PaymentGatewayResult process(PaymentGatewayRequest request);
}
