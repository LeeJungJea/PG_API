package com.pgApi.payment.kakao.model;

import lombok.*;
import javax.persistence.*;

/**
 * 카카오페이 결제 트랜잭션 정보 (DB 저장용)
 */
@Entity
@Table(name = "kakao_transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KakaoTransactionInfo {
    
    @Id
    @Column(name = "order_id")
    private String orderId;    // 가맹점 주문번호 (Primary Key)
    
    private String tid;        // 결제 고유 번호
    private String userId;     // 가맹점 사용자 ID
    private String approvalUrl; // 성공 시 리다이렉트 URL
    private String cancelUrl;   // 취소 시 리다이렉트 URL
    private String failUrl;     // 실패 시 리다이렉트 URL
}
