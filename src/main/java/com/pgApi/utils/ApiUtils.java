package com.pgApi.utils;

import java.util.Map;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

/**
 * 보안 및 리소스 관리가 강화된 API 통신 유틸리티
 */
@Slf4j
@Component
public class ApiUtils {

    private final RestTemplate restTemplate;

    public ApiUtils() {
        // 1. 리소스 최적화: 커넥션 풀링 설정 (Apache HttpClient)
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(200);        // 최대 전체 커넥션 수
        connectionManager.setDefaultMaxPerRoute(20); // 호스트당 최대 커넥션 수

        CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .build();

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        
        // 2. 타임아웃 설정: 리소스 고갈 방지 및 사용자 요구사항 반영
        // 10분은 매우 긴 시간이므로, 운영 환경에서는 API 성격에 따라 단축을 권장합니다.
        int timeout = 10 * 60 * 1000; 
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        factory.setConnectionRequestTimeout(5000); // 풀에서 커넥션 획득 대기 시간 (5초)

        this.restTemplate = new RestTemplate(factory);
        log.info("ApiUtils initialized with Connection Pooling and Production-ready settings.");
    }

    /**
     * POST JSON 요청 (제네릭 지원)
     * 
     * @param <T> 응답 객체 타입
     * @param url 대상 URL
     * @param headers 선택적 헤더
     * @param params 요청 본문 데이터
     * @param responseType 응답 클래스 타입
     * @return 역직렬화된 응답 객체
     */
    public <T> T postJson(String url, Map<String, String> headers, Object params, Class<T> responseType) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        
        if (headers != null && !headers.isEmpty()) {
            headers.forEach((key, value) -> {
                if (value != null) {
                    httpHeaders.add(key, value);
                }
            });
        }

        HttpEntity<Object> entity = new HttpEntity<>(params, httpHeaders);
        
        try {
            log.info("Sending JSON POST request to {}", url);
            ResponseEntity<T> response = restTemplate.postForEntity(url, entity, responseType);
            return response.getBody();
        } catch (HttpStatusCodeException e) {
            // 3. 보안 및 디버깅: 에러 상세 로깅 (민감 정보 제외)
            log.error("API call failed at {}: Status={}, ResponseBody={}", 
                    url, e.getStatusCode(), e.getResponseBodyAsString());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during API call at {}: {}", url, e.getMessage());
            throw e;
        }
    }

    /**
     * 하위 호환성을 위한 기본 메서드 (Map 반환)
     */
    public Map<String, Object> postJson(String url, Map<String, String> headers, Object params) {
        return postJson(url, headers, params, Map.class);
    }
}
