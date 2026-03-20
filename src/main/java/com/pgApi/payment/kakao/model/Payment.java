package com.pgApi.payment.kakao.model;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 결제 정보 엔티티 (기존 payment 테이블 통합)
 */
@Entity
@Table(name = "payment", schema = "aitf")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    
    @Id
    @Column(name = "order_id", length = 100)
    private String orderId;    // 가맹점 주문번호 (PK)
    
    @Column(name = "user_id", length = 100, nullable = false)
    private String userId;     // 가맹점 사용자 ID
    
    @Column(name = "amt")
    private Long amt;          // 결제 금액
    
    @Column(name = "payment_method_id", length = 50)
    private String paymentMethodId; // 결제 수단 (예: kakao)
    
    @Column(name = "payment_id", length = 100)
    private String paymentId;  // 카카오 TID 등 외부 결제고유 ID
    
    @Column(name = "approval_url", length = 500)
    private String approvalUrl; // 성공 시 리다이렉트 URL
    
    @Column(name = "cancel_url", length = 500)
    private String cancelUrl;   // 취소 시 리다이렉트 URL
    
    @Column(name = "fail_url", length = 500)
    private String failUrl;     // 실패 시 리다이렉트 URL
    
    @Column(name = "status", length = 20)
    private String status;      // 결제 상태 (READY, SUCCESS, FAIL, CANCEL)
    
    @Column(name = "paid_at")
    private LocalDateTime paidAt; // 결제 완료 시각
    
    @Column(name = "vat")
    private Long vat;           // 부가세
    
    @Column(name = "fee")
    private Long fee;           // 수수료
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt; // 생성 시각
}
