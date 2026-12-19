INSERT INTO `payment_methods` (member_id, ext_pay_provider, method_type, provider_token, default_method,
                               status, created_at, created_by, updated_at, updated_by)
SELECT 1,
       'TEST',
       'TEST',
       null,
       false,
       'ACTIVE',
       now(),
       'system',
       now(),
       'system' WHERE NOT EXISTS (
   SELECT 1 FROM `payment_methods`
   WHERE member_id = 1 AND ext_pay_provider = 'TEST' AND method_type = 'TEST'
 );
