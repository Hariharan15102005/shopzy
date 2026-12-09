package com.shopzy.payment.gateway;

import com.shopzy.payment.entity.PaymentMethod;
import org.springframework.stereotype.Component;

/**
 * Architectural placeholder for future Razorpay live payment gateway integration.
 * Live payment processing and webhook/signature verification remain disabled until
 * explicit production approval and gateway credentials are configured.
 */
@Component
public class RazorpayPaymentAdapter implements PaymentGatewayAdapter {

    private final PaymentProperties paymentProperties;

    public RazorpayPaymentAdapter(PaymentProperties paymentProperties) {
        this.paymentProperties = paymentProperties;
    }

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.RAZORPAY;
    }

    @Override
    public PaymentGatewayResult process(PaymentGatewayRequest request) {
        if (!paymentProperties.razorpayEnabled()
                || paymentProperties.razorpayKeyId() == null
                || paymentProperties.razorpayKeyId().isBlank()) {
            throw new IllegalStateException(
                    "Razorpay gateway is not enabled or configured; live payment processing is disabled."
            );
        }
        throw new IllegalStateException(
                "Razorpay order creation and signature verification must be completed before enabling live Razorpay processing."
        );
    }
}
