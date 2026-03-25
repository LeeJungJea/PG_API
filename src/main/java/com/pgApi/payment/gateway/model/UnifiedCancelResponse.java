package com.pgApi.payment.gateway.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UnifiedCancelResponse {
    private String orderId;          // 가맹점 주문 번호
    private String paymentMethodId;  // "kakaoPay" 또는 "tossPay"
    private String status;           // 통일된 상태 ("CANCELED", "PARTIAL_CANCELED")
    private Integer cancelAmount;    // 이번 요청으로 취소된 금액
    private Integer remainAmount;    // 취소 후 남은 결제(환불가능) 금액
    private String canceledAt;       // 취소 승인 일시
    private String paymentId;        // PG사 원본 거래키 (tid 또는 paymentKey)
}
