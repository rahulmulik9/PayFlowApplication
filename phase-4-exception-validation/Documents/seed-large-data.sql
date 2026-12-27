begin;

-- 1. 1,000 test users. They use the same password as the admin
insert into users (full_name, email, password, role, active, created_at)
select 'Seed User ' || n,
       'seed' || n || '@payflow.com',
       (select password from users where email = 'admin@payflow.com'),
       'CUSTOMER', true, now() - interval '400 days'
from generate_series(1, 1000) n;

-- 2. One wallet for each of them
insert into wallets (user_id, balance, version, currency, created_at, updated_at)
select id, 0, 0, 'INR', created_at, created_at
from users
where email like 'seed%@payflow.com'
order by id;

-- A small helper list: number 1 to 1000 and the wallet id
create temporary table seed_wallets on commit drop as
select row_number() over (order by w.id) as n, w.id
from wallets w
join users u on u.id = w.user_id
where u.email like 'seed%@payflow.com';

-- 3. Everyone deposits 1,00,000 first
insert into transactions (to_wallet_id, type, amount, status, created_at)
select id, 'DEPOSIT', 100000, 'SUCCESS', now() - interval '400 days'
from seed_wallets;

-- 4. 1,00,000 transfers of 1 to 100 rupees, on random days of the last year
with random_transfers as materialized (
    select 1 + floor(random() * 1000)::int  as sender,
           1 + floor(random() * 999)::int   as step,   -- 1 to 999, so never the same person
           1 + floor(random() * 100)::int   as amount,
           now() - random() * interval '365 days' as created_at
    from generate_series(1, 100000)
)
insert into transactions (from_wallet_id, to_wallet_id, type, amount, status, created_at)
select f.id, t.id, 'TRANSFER', r.amount, 'SUCCESS', r.created_at
from random_transfers r
join seed_wallets f on f.n = r.sender
join seed_wallets t on t.n = (r.sender - 1 + r.step) % 1000 + 1;

-- 5. Ledger lines: money out, then money in
insert into ledger_entries (transaction_id, wallet_id, type, amount, created_at)
select id, from_wallet_id, 'DEBIT', amount, created_at
from transactions
where from_wallet_id in (select id from seed_wallets);

insert into ledger_entries (transaction_id, wallet_id, type, amount, created_at)
select id, to_wallet_id, 'CREDIT', amount, created_at
from transactions
where to_wallet_id in (select id from seed_wallets);

-- 6. Balance = all CREDIT - all DEBIT
update wallets w
set balance = s.total
from (select wallet_id, sum(case when type = 'CREDIT' then amount else -amount end) as total
      from ledger_entries
      group by wallet_id) s
where w.id = s.wallet_id
  and w.id in (select id from seed_wallets);

commit;