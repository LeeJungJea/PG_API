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
    
    // 트랜잭션 임시 저장소 (TID 및 클라이언트 Redirect URL 정보 포함)
    private final Map<String, KakaoTransactionInfo> txCache = new ConcurrentHashMap<>();

    /**
     * 결제 준비 (Ready API 호출)
     */
    public KakaoReadyResponse ready(String orderId, String userId, String itemName, int amount, 
                                    String approvalUrl, String cancelUrl, String failUrl) {
        String url = properties.getBaseUrl() + "/online/v1/payment/ready";
        
        Map<String, String> headers = Map.of(
            "Authorization", "SECRET_KEY " + properties.getSecretKey()
        );

        // 카카오로부터의 콜백은 pg_api의 컨트롤러로 고정 (order_id 포함)
        String pgApiApproveUrl = properties.getRedirect().getApprovalUrl() + "?order_id=" + orderId;
        String pgApiCancelUrl = properties.getRedirect().getCancelUrl() + "?order_id=" + orderId;
        String pgApiFailUrl = properties.getRedirect().getFailUrl() + "?order_id=" + orderId;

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
            // 클라이언트가 넘겨준 최종 리다이렉트 URL 정보를 TID와 함께 캐시
            KakaoTransactionInfo txInfo = KakaoTransactionInfo.builder()
                    .tid(response.getTid())
                    .orderId(orderId)
                    .userId(userId)
                    .approvalUrl(approvalUrl)
                    .cancelUrl(cancelUrl)
                    .failUrl(failUrl)
                    .build();
            
            txCache.put(orderId, txInfo);
            log.info("Payment Ready success: tid={}, client callback stored", response.getTid());
        }
        
        return response;
    }

    /**
     * 결제 승인 (Approve API 호출)
     */
    public KakaoApproveResponse approve(String orderId, String pgToken) {
        String url = properties.getBaseUrl() + "/online/v1/payment/approve";
        KakaoTransactionInfo txInfo = txCache.get(orderId);
        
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
        return txCache.get(orderId);
    }

    public void removeTransactionInfo(String orderId) {
        txCache.remove(orderId);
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
