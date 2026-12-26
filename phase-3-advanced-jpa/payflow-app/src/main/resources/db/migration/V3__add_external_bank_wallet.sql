alter table wallets add column type varchar(20) not null default 'USER';

-- only the external bank wallet has no owner and no balance
alter table wallets alter column user_id drop not null;
alter table wallets alter column balance drop not null;
alter table wallets add constraint wallet_type_rules check (
    (type = 'USER' and user_id is not null and balance is not null)
    or
    (type = 'EXTERNAL_BANK' and user_id is null and balance is null)
);

create unique index only_one_external_bank on wallets (type) where type = 'EXTERNAL_BANK';

insert into wallets (type, version, currency, created_at, updated_at)
values ('EXTERNAL_BANK', 0, 'INR', now(), now());