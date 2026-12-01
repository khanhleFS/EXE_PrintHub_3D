package com.fpt.printhub_3d.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "custom_orders")
public class CustomOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by_id")
    private User processedBy;

    @Size(max = 100)
    @Column(name = "ruler_model", length = 100)
    private String rulerModel;
    @Column(length = 1000)
    private String shippingAddress;
    @Column(length = 20)
    private String paymentMethod;

    @Size(max = 100)
    @Nationalized
    @Column(name = "custom_name", length = 100)
    private String customName;

    @Size(max = 50)
    @Column(name = "custom_student_id", length = 50)
    private String customStudentId;

    @Size(max = 50)
    @Column(name = "color", length = 50)
    private String color;

    @Size(max = 50)
    @Column(name = "font_style", length = 50)
    private String fontStyle;

    @Column(name = "quantity")
    private Integer quantity = 1;

    @Column(name = "requirements", columnDefinition = "TEXT")
    private String requirements;

    @Size(max = 1000)
    @Nationalized
    @Column(name = "attachment_url", length = 1000)
    private String attachmentUrl;

    @Column(name = "unit_quoted_price", precision = 18, scale = 2)
    private BigDecimal unitQuotedPrice;

    @Column(name = "quoted_price", precision = 18, scale = 2)
    private BigDecimal quotedPrice;

    @Size(max = 500)
    @Nationalized
    @Column(name = "quote_note", length = 500)
    private String quoteNote;

    @Column(name = "quoted_at")
    private java.time.Instant quotedAt;

    @Column(name = "quote_version")
    @ColumnDefault("1")
    private Long quoteVersion = 1L;

    public Long getQuoteVersion() {
        return quoteVersion != null ? quoteVersion : 1L;
    }

    @Size(max = 20)
    @NotNull
    @ColumnDefault("'PENDING'")
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @NotNull
    @ColumnDefault("false")
    @Column(name = "reward_processed", nullable = false)
    private Boolean rewardProcessed = false;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "reward_points_earned", nullable = false)
    private Integer rewardPointsEarned = 0;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checkout_order_id")
    private CheckoutOrder checkoutOrder;

    @Column(name = "zero_amount_settled_at")
    private Instant zeroAmountSettledAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    public Instant resolveZeroAmountSettledAt() {
        if (checkoutOrder == null) {
            return zeroAmountSettledAt;
        }
        return !"CANCELLED".equalsIgnoreCase(status) && !"EXPIRED".equalsIgnoreCase(status)
                ? checkoutOrder.getZeroAmountSettledAt() : null;
    }

    @Column(name = "subtotal_amount", precision = 18, scale = 2)
    private BigDecimal subtotalAmount;

    @Column(name = "shipping_fee", precision = 18, scale = 2)
    private BigDecimal shippingFee;

    @Column(name = "discount_amount", precision = 18, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "shipping_discount_amount", precision = 18, scale = 2)
    private BigDecimal shippingDiscountAmount = BigDecimal.ZERO;

    @Column(name = "applied_subscription_id")
    private UUID appliedSubscriptionId;

    @Size(max = 200)
    @Nationalized
    @Column(name = "applied_subscription_name", length = 200)
    private String appliedSubscriptionName;

    @Column(name = "priority_production")
    private Boolean priorityProduction = false;

    @Size(max = 1000)
    @Nationalized
    @Column(name = "cancel_reason", length = 1000)
    private String cancelReason;

    @Size(max = 20)
    @Column(name = "cancelled_by_role", length = 20)
    private String cancelledByRole;

    @Column(name = "cancelled_by_id")
    private UUID cancelledById;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Size(max = 1000)
    @Nationalized
    @Column(name = "requote_note", length = 1000)
    private String requoteNote;

    @Column(name = "requote_requested_at")
    private Instant requoteRequestedAt;

    @Column(name = "requote_count")
    private Integer requoteCount = 0;
}
