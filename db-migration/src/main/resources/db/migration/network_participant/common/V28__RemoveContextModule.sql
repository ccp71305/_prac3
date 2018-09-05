
-- Remove inactive module codes

DELETE FROM `Module` where `code` = 'BillOfLading';
DELETE FROM `Module` where `code` = 'eInvoice';
DELETE FROM `Module` where `code` = 'Pipeline';
DELETE FROM `Module` where `code` = 'ShippingInstruction';
