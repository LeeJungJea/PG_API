package com.pgApi.payment.gateway.controller;

import com.pgApi.payment.kakao.model.KakaoReadyResponse;
import com.pgApi.payment.kakao.model.Payment;
import com.pgApi.payment.kakao.repository.PaymentRepository;
import com.pgApi.payment.kakao.service.KakaoPayService;
import com.pgApi.payment.toss.service.TossPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pgApi.payment.kakao.model.KakaoCancelResponse;
import com.pgApi.payment.gateway.model.UnifiedCancelResponse;
import java.util.HashMap;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/pay")
@RequiredArgsConstructor
public class PaymentGatewayController {

    private final KakaoPayService kakaoPayService;
    private final TossPayService tossPayService;
    private final PaymentRepository paymentRepository;

    /**
     * 통합 결제 준비 (Ready)
     * paymentMethodId 에 따라 각 PG사 모듈로 분기합니다.
     */
    @PostMapping("/ready")
    public ResponseEntity<?> ready(@RequestParam String paymentMethodId,
                                   @RequestParam(required = false) String orderId,
                                   @RequestParam String userId,
                                   @RequestParam String itemName,
                                   @RequestParam int amount,
                                   @RequestParam(required = false) String approvalUrl,
                                   @RequestParam(required = false) String cancelUrl,
                                   @RequestParam(required = false) String failUrl) {
        log.info("Unified Pay Ready: method={}, orderId={}, amount={}", paymentMethodId, orderId, amount);

        if (orderId == null || orderId.isEmpty()) {
            orderId = UUID.randomUUID().toString();
        }

        try {
            if ("kakaoPay".equals(paymentMethodId)) {
                // 카카오페이 로직 호출 (이 내부에서 DB 저장 및 통신 수행됨)
                KakaoReadyResponse response = kakaoPayService.ready(
                        orderId, userId, itemName, amount, approvalUrl, cancelUrl, failUrl);
                
                // 일관된 응답 포맷
                Map<String, Object> result = new HashMap<>();
                if (response != null && response.getNextRedirectPcUrl() != null) {
                    result.put("next_redirect_pc_url", response.getNextRedirectPcUrl());
                    result.put("orderId", orderId);
                    return ResponseEntity.ok(result);
                } else {
                    return ResponseEntity.status(500).body("KakaoPay Ready Failed");
                }
                
            } else if ("tossPay".equals(paymentMethodId)) {
                // 토스페이먼츠 로직 (자체 브릿지 페이지를 redirect_url로 반환)
                Payment payment = Payment.builder()
                        .orderId(orderId)
                        .userId(userId)
                        .amt((long) amount)
                        .status("READY")
                        .paymentMethodId("tossPay")
                        // 토스는 승인/실패/취소 URL을 checkout 화면단(JS) 또는 그 이후 로직에서 직접 제어하지만
                        // 필요하다면 Payment에 저장해둘 수 있습니다. (현재 TossPayController에서는 미사용)
                        .approvalUrl(approvalUrl)
                        .cancelUrl(cancelUrl)
                        .failUrl(failUrl)
                        .createdAt(LocalDateTime.now(ZoneId.of("Asia/Seoul"))) // KST 강제 지정
                        .build();
                paymentRepository.save(payment);

                // test_payment.html과 같은 클라이언트가 리다이렉트할 Toss Checkout 화면 위젯 URL
                String redirectUrl = "/api/toss/pay/checkout?orderId=" + orderId 
                                     + "&amount=" + amount 
                                     + "&orderName=" + (itemName != null ? itemName : "Toss Payment");

                Map<String, Object> result = new HashMap<>();
                result.put("next_redirect_pc_url", redirectUrl);
                result.put("orderId", orderId);
                return ResponseEntity.ok(result);
                
            } else {
                return ResponseEntity.badRequest().body("Unsupported payment method: " + paymentMethodId);
            }
        } catch (Exception e) {
            log.error("Unified Pay Ready Error:", e);
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    /**
     * 통합 결제 취소 (Cancel)
     * DB에서 주문 번호를 조회하여 결제 수단을 파악한 뒤, 해당 PG사 취소 API 호출
     */
    @PostMapping("/cancel")
    public ResponseEntity<?> cancel(@RequestParam String orderId,
                                    @RequestParam int cancelAmount,
                                    @RequestParam(required = false, defaultValue = "고객 변심") String cancelReason) {
        log.info("Unified Pay Cancel: orderId={}, amount={}, reason={}", orderId, cancelAmount, cancelReason);

        Payment payment = paymentRepository.findById(orderId).orElse(null);
        if (payment == null) {
            return ResponseEntity.badRequest().body("Order not found: " + orderId);
        }

        String paymentMethod = payment.getPaymentMethodId();
        String paymentKey = payment.getPaymentId(); // Kakao: tid, Toss: paymentKey
        
        if (paymentKey == null) {
             return ResponseEntity.badRequest().body("Payment Reference (TID/PaymentKey) not found for order.");
        }

        try {
            if ("kakaoPay".equals(paymentMethod)) {
                // 카카오페이 취소
                KakaoCancelResponse cancelResponse = kakaoPayService.cancel(paymentKey, cancelAmount);
                if (cancelResponse != null) {
                    payment.setStatus("CANCEL");
                    paymentRepository.save(payment);
                    
                    UnifiedCancelResponse unifiedRes = UnifiedCancelResponse.builder()
                            .orderId(cancelResponse.getPartnerOrderId())
                            .paymentMethodId("kakaoPay")
                            .status("CANCELED")
                            .cancelAmount(cancelResponse.getApprovedCancelAmount().getTotal())
                            .remainAmount(cancelResponse.getCancelAvailableAmount().getTotal())
                            .canceledAt(cancelResponse.getCanceledAt() != null ? cancelResponse.getCanceledAt().toString() : null)
                            .paymentId(cancelResponse.getTid())
                            .build();

                    return ResponseEntity.ok(unifiedRes);
                } else {
                    return ResponseEntity.status(500).body("KakaoPay Cancel Failed");
                }
                
            } else if ("tossPay".equals(paymentMethod)) {
                // 토스페이 취소
                Map<String, Object> cancelResponse = tossPayService.cancelPayment(paymentKey, cancelReason);
                if (cancelResponse != null) {
                    payment.setStatus("CANCEL");
                    paymentRepository.save(payment);
                    
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> cancels = (List<Map<String, Object>>) cancelResponse.get("cancels");
                    Map<String, Object> recentCancel = (cancels != null && !cancels.isEmpty()) ? cancels.get(cancels.size() - 1) : new HashMap<>();
                    
                    UnifiedCancelResponse unifiedRes = UnifiedCancelResponse.builder()
                            .orderId((String) cancelResponse.get("orderId"))
                            .paymentMethodId("tossPay")
                            .status((String) cancelResponse.get("status"))
                            .cancelAmount((Integer) recentCancel.get("cancelAmount"))
                            .remainAmount((Integer) cancelResponse.get("balanceAmount"))
                            .canceledAt((String) recentCancel.get("canceledAt"))
                            .paymentId((String) cancelResponse.get("paymentKey"))
                            .build();

                    return ResponseEntity.ok(unifiedRes);
                } else {
                     return ResponseEntity.status(500).body("TossPay Cancel Failed");
                }
                
            } else {
                return ResponseEntity.badRequest().body("Cannot cancel. Unsupported payment method: " + paymentMethod);
            }
        } catch (Exception e) {
            log.error("Unified Pay Cancel Error:", e);
            return ResponseEntity.status(500).body("Cancel Error: " + e.getMessage());
        }
    }

    /**
     * 통합 결제 상태 조회
     */
    @GetMapping("/status/{orderId}")
    public ResponseEntity<?> getStatus(@PathVariable String orderId) {
        log.info("Unified Pay Status Inquiry: orderId={}", orderId);
        
        Payment payment = paymentRepository.findById(orderId).orElse(null);
        if (payment == null) {
            return ResponseEntity.status(404).body("Order not found: " + orderId);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", payment.getOrderId());
        result.put("userId", payment.getUserId());
        result.put("amount", payment.getAmt());
        result.put("status", payment.getStatus());
        result.put("paymentMethodId", payment.getPaymentMethodId());
        result.put("paymentId", payment.getPaymentId()); // tid or paymentKey
        result.put("createdAt", payment.getCreatedAt());
        result.put("approvalAt", payment.getApprovalAt());

        return ResponseEntity.ok(result);
    }
}
