-- 초기 결제 수단 데이터 삽입 (aitf.payment_method)

INSERT INTO aitf.payment_method (payment_method_id, payment_method_nm, is_active)
VALUES 
    ('kakaoPay', '카카오페이', true),
    ('tossPay', '토스페이', true),
    ('creditcard', '신용카드', true),
    ('onepay', '원페이', true)
ON CONFLICT (payment_method_id) 
DO UPDATE SET payment_method_nm = EXCLUDED.payment_method_nm, 
              is_active = EXCLUDED.is_active;
