package com.pgApi.payment.kakao.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import com.pgApi.config.KakaoPayProperties;
import com.pgApi.payment.kakao.model.*;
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
    private final KakaoTransactionRepository transactionRepository;
    
    /**
     * 결제 준비 (Ready API 호출)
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
            // DB에 TID와 클라이언트 리다이렉트 URL 저장 (Stateless 대응)
            KakaoTransactionInfo txInfo = KakaoTransactionInfo.builder()
                    .orderId(orderId)
                    .userId(userId)
                    .tid(response.getTid())
                    .approvalUrl(approvalUrl)
                    .cancelUrl(cancelUrl)
                    .failUrl(failUrl)
                    .build();
            
            transactionRepository.save(txInfo);
            log.info("Payment Ready success stored in DB: orderId={}, tid={}", orderId, response.getTid());
        }
        
        return response;
    }

    /**
     * 결제 승인 (Approve API 호출)
     */
    public KakaoApproveResponse approve(String orderId, String pgToken) {
        String url = properties.getBaseUrl() + "/online/v1/payment/approve";
        KakaoTransactionInfo txInfo = transactionRepository.findById(orderId).orElse(null);
        
        if (txInfo == null) {
            log.error("Transaction info not found for orderId: {}", orderId);
            throw new RuntimeException("Transaction info not found for orderId: " + orderId);
        }

        Map<String, String> headers = Map.of(
            "Authorization", "SECRET_KEY " + properties.getSecretKey()
        );

        KakaoApproveRequest request = KakaoApproveRequest.builder()
                .cid(properties.getCid())
                .tid(txInfo.getTid())
                .partnerOrderId(orderId)
                .partnerUserId(txInfo.getUserId())
                .pgToken(pgToken)
                .build();

        return apiUtils.postJson(url, headers, request, KakaoApproveResponse.class);
    }

    public KakaoTransactionInfo getTransactionInfo(String orderId) {
        return transactionRepository.findById(orderId).orElse(null);
    }

    public void removeTransactionInfo(String orderId) {
        transactionRepository.deleteById(orderId);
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
