package com.pgApi.payment.kakao.repository;

import com.pgApi.payment.kakao.model.KakaoTransactionInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KakaoTransactionRepository extends JpaRepository<KakaoTransactionInfo, String> {
}
