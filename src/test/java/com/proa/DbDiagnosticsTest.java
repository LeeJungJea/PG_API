package com.proa;

import com.pgApi.payment.kakao.model.Payment;
import com.pgApi.payment.kakao.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDateTime;

@SpringBootTest
@ActiveProfiles("local")
public class DbDiagnosticsTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    public void testSavePayment() {
        String testOrderId = "DIAG-" + System.currentTimeMillis();
        Payment payment = Payment.builder()
                .orderId(testOrderId)
                .userId("test-user")
                .amt(1000L)
                .paymentMethodId("kakaoPay")
                .status("READY")
                .createdAt(LocalDateTime.now())
                .build();
        
        try {
            System.out.println("Starting save test for ID: " + testOrderId);
            paymentRepository.save(payment);
            System.out.println("Save successful!");
        } catch (Exception e) {
            System.err.println("Save FAILED: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { paymentRepository.deleteById(testOrderId); } catch (Exception ignore) {}
        }
    }
}
