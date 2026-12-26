package com.rahul.payflow.entity;

/*
 * EXTERNAL_BANK = the users' own banks, outside our app (SBI, HDFC...).
 * There is only ONE such wallet, for all users together.
 *
 * Why: every money movement needs two sides.
 *   Deposit  1000 : EXTERNAL_BANK -1000, Rahul +1000 (Current bank)
 *   Withdraw  200 : Rahul -200((Current bank)), EXTERNAL_BANK +200
 *   Transfer  500 : Rahul -500(Current bank), Priya +500 (EXTERNAL_BANK does not change)
 *
 * Rule: the total of all wallets is always 0. If not, there is a bug.
 * Example: EXTERNAL_BANK is -800, so all users together must have 800.
 *
 * It has no owner and no saved balance. We calculate it from the ledger.
 */
public enum WalletType {
    USER,
    EXTERNAL_BANK
}