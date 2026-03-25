package com.pgApi.payment.toss.service;

import com.pgApi.payment.kakao.model.Payment;
import com.pgApi.payment.kakao.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TossPayService {

    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${payment.toss.client-key}")
    private String clientKey;

    @Value("${payment.toss.secret-key}")
    private String secretKey;

    @Value("${payment.toss.base-url}")
    private String baseUrl;

    /**
     * 결제 승인 확인 (Confirm Payment)
     */
    @Transactional
    public Map<String, Object> confirmPayment(String paymentKey, String orderId, String amount) {
        log.info("Toss confirmPayment: paymentKey={}, orderId={}, amount={}", paymentKey, orderId, amount);

        String url = baseUrl + "/v1/payments/confirm";

        HttpHeaders headers = new HttpHeaders();
        String authorization = Base64.getEncoder().encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + authorization);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = new HashMap<>();
        body.put("paymentKey", paymentKey);
        body.put("orderId", orderId);
        body.put("amount", amount);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(url, entity, (Class<Map<String, Object>>) (Class<?>) Map.class);
            log.info("Toss confirm response: {}", response.getBody());

            if (response.getStatusCode() == HttpStatus.OK) {
                // DB 업데이트 - paymentKey를 payment_id에 저장
                Optional<Payment> optionalPayment = paymentRepository.findById(orderId);
                if (optionalPayment.isPresent()) {
                    Payment payment = optionalPayment.get();
                    payment.setStatus("APPROVAL"); // SUCCESS -> APPROVAL
                    payment.setPaymentId(paymentKey); // Toss의 paymentKey를 payment_id에 저장
                    String approvedAtStr = (String) response.getBody().get("approvedAt");
                    if (approvedAtStr != null) {
                        payment.setApprovalAt(java.time.OffsetDateTime.parse(approvedAtStr).toLocalDateTime());
                    }
                    paymentRepository.saveAndFlush(payment);
                    log.info("Toss payment confirmed and saved: orderId={}, paymentKey={}", orderId, paymentKey);
                } else {
                    log.error("Payment not found in DB for orderId={}", orderId);
                }
                return response.getBody();
            }
        } catch (Exception e) {
            log.error("Toss confirm error: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 결제 취소 (Cancel Payment)
     */
    @Transactional
    public Map<String, Object> cancelPayment(String paymentKey, String cancelReason) {
        log.info("Toss cancelPayment: paymentKey={}, reason={}", paymentKey, cancelReason);

        String url = baseUrl + "/v1/payments/" + paymentKey + "/cancel";

        HttpHeaders headers = new HttpHeaders();
        String authorization = Base64.getEncoder().encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + authorization);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = new HashMap<>();
        body.put("cancelReason", cancelReason);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(url, entity, (Class<Map<String, Object>>) (Class<?>) Map.class);
            log.info("Toss cancel response: {}", response.getBody());

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.error("Toss cancel error: {}", e.getMessage());
        }
        return null;
    }
}
