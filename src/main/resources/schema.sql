-- pg_api: 카카오페이 연동을 위한 테이블 자동 확장 스크립트

-- 1. payment 테이블 확장
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS amt BIGINT;
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS payment_method_id VARCHAR(50);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS payment_id VARCHAR(100);
-- Force type change if they existed as numeric
ALTER TABLE IF EXISTS aitf.payment ALTER COLUMN payment_id TYPE VARCHAR(100);
ALTER TABLE IF EXISTS aitf.payment ALTER COLUMN payment_method_id TYPE VARCHAR(50);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS approval_url VARCHAR(500);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS cancel_url VARCHAR(500);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS fail_url VARCHAR(500);
ALTER TABLE IF EXISTS aitf.payment ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 2. payment 테이블 및 컬럼 주석 추가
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

-- 3. payment_method 테이블 확인 및 보완
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS payment_method_id VARCHAR(50);
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS code VARCHAR(50);
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS method_name VARCHAR(100);
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE;
ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 데이터 마이그레이션 (payment_method_id가 null인 경우 code값으로 채움)
UPDATE aitf.payment_method SET payment_method_id = code WHERE payment_method_id IS NULL;

-- 중복 ID 정리 및 PK 변경
ALTER TABLE IF EXISTS aitf.payment_method DROP COLUMN IF EXISTS payment_methods_id;

DO $$ 
BEGIN 
    -- 기존 PK 제약 조건 삭제 (이름을 모를 경우를 대비하여 information_schema 조회)
    IF EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE table_schema = 'aitf' AND table_name = 'payment_method' AND constraint_type = 'PRIMARY KEY') THEN
        EXECUTE (
            'ALTER TABLE aitf.payment_method DROP CONSTRAINT ' || 
            (SELECT constraint_name 
             FROM information_schema.table_constraints 
             WHERE table_schema = 'aitf' AND table_name = 'payment_method' AND constraint_type = 'PRIMARY KEY' 
             LIMIT 1)
        );
    END IF;

    -- payment_method_id (VARCHAR)를 PK로 지정
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE table_schema = 'aitf' AND table_name = 'payment_method' AND constraint_type = 'PRIMARY KEY') THEN
        ALTER TABLE aitf.payment_method ADD PRIMARY KEY (payment_method_id);
    END IF;
END $$;

-- 4. payment_method 테이블 및 컬럼 주석 추가
COMMENT ON TABLE aitf.payment_method IS '결제 수단 기준 정보 테이블';
COMMENT ON COLUMN aitf.payment_method.payment_method_id IS '결제 수단 식별자 (PK)';
COMMENT ON COLUMN aitf.payment_method.code IS '결제 수단 코드 (예: kakao)';
COMMENT ON COLUMN aitf.payment_method.method_name IS '결제 수단 표시 명칭';
COMMENT ON COLUMN aitf.payment_method.is_active IS '활성화 여부';
COMMENT ON COLUMN aitf.payment_method.is_deleted IS '삭제 여부';
COMMENT ON COLUMN aitf.payment_method.created_at IS '데이터 등록 시각';
