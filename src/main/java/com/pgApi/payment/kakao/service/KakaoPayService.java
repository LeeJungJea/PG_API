package com.pgApi.payment.kakao.service;

import java.util.Map;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.stereotype.Service;
import com.pgApi.config.KakaoPayProperties;
import com.pgApi.payment.kakao.model.*;
import com.pgApi.payment.kakao.repository.PaymentRepository;
import com.pgApi.utils.ApiUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 카카오페이 API 연동 서비스
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KakaoPayService {

    private final ApiUtils apiUtils;
    private final KakaoPayProperties properties;
    private final PaymentRepository paymentRepository; // Changed from KakaoTransactionRepository
    
    /**
     * 1단계: 결제 준비 (Ready API 호출)
     */
    public KakaoReadyResponse ready(String orderId, String userId, String itemName, int amount, 
                                    String approvalUrl, String cancelUrl, String failUrl) {
        String url = properties.getBaseUrl() + "/online/v1/payment/ready";
        
        // 카카오 서버가 인증 후 여기로 사용자를 리다이렉트 시킵니다.
        String pgApiApproveUrl = properties.getRedirect().getApprovalUrl() + "?order_id=" + orderId;
        String pgApiCancelUrl = properties.getRedirect().getCancelUrl() + "?order_id=" + orderId;
        String pgApiFailUrl = properties.getRedirect().getFailUrl() + "?order_id=" + orderId;

        Map<String, String> headers = Map.of(
            "Authorization", "SECRET_KEY " + properties.getSecretKey()
        );

        KakaoReadyRequest request = KakaoReadyRequest.builder()
                .cid(properties.getCid())
                .partnerOrderId(orderId)
                .partnerUserId(userId)
                .itemName(itemName)
                .quantity(1)
                .totalAmount(amount)
                .taxFreeAmount(0)
                .approvalUrl(pgApiApproveUrl)
                .cancelUrl(pgApiCancelUrl)
                .failUrl(pgApiFailUrl)
                .build();

        KakaoReadyResponse response = apiUtils.postJson(url, headers, request, KakaoReadyResponse.class);
        
        if (response != null && response.getTid() != null) {
            // payment 테이블에 삽입 (Stateless 대응 및 데이터 매핑)
            Payment payment = Payment.builder()
                    .orderId(orderId)
                    .userId(userId)
                    .amt((long) amount)
                    .paymentMethodId("kakaoPay") // 'kakaoPay'로 업데이트 (DB와 일치)
                    .paymentId(response.getTid()) // 승인 전 미리 tid 저장
                    .status("READY")             // 초기 상태 READY 설정
                    .approvalUrl(approvalUrl)
                    .cancelUrl(cancelUrl)
                    .failUrl(failUrl)
                    .createdAt(LocalDateTime.now(ZoneId.of("Asia/Seoul"))) // KST 강제 지정
                    .build();
            
            paymentRepository.save(payment);
            log.info("Payment info stored in DB: orderId={}, tid={}", orderId, response.getTid());
        }
        
        return response;
    }

    /**
     * 결제 승인 (Approve API 호출)
     */
    public KakaoApproveResponse approve(String orderId, String pgToken) {
        String url = properties.getBaseUrl() + "/online/v1/payment/approve";
        Payment payment = paymentRepository.findById(orderId).orElse(null); // Changed to Payment and paymentRepository
        
        if (payment == null) { // Changed txInfo to payment
            log.error("Payment info not found for orderId: {}", orderId); // Updated log message
            throw new RuntimeException("Payment info not found for orderId: " + orderId); // Updated error message
        }

        Map<String, String> headers = Map.of(
            "Authorization", "SECRET_KEY " + properties.getSecretKey()
        );

        KakaoApproveRequest request = KakaoApproveRequest.builder()
                .cid(properties.getCid())
                .tid(payment.getPaymentId()) // Changed txInfo.getTid() to payment.getPaymentId()
                .partnerOrderId(orderId)
                .partnerUserId(payment.getUserId()) // Changed txInfo.getUserId() to payment.getUserId()
                .pgToken(pgToken)
                .build();

        KakaoApproveResponse response = apiUtils.postJson(url, headers, request, KakaoApproveResponse.class);
        
        if (response != null) {
            payment.setStatus("APPROVAL"); // SUCCESS -> APPROVAL
            payment.setPaymentId(response.getTid());
            if (response.getAmount() != null) {
                // vat, fee fields removed from DB and Entity
            }
            if (response.getApprovedAt() != null) {
                payment.setApprovalAt(response.getApprovedAt().toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDateTime());
            }
            paymentRepository.save(payment);
            log.info("Payment approved and updated in DB: orderId={}, tid={}", orderId, response.getTid());
        }
        
        return response;
    }

    public Payment getTransactionInfo(String orderId) { // Changed return type to Payment
        return paymentRepository.findById(orderId).orElse(null); // Changed to paymentRepository
    }

    public void removeTransactionInfo(String orderId) {
        paymentRepository.deleteById(orderId); // Changed to paymentRepository
    }

    /**
     * 결제 취소 (Cancel API 호출)
     */
    public KakaoCancelResponse cancel(String tid, int cancelAmount) {
        String url = properties.getBaseUrl() + "/online/v1/payment/cancel";

        Map<String, String> headers = Map.of(
            "Authorization", "SECRET_KEY " + properties.getSecretKey()
        );

        KakaoCancelRequest request = KakaoCancelRequest.builder()
                .cid(properties.getCid())
                .tid(tid)
                .cancelAmount(cancelAmount)
                .cancelTaxFreeAmount(0)
                .cancelAvailableAmount(cancelAmount)
                .build();

        return apiUtils.postJson(url, headers, request, KakaoCancelResponse.class);
    }
}
