package com.pgApi.payment.kakao.model;

import lombok.*;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 결제 수단 기준 정보 엔티티
 */
@Entity
@Table(name = "payment_method", schema = "aitf")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethod {
    
    @Id
    @Column(name = "payment_method_id", length = 50)
    private String paymentMethodId; // 결제 수단 ID (PK)
    
    @Column(name = "payment_method_nm", length = 100)
    private String paymentMethodNm; // 결제 수단명
    
    @Column(name = "is_active")
    private Boolean isActive;       // 활성화 여부
    
    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt; // 생성 일시
}
