package com.pgApi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Getter;
import lombok.Setter;

@Configuration
@ConfigurationProperties(prefix = "payment.kakao")
@Getter
@Setter
public class KakaoPayProperties {
    private String secretKey;
    private String cid;
    private String baseUrl;
    private Redirect redirect;

    @Getter
    @Setter
    public static class Redirect {
        private String approvalUrl;
        private String cancelUrl;
        private String failUrl;
    }
}
