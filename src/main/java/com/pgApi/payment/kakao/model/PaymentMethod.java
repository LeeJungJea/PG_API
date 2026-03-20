package com.pgApi.payment.kakao.model;

import lombok.*;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 결제 수단 기준 정보 엔티티
 */
@Entity
@Table(name = "payment_method")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethod {
    
    @Id
    @Column(name = "payment_method_id", length = 50)
    private String paymentMethodId; // 결제 수단 ID (PK)
    
    private String code;            // 코드 (예: kakao)
    private String methodName;      // 결제 수단 표시 명칭
    
    @Column(name = "payment_method_nm", length = 100)
    private String paymentMethodNm; // 결제 수단명
    
    @Column(name = "is_active")
    private Boolean isActive;       // 활성화 여부
    
    @Column(name = "is_deleted")
    private Boolean isDeleted;      // 삭제 여부
    
    private LocalDateTime createdAt; // 생성 일시
}
