package com.pgApi.payment.kakao.controller;

import com.pgApi.payment.kakao.repository.PaymentRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.stereotype.Controller;
import com.pgApi.payment.kakao.model.*;
import com.pgApi.payment.kakao.service.KakaoPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/api/kakao/pay")
@RequiredArgsConstructor
public class KakaoPayController {

    private final KakaoPayService kakaoPayService;
    private final PaymentRepository paymentRepository;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        log.error("Global Controller Error: {}", e.getMessage(), e);
        return ResponseEntity.status(500).body("Global Controller Error: " + e.getMessage());
    }

    /**
     * 1단계: 결제 준비 (Ready)
     * 클라이언트(예: one_api)로부터 결제 정보와 결과 리다이렉트 URL을 받습니다.
     */
    @PostMapping("/ready")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> ready(@RequestParam String orderId, 
                                    @RequestParam String userId, 
                                    @RequestParam String itemName, 
                                    @RequestParam int amount,
                                    @RequestParam(required = false) String approvalUrl,
                                    @RequestParam(required = false) String cancelUrl,
                                    @RequestParam(required = false) String failUrl) {
        log.info("Step 1: Received ready request for Order: {}. Client Callback: {}", orderId, approvalUrl);
        try {
            KakaoReadyResponse response = kakaoPayService.ready(orderId, userId, itemName, amount, approvalUrl, cancelUrl, failUrl);
            return org.springframework.http.ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Ready request failed: {}", e.getMessage(), e);
            return org.springframework.http.ResponseEntity.status(500).body("Ready Error: " + e.getMessage());
        }
    }

    /**
     * 2단계: 결제 승인 (Approve) - Callback
     * 카카오 인증 후 pg_api로 리다이렉트된 주소입니다. 승인 처리 후 클라이언트의 URL로 최종 리다이렉트합니다.
     */
    @GetMapping("/approve")
    public String approve(@RequestParam("order_id") String orderId,
                          @RequestParam("pg_token") String pgToken) {
        log.info("Step 2: Approved by user. Token recived for Order: {}", orderId);
        
        Payment payment = kakaoPayService.getTransactionInfo(orderId);
        // 클라이언트 URL이 없으면 테스트 결과 페이지로 기본값 설정
        String clientBaseUrl = (payment != null && payment.getApprovalUrl() != null) 
                                ? payment.getApprovalUrl() : "/test_result.html";

        try {
            // 카카오 승인 API 호출
            KakaoApproveResponse response = kakaoPayService.approve(orderId, pgToken);
            
            // 클라이언트 리다이렉트 주소 구성 (표준 파라미터 포함)
            return "redirect:" + UriComponentsBuilder.fromUriString(clientBaseUrl)
                    .queryParam("pgId", "kakaoPay")
                    .queryParam("status", "SUCCESS")
                    .queryParam("tid", response.getTid())
                    .queryParam("orderId", response.getPartnerOrderId())
                    .queryParam("amount", response.getAmount().getTotal())
                    .toUriString();
        } catch (Exception e) {
            log.error("Final approval failed: {}", e.getMessage());
            // DB에 FAIL 상태 저장
            Payment failPayment = kakaoPayService.getTransactionInfo(orderId);
            if (failPayment != null) {
                failPayment.setStatus("FAIL");
                paymentRepository.save(failPayment);
            }
            return "redirect:" + UriComponentsBuilder.fromUriString(clientBaseUrl)
                    .queryParam("pgId", "kakaoPay")
                    .queryParam("status", "FAIL")
                    .queryParam("message", e.getMessage())
                    .toUriString();
        }
    }

    /**
     * 사용자가 결제창을 닫거나 취소한 경우
     */
    @GetMapping("/cancel")
    public String cancel(@RequestParam("order_id") String orderId) {
        log.info("User canceled payment during authorization for order: {}", orderId);
        Payment payment = kakaoPayService.getTransactionInfo(orderId);
        String clientBaseUrl = (payment != null && payment.getCancelUrl() != null) 
                                ? payment.getCancelUrl() : "/test_result.html";
        // DB에 CANCEL 상태 저장
        if (payment != null) {
            payment.setStatus("CANCEL");
            paymentRepository.save(payment);
        }
        return "redirect:" + UriComponentsBuilder.fromUriString(clientBaseUrl)
                .queryParam("pgId", "kakaoPay")
                .queryParam("status", "CANCEL")
                .queryParam("orderId", orderId)
                .toUriString();
    }

    /**
     * 인증 과정에서 오류가 발생한 경우
     */
    @GetMapping("/fail")
    public String fail(@RequestParam("order_id") String orderId) {
        log.error("Authorization failed for order: {}", orderId);
        Payment payment = kakaoPayService.getTransactionInfo(orderId);
        String clientBaseUrl = (payment != null && payment.getFailUrl() != null) 
                                ? payment.getFailUrl() : "/test_result.html";
        // DB에 FAIL 상태 저장
        if (payment != null) {
            payment.setStatus("FAIL");
            paymentRepository.save(payment);
        }
        return "redirect:" + UriComponentsBuilder.fromUriString(clientBaseUrl)
                .queryParam("pgId", "kakaoPay")
                .queryParam("status", "FAIL")
                .queryParam("orderId", orderId)
                .toUriString();
    }


    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @GetMapping(value = "/check-db", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public java.util.Map<String, Object> checkDb() {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        
        // 컬럼 정보 및 타입 확인
        String paymentSql = "SELECT column_name, data_type FROM information_schema.columns WHERE table_schema = 'aitf' AND table_name = 'payment' ORDER BY ordinal_position";
        result.put("payment_columns", jdbcTemplate.queryForList(paymentSql));
        
        String methodSql = "SELECT column_name, data_type FROM information_schema.columns WHERE table_schema = 'aitf' AND table_name = 'payment_method' ORDER BY ordinal_position";
        result.put("payment_method_columns", jdbcTemplate.queryForList(methodSql));
        
        // 주석(Comment) 확인
        try {
            String commentSql = "SELECT c.column_name, pg_catalog.col_description(t.oid, c.ordinal_position) AS description " +
                                "FROM information_schema.columns c " +
                                "JOIN pg_catalog.pg_class t ON t.relname = c.table_name " +
                                "JOIN pg_catalog.pg_namespace n ON n.oid = t.relnamespace AND n.nspname = c.table_schema " +
                                "WHERE c.table_schema = 'aitf' AND c.table_name IN ('payment', 'payment_method')";
            result.put("comments", jdbcTemplate.queryForList(commentSql));
        } catch (Exception e) {
            result.put("comments_error", e.getMessage());
        }
        
        return result;
    }

    @PostMapping("/cancel-action")
    @ResponseBody
    public KakaoCancelResponse cancelAction(@RequestParam String tid, @RequestParam int amount) {
        return kakaoPayService.cancel(tid, amount);
    }
}
