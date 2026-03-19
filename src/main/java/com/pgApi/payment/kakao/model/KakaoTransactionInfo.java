package com.pgApi.payment.kakao.model;

import lombok.Builder;
import lombok.Getter;

/**
 * 결제 진행 중 클라이언트 리다이렉트 정보와 tid를 임시 저장하기 위한 객체
 */
@Getter
@Builder
public class KakaoTransactionInfo {
    private String tid;             // 카카오 결제 고유 번호
    private String orderId;         // 가맹점 주문 번호
    private String userId;          // 가맹점 사용자 ID
    private String approvalUrl;     // 클라이언트 성공 리다이렉트 URL
    private String cancelUrl;       // 클라이언트 취소 리다이렉트 URL
    private String failUrl;         // 클라이언트 실패 리다이렉트 URL
}
