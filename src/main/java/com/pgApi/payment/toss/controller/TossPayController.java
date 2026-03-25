package com.pgApi.payment.toss.controller;

import com.pgApi.payment.kakao.model.Payment;
import com.pgApi.payment.kakao.repository.PaymentRepository;
import com.pgApi.payment.toss.service.TossPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Controller
@RequestMapping("/api/toss/pay")
@RequiredArgsConstructor
public class TossPayController {

    private final PaymentRepository paymentRepository;
    private final TossPayService tossPayService;

    @Value("${payment.toss.client-key}")
    private String clientKey;

    /**
     * 결제 준비 (/ready)
     * 가맹점에서 결제 시작 시 호출
     */
    @PostMapping("/ready")
    @ResponseBody
    public Map<String, Object> ready(@RequestParam String userId,
                                   @RequestParam int amount,
                                   @RequestParam String orderName) {
        log.info("Toss ready: userId={}, amount={}, orderName={}", userId, amount, orderName);

        String orderId = UUID.randomUUID().toString();

        // 1. DB에 READY 상태로 저장
        Payment payment = Payment.builder()
                .orderId(orderId)
                .userId(userId)
                .amt((long) amount)
                .status("READY")
                .paymentMethodId("tossPay")
                .createdAt(LocalDateTime.now(ZoneId.of("Asia/Seoul"))) // KST 강제 지정
                .build();
        paymentRepository.save(payment);

        // 2. 결제창(checkout)으로 이동할 URL 반환
        // 실제 운영 환경에서는 절대 경로 사용 권장
        String redirectUrl = "/api/toss/pay/checkout?orderId=" + orderId + "&amount=" + amount + "&orderName=" + orderName;

        Map<String, Object> result = new HashMap<>();
        result.put("next_redirect_pc_url", redirectUrl); // 카카오와 필드명 맞춤
        result.put("orderId", orderId);
        
        return result;
    }

    /**
     * 결제창 (Checkout Bridge Page)
     */
    @GetMapping("/checkout")
    public RedirectView checkout(@RequestParam String orderId,
                           @RequestParam int amount,
                           @RequestParam String orderName) {
        try {
            String encodedOrderName = java.net.URLEncoder.encode(orderName, "UTF-8");
            String url = String.format("/toss_checkout.html?v=%d&clientKey=%s&orderId=%s&amount=%d&orderName=%s",
                    System.currentTimeMillis(), clientKey, orderId, amount, encodedOrderName);
            return new RedirectView(url);
        } catch (Exception e) {
            return new RedirectView("/test_result.html?status=FAIL&message=EncodingError");
        }
    }

    /**
     * 결제 승인 성공 처리
     */
    @GetMapping("/success")
    public RedirectView success(@RequestParam String paymentKey,
                                @RequestParam String orderId,
                                @RequestParam String amount) {
        log.info("Toss success redirect: paymentKey={}, orderId={}", paymentKey, orderId);
        
        // 인증 후 콜백 진입 시 AUTH 상태로 업데이트
        Payment payment = paymentRepository.findById(orderId).orElse(null);
        if (payment != null) {
            payment.setStatus("AUTH");
            paymentRepository.save(payment);
        }

        // Toss API 승인 호출
        Map<String, Object> confirmResult = tossPayService.confirmPayment(paymentKey, orderId, amount);

        String redirectUrl = (payment != null && payment.getApprovalUrl() != null && !payment.getApprovalUrl().isEmpty())
                ? payment.getApprovalUrl() : "/test_result.html";

        if (confirmResult != null) {
            // 승인 후 최신 상태 조회를 위해 리프레시
            payment = paymentRepository.findById(orderId).orElse(payment);
            return new RedirectView(UriComponentsBuilder.fromUriString(redirectUrl)
                    .queryParam("pgId", "tossPay")
                    .queryParam("orderId", payment.getOrderId())
                    .queryParam("userId", payment.getUserId())
                    .queryParam("amt", payment.getAmt())
                    .queryParam("paymentMethodId", payment.getPaymentMethodId())
                    .queryParam("paymentId", payment.getPaymentId())
                    .queryParam("status", payment.getStatus())
                    .queryParam("approvalAt", payment.getApprovalAt())
                    .queryParam("createdAt", payment.getCreatedAt())
                    .queryParam("approvalUrl", payment.getApprovalUrl())
                    .queryParam("cancelUrl", payment.getCancelUrl())
                    .queryParam("failUrl", payment.getFailUrl())
                    .toUriString());
        } else {
            // 승인 실패 시 APPR FAIL 상태로 업데이트
            if (payment != null) {
                payment.setStatus("APPR FAIL");
                paymentRepository.save(payment);
            }
            String failUrl = (payment != null && payment.getFailUrl() != null && !payment.getFailUrl().isEmpty())
                    ? payment.getFailUrl() : "/test_result.html";
            return new RedirectView(failUrl + "?pgId=tossPay&orderId=" + orderId + "&status=APPR FAIL");
        }
    }

    /**
     * 결제 실패 처리
     */
    @GetMapping("/fail")
    public RedirectView fail(@RequestParam String code,
                             @RequestParam String message,
                             @RequestParam String orderId) {
        log.error("Toss pay fail: code={}, message={}, orderId={}", code, message, orderId);
        Payment payment = paymentRepository.findById(orderId).orElse(null);
        // DB에 FAIL 상태 저장
        if (payment != null) {
            payment.setStatus("AUTH FAIL"); // FAIL -> AUTH FAIL
            paymentRepository.save(payment);
        }
        String failUrl = (payment != null && payment.getFailUrl() != null && !payment.getFailUrl().isEmpty())
                ? payment.getFailUrl() : "/test_result.html";
        return new RedirectView(UriComponentsBuilder.fromUriString(failUrl)
                .queryParam("pgId", "tossPay")
                .queryParam("orderId", payment != null ? payment.getOrderId() : orderId)
                .queryParam("status", "AUTH FAIL")
                .queryParam("userId", payment != null ? payment.getUserId() : "")
                .queryParam("message", code)
                .toUriString());
    }

    /**
     * 결제 취소
     */
    @PostMapping("/cancel")
    @ResponseBody
    public Map<String, Object> cancel(@RequestParam String paymentKey,
                                    @RequestParam String reason) {
        return tossPayService.cancelPayment(paymentKey, reason);
    }
}
