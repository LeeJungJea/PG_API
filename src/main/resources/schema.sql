-- pg_api: 카카오페이 연동을 위한 테이블 구성 스크립트 (최신화 버전)

-- 1. payment 테이블 (결제 내역 정보)
CREATE TABLE IF NOT EXISTS aitf.payment (
    order_id VARCHAR(100) PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    amt BIGINT,
    payment_method_id VARCHAR(50),
    payment_id VARCHAR(100),
    status VARCHAR(20),
    paid_at TIMESTAMP,
    vat BIGINT,
    fee BIGINT,
    approval_url VARCHAR(500),
    cancel_url VARCHAR(500),
    fail_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 기존 테이블이 있을 경우 필드 누락 방지 및 타입 변환 (Idempotent)
ALTER TABLE IF EXISTS aitf.payment ALTER COLUMN order_id TYPE VARCHAR(100) USING order_id::text;
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS user_id VARCHAR(100);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS amt BIGINT;
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS payment_method_id VARCHAR(50);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS payment_id VARCHAR(100);
ALTER TABLE IF EXISTS aitf.payment ALTER COLUMN payment_id DROP NOT NULL;
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS status VARCHAR(20);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS paid_at TIMESTAMP;
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS vat BIGINT;
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS fee BIGINT;
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS approval_url VARCHAR(500);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS cancel_url VARCHAR(500);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS fail_url VARCHAR(500);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 2. payment 테이블 주석
COMMENT ON TABLE aitf.payment IS '결제 내역 정보 테이블 (카카오페이 등)';
COMMENT ON COLUMN aitf.payment.order_id IS '가맹점 주문번호 (PK)';
COMMENT ON COLUMN aitf.payment.user_id IS '가맹점 사용자 ID';
COMMENT ON COLUMN aitf.payment.amt IS '결제 금액';
COMMENT ON COLUMN aitf.payment.payment_method_id IS '결제 수단 식별자 (예: kakao)';
COMMENT ON COLUMN aitf.payment.payment_id IS '외부 결제 고유 번호 (카카오 TID 등)';
COMMENT ON COLUMN aitf.payment.status IS '결제 상태 (READY, SUCCESS, FAIL, CANCEL)';
COMMENT ON COLUMN aitf.payment.paid_at IS '결제 완료 시각';
COMMENT ON COLUMN aitf.payment.vat IS '부가세';
COMMENT ON COLUMN aitf.payment.fee IS '수수료';
COMMENT ON COLUMN aitf.payment.approval_url IS '성공 시 리다이렉트 URL';
COMMENT ON COLUMN aitf.payment.cancel_url IS '취소 시 리다이렉트 URL';
COMMENT ON COLUMN aitf.payment.fail_url IS '실패 시 리다이렉트 URL';
COMMENT ON COLUMN aitf.payment.created_at IS '데이터 생성 시각';

-- 3. payment_method 테이블 (결제 수단 기준 정보)
CREATE TABLE IF NOT EXISTS aitf.payment_method (
    payment_method_id VARCHAR(50) PRIMARY KEY,
    payment_method_nm VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 기존 테이블이 있을 경우 필드 누락 방지 및 불필요 컬럼 삭제 (Idempotent)
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS payment_method_id VARCHAR(50);
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS payment_method_nm VARCHAR(100);
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE IF EXISTS aitf.payment_method DROP COLUMN IF EXISTS code;
ALTER TABLE IF EXISTS aitf.payment_method DROP COLUMN IF EXISTS method_name;
ALTER TABLE IF EXISTS aitf.payment_method DROP COLUMN IF EXISTS is_deleted;

-- 4. payment_method 테이블 주석
COMMENT ON TABLE aitf.payment_method IS '결제 수단 기준 정보 테이블';
COMMENT ON COLUMN aitf.payment_method.payment_method_id IS '결제 수단 식별자 (PK)';
COMMENT ON COLUMN aitf.payment_method.payment_method_nm IS '결제 수단명 (추가)';
COMMENT ON COLUMN aitf.payment_method.is_active IS '활성화 여부';
COMMENT ON COLUMN aitf.payment_method.created_at IS '데이터 등록 시각';
