package com.shopzy.admin.service;

import com.shopzy.admin.entity.StoreSetting;
import com.shopzy.admin.repository.StoreSettingRepository;
import com.shopzy.order.entity.DeliveryOption;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolves live shipping and GST tax rules from persisted store_settings,
 * ensuring CartService and CheckoutService remain strictly consistent.
 */
@Service
public class StorePricingSettingsService {

    public static final String KEY_FREE_SHIPPING_THRESHOLD = "shipping.free_threshold_inr";
    public static final String KEY_STANDARD_SHIPPING_FEE = "shipping.standard_fee_inr";
    public static final String KEY_GST_RATE_PERCENT = "tax.gst_rate_percent";

    public static final BigDecimal DEFAULT_FREE_SHIPPING_THRESHOLD = new BigDecimal("499.00");
    public static final BigDecimal DEFAULT_STANDARD_SHIPPING_FEE = new BigDecimal("49.00");
    public static final BigDecimal DEFAULT_GST_RATE_PERCENT = new BigDecimal("18.00");

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    public record PricingSettings(
            BigDecimal freeShippingThreshold,
            BigDecimal standardShippingFee,
            BigDecimal gstRatePercent
    ) {
    }

    private final StoreSettingRepository storeSettingRepository;

    public StorePricingSettingsService(StoreSettingRepository storeSettingRepository) {
        this.storeSettingRepository = storeSettingRepository;
    }

    @Transactional(readOnly = true)
    public PricingSettings getPricingSettings() {
        BigDecimal freeThreshold = readNonNegativeDecimal(KEY_FREE_SHIPPING_THRESHOLD, DEFAULT_FREE_SHIPPING_THRESHOLD);
        BigDecimal standardFee = readNonNegativeDecimal(KEY_STANDARD_SHIPPING_FEE, DEFAULT_STANDARD_SHIPPING_FEE);
        BigDecimal gstPercent = readGstPercent(KEY_GST_RATE_PERCENT, DEFAULT_GST_RATE_PERCENT);
        return new PricingSettings(freeThreshold, standardFee, gstPercent);
    }

    public BigDecimal calculateShippingFee(
            DeliveryOption option,
            BigDecimal discountedSubtotal,
            PricingSettings settings
    ) {
        if (discountedSubtotal == null || discountedSubtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (option == DeliveryOption.STANDARD) {
            if (discountedSubtotal.compareTo(settings.freeShippingThreshold()) >= 0) {
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            return settings.standardShippingFee().setScale(2, RoundingMode.HALF_UP);
        }
        return option.calculateFee(discountedSubtotal).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateGstAmount(BigDecimal taxableBase, BigDecimal gstRatePercent) {
        if (taxableBase == null || taxableBase.compareTo(BigDecimal.ZERO) <= 0
                || gstRatePercent == null || gstRatePercent.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return taxableBase
                .multiply(gstRatePercent)
                .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal readNonNegativeDecimal(String key, BigDecimal fallback) {
        return storeSettingRepository.findBySettingKey(key)
                .map(StoreSetting::getSettingValue)
                .map(val -> parseDecimalOrFallback(val, fallback))
                .filter(v -> v.compareTo(BigDecimal.ZERO) >= 0)
                .map(v -> v.setScale(2, RoundingMode.HALF_UP))
                .orElse(fallback);
    }

    private BigDecimal readGstPercent(String key, BigDecimal fallback) {
        return storeSettingRepository.findBySettingKey(key)
                .map(StoreSetting::getSettingValue)
                .map(val -> parseDecimalOrFallback(val, fallback))
                .filter(v -> v.compareTo(BigDecimal.ZERO) >= 0 && v.compareTo(ONE_HUNDRED) <= 0)
                .map(v -> v.setScale(2, RoundingMode.HALF_UP))
                .orElse(fallback);
    }

    private BigDecimal parseDecimalOrFallback(String raw, BigDecimal fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
