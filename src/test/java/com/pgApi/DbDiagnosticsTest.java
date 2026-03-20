package com.pgApi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("local")
public class DbDiagnosticsTest {

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Test
    public void testDiagnostics() {
        System.out.println("=== CLEANUP START ===");

        try {
            // 삭제 전 건수 확인
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM aitf.payment WHERE payment_id IS NULL",
                Integer.class
            );
            System.out.println("payment_id가 NULL인 레코드 수: " + count);

            // 삭제 실행
            int deleted = jdbcTemplate.update(
                "DELETE FROM aitf.payment WHERE payment_id IS NULL"
            );
            System.out.println("삭제된 레코드 수: " + deleted);

            // 검증
            Integer remaining = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM aitf.payment WHERE payment_id IS NULL",
                Integer.class
            );
            System.out.println("삭제 후 남은 NULL 레코드 수: " + remaining);

            System.out.println("=== CLEANUP COMPLETE ===");
        } catch (Exception e) {
            System.err.println("CLEANUP FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
