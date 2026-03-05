--Найти ТОП-5 счетов по количеству транзакций за последний месяц
select from_account, count(*) as tx_count
from transactions
where created_at >= now() - interval '1 month'
group by from_account
order by tx_count desc
limit 5;

--Посчитать общую сумму переводов за выбранный период
select sum(amount) as total_transfers
from transactions
where created_at between '2026-03-01' and '2026-03-05';

--Найти счета с отрицательным балансом
select * from accounts where balance < 0

--Индекс для ускорения поиска по счетам (используется в запросе 1)
--Ускоряет группировку по счетам в топ-5 запросе.
CREATE INDEX IF NOT EXISTS idx_transactions_accounts
ON transactions(from_account, to_account);