package com.pgApi.payment.toss.controller;

import com.pgApi.payment.kakao.model.Payment;
import com.pgApi.payment.kakao.repository.PaymentRepository;
import com.pgApi.payment.toss.service.TossPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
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
    public String checkout(@RequestParam String orderId,
                           @RequestParam int amount,
                           @RequestParam String orderName,
                           Model model) {
        model.addAttribute("clientKey", clientKey);
        model.addAttribute("orderId", orderId);
        model.addAttribute("amount", amount);
        model.addAttribute("orderName", orderName);
        return "payment/toss_checkout";
    }

    /**
     * 결제 승인 성공 처리
     */
    @GetMapping("/success")
    public RedirectView success(@RequestParam String paymentKey,
                                @RequestParam String orderId,
                                @RequestParam String amount) {
        log.info("Toss success redirect: paymentKey={}, orderId={}", paymentKey, orderId);

        // Toss API 승인 호출
        Map<String, Object> confirmResult = tossPayService.confirmPayment(paymentKey, orderId, amount);

        if (confirmResult != null) {
            // 가맹점 결과 페이지로 리다이렉트 (카카오페이와 유사한 방식)
            return new RedirectView("http://localhost:3000/payment/result?pgId=tossPay&orderId=" + orderId + "&status=SUCCESS");
        } else {
            return new RedirectView("http://localhost:3000/payment/result?pgId=tossPay&orderId=" + orderId + "&status=FAIL");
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
        return new RedirectView("http://localhost:3000/payment/result?pgId=tossPay&orderId=" + orderId + "&status=FAIL&message=" + message);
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
