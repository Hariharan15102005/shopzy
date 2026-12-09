package com.shopzy.payment.gateway;

import com.shopzy.payment.entity.PaymentMethod;
import com.shopzy.payment.entity.PaymentStatus;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CodPaymentAdapter implements PaymentGatewayAdapter {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.COD;
    }

    @Override
    public PaymentGatewayResult process(PaymentGatewayRequest request) {
        String txRef = "COD-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        return new PaymentGatewayResult(
                true,
                PaymentStatus.PENDING,
                "SHOPZY_COD",
                false,
                txRef,
                "Cash on Delivery",
                null
        );
    }
}
