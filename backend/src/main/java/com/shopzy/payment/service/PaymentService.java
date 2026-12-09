package com.shopzy.payment.service;

import com.shopzy.exception.ConflictException;
import com.shopzy.exception.PaymentFailedException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.order.entity.Order;
import com.shopzy.order.entity.ReturnRequest;
import com.shopzy.payment.entity.Payment;
import com.shopzy.payment.entity.PaymentMethod;
import com.shopzy.payment.entity.PaymentStatus;
import com.shopzy.payment.entity.Refund;
import com.shopzy.payment.entity.RefundStatus;
import com.shopzy.payment.gateway.PaymentGatewayAdapter;
import com.shopzy.payment.gateway.PaymentGatewayRequest;
import com.shopzy.payment.gateway.PaymentGatewayResult;
import com.shopzy.payment.gateway.PaymentProperties;
import com.shopzy.payment.repository.PaymentRepository;
import com.shopzy.payment.repository.RefundRepository;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final PaymentProperties paymentProperties;
    private final Environment environment;
    private final Map<PaymentMethod, PaymentGatewayAdapter> adapters;

    public PaymentService(
            PaymentRepository paymentRepository,
            RefundRepository refundRepository,
            PaymentProperties paymentProperties,
            Environment environment,
            List<PaymentGatewayAdapter> adapterList
    ) {
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
        this.paymentProperties = paymentProperties;
        this.environment = environment;
        this.adapters = new EnumMap<>(PaymentMethod.class);
        for (PaymentGatewayAdapter adapter : adapterList) {
            this.adapters.put(adapter.supportedMethod(), adapter);
        }
    }

    public boolean isSimulatedPaymentsEnabled() {
        return !environment.acceptsProfiles(Profiles.of("prod")) && paymentProperties.simulatedEnabled();
    }

    public boolean isLiveGatewayConfigured() {
        return paymentProperties.razorpayEnabled()
                && paymentProperties.razorpayKeyId() != null
                && !paymentProperties.razorpayKeyId().isBlank();
    }

    public List<String> getAvailablePaymentMethods() {
        if (isSimulatedPaymentsEnabled()) {
            return List.of(
                    PaymentMethod.COD.name(),
                    PaymentMethod.UPI_SIMULATED.name(),
                    PaymentMethod.CARD_SIMULATED.name()
            );
        }
        return List.of(PaymentMethod.COD.name());
    }

    public void assertPaymentMethodAllowed(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method is required");
        }
        boolean isSimulated = method == PaymentMethod.UPI_SIMULATED || method == PaymentMethod.CARD_SIMULATED;
        if (isSimulated && !isSimulatedPaymentsEnabled()) {
            throw new IllegalArgumentException(
                    "Simulated payment method " + method.name() + " is disabled in production. Please use Cash on Delivery (COD)."
            );
        }
        if (method == PaymentMethod.RAZORPAY && !isLiveGatewayConfigured()) {
            throw new IllegalArgumentException(
                    "Razorpay live payments are not configured in this environment. Please use Cash on Delivery (COD)."
            );
        }
    }

    @Transactional
    public Payment initiatePayment(
            Order order,
            PaymentMethod method,
            String simulateOutcome,
            String sandboxVpa,
            String cardLast4Label
    ) {
        assertPaymentMethodAllowed(method);
        PaymentGatewayAdapter adapter = resolveAdapter(method);
        PaymentGatewayResult result = adapter.process(new PaymentGatewayRequest(
                order.getOrderReference(),
                order.getGrandTotal(),
                method,
                simulateOutcome,
                sandboxVpa,
                cardLast4Label
        ));

        if (!result.success()) {
            throw new PaymentFailedException(
                    result.failureReason() != null ? result.failureReason() : "Payment simulation failed"
            );
        }
        if (method != PaymentMethod.COD
                && !result.gatewayConfigured()
                && environment.acceptsProfiles(Profiles.of("prod"))) {
            throw new IllegalStateException("Unconfigured payment gateway cannot complete payment in production");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(method);
        payment.setProviderCode(result.providerCode());
        payment.setGatewayConfigured(result.gatewayConfigured());
        payment.setStatus(result.status());
        payment.setAmount(order.getGrandTotal());
        payment.setCurrency("INR");
        payment.setTransactionReference(result.transactionReference());
        payment.setMaskedInstrument(result.maskedInstrument());
        if (result.status() == PaymentStatus.PAID) {
            payment.setPaidAt(Instant.now());
        }
        return paymentRepository.save(payment);
    }

    @Transactional
    public Payment completePendingPayment(
            Order order,
            String simulateOutcome,
            String sandboxVpa,
            String cardLast4Label
    ) {
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));

        if (payment.getStatus() == PaymentStatus.PAID) {
            return payment;
        }
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ConflictException("Payment cannot be completed from status: " + payment.getStatus());
        }

        if (payment.getPaymentMethod() == PaymentMethod.COD) {
            throw new ConflictException("Cash on Delivery payments are collected upon delivery");
        }
        assertPaymentMethodAllowed(payment.getPaymentMethod());
        PaymentGatewayAdapter adapter = resolveAdapter(payment.getPaymentMethod());
        PaymentGatewayResult result = adapter.process(new PaymentGatewayRequest(
                order.getOrderReference(),
                order.getGrandTotal(),
                payment.getPaymentMethod(),
                simulateOutcome != null ? simulateOutcome : "SUCCESS",
                sandboxVpa,
                cardLast4Label
        ));

        if (!result.success()) {
            throw new PaymentFailedException(
                    result.failureReason() != null ? result.failureReason() : "Simulated payment declined"
            );
        }
        if (!result.gatewayConfigured() && environment.acceptsProfiles(Profiles.of("prod"))) {
            throw new IllegalStateException("Unconfigured payment gateway cannot complete payment in production");
        }

        payment.setStatus(PaymentStatus.PAID);
        payment.setTransactionReference(result.transactionReference());
        payment.setMaskedInstrument(result.maskedInstrument());
        payment.setPaidAt(Instant.now());
        payment.setFailureReason(null);
        return paymentRepository.save(payment);
    }

    @Transactional
    public void markCodCollectedOnDelivery(Order order) {
        paymentRepository.findByOrderId(order.getId()).ifPresent(payment -> {
            if (payment.getPaymentMethod() == PaymentMethod.COD && payment.getStatus() == PaymentStatus.PENDING) {
                payment.setStatus(PaymentStatus.PAID);
                payment.setPaidAt(Instant.now());
                paymentRepository.save(payment);
            }
        });
    }

    @Transactional
    public boolean handleCancellation(Order order, String reason) {
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));

        if (payment.getStatus() == PaymentStatus.PAID) {
            createProcessedRefund(order, payment, null, reason);
            return true;
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        paymentRepository.save(payment);
        return false;
    }

    @Transactional
    public Refund processRefundForReturn(Order order, ReturnRequest returnRequest, String reason) {
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            throw new ConflictException("Payment has already been refunded");
        }
        return createProcessedRefund(order, payment, returnRequest, reason);
    }

    private Refund createProcessedRefund(
            Order order,
            Payment payment,
            ReturnRequest returnRequest,
            String reason
    ) {
        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);

        Refund refund = new Refund();
        refund.setOrder(order);
        refund.setPayment(payment);
        refund.setReturnRequest(returnRequest);
        refund.setRefundReference("REF-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        refund.setAmount(payment.getAmount());
        refund.setStatus(RefundStatus.PROCESSED);
        refund.setReason(reason != null && !reason.isBlank() ? reason : "Order refund");
        refund.setProcessedAt(Instant.now());
        return refundRepository.save(refund);
    }

    private PaymentGatewayAdapter resolveAdapter(PaymentMethod method) {
        PaymentGatewayAdapter adapter = adapters.get(method);
        if (adapter == null) {
            throw new IllegalArgumentException("Unsupported payment method: " + method);
        }
        return adapter;
    }
}
