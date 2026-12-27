-- History: find the transactions of one wallet, also by date
create index idx_transactions_from_wallet on transactions (from_wallet_id, created_at);
create index idx_transactions_to_wallet   on transactions (to_wallet_id, created_at);

-- Balance check: find the ledger lines of one wallet
create index idx_ledger_entries_wallet on ledger_entries (wallet_id);