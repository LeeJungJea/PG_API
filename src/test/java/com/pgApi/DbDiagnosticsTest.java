package com.pgApi;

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

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Test
    public void testDiagnostics() {
        System.out.println("=== DIAGNOSTICS START ===");
        
        try {
            System.out.println("Checking 'aitf.payment' columns...");
            String sql = "SELECT column_name, data_type FROM information_schema.columns WHERE table_schema = 'aitf' AND table_name = 'payment'";
            jdbcTemplate.queryForList(sql).forEach(System.out::println);

            System.out.println("\nChecking 'aitf.payment_method' columns...");
            String sql2 = "SELECT column_name, data_type FROM information_schema.columns WHERE table_schema = 'aitf' AND table_name = 'payment_method'";
            jdbcTemplate.queryForList(sql2).forEach(System.out::println);

            System.out.println("\nAttempting to save dummy Payment...");
            Payment p = Payment.builder()
                    .orderId("DIAG-" + System.currentTimeMillis())
                    .userId("diag-user").amt(100L).status("READY").build();
            paymentRepository.save(p);
            System.out.println("Save dummy Payment SUCCESS!");
        } catch (Exception e) {
            System.err.println("DIAGNOSTICS FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
