--очистка (если нужно)
DELETE FROM transactions;
DELETE FROM accounts;

-- тестовые счета
INSERT INTO accounts (account_number, balance, status) VALUES
('ACC001', 5000.00, 'ACTIVE'),
('ACC002', 3000.00, 'ACTIVE'),
('ACC003', 1000.00, 'ACTIVE'),
('ACC004', -500.00, 'ACTIVE'),
('ACC005', 10000.00, 'BLOCKED');

-- тестовые транзакции
INSERT INTO transactions (from_account, to_account, amount, status, created_at) VALUES
('ACC001', 'ACC002', 500.00, 'SUCCESS', NOW() - INTERVAL '5 days'),
('ACC002', 'ACC003', 250.00, 'SUCCESS', NOW() - INTERVAL '4 days'),
('ACC001', 'ACC003', 1000.00, 'SUCCESS', NOW() - INTERVAL '3 days'),
('ACC003', 'ACC001', 150.00, 'SUCCESS', NOW() - INTERVAL '2 days'),
('ACC001', 'ACC002', 750.00, 'SUCCESS', NOW() - INTERVAL '1 day');