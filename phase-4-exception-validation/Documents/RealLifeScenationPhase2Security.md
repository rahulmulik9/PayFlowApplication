# Phase 2 Security: One Bank Story

This is the story of PayFlow Bank. Each step fixes one problem, and that fix shows us the next problem.

**People in the story**

| Person | In real life | In our code |
|---|---|---|
| Rahul and Priya | Customers | Users with role `CUSTOMER` |
| The thief | Someone who wants Rahul's money | A bad request |
| The manager | Bank staff | User with role `ADMIN` |
| The file clerk | Brings the customer's file | `CustomUserDetailsService` |
| The slip machine | Makes and checks stamped slips | `JwtTokenProvider` |
| The guard | Stands at the door | `JwtAuthenticationFilter` |
| The rule board | Hangs at the door | `SecurityConfig` |
| The locker keeper | Checks whose locker it is | `OwnershipChecker` |

---

## Before Phase 2: a bank with no guard

After Phase 1, the bank works. Rahul can send ₹500 to Priya.

But the bank has no guard and no locks. A thief can walk in and take money from any wallet. The passwords are also written in a notebook that anyone in the office can read.

Phase 2 fixes this, one step at a time.

---

## Step 1: Give everyone a badge (roles)

**Story:** A customer and the manager walk into the bank. They look the same, so nobody knows who is staff.

**Fix:** Everyone gets a badge: `CUSTOMER` or `ADMIN`. A new person always gets the `CUSTOMER` badge. Nobody can ask for the `ADMIN` badge when they register. If they could, the thief would ask for it too.

```java
public enum Role { CUSTOMER, ADMIN }
```

**We also added** Spring Security, but left the doors open for now (`permitAll()`).

**Problem left:** passwords are still written in the notebook.

---

## Step 2: Turn passwords into juice (BCrypt)

**Story:** A thief steals the notebook. He reads Rahul's password and logs in as Rahul.

**Fix:** We don't write the password. We write its **hash**. It is like making juice from a fruit: you can't turn the juice back into the fruit.

```java
passwordEncoder.encode("Password@123")   // saved as $2a$10$...
```

At login, BCrypt hashes the typed password in the same way and checks if the result matches.

**Remember:** this is hashing, not encryption. Encryption can be opened with a key. A hash can't be turned back.

**Problem left:** Spring Security can check a password, but it doesn't know where our customers are saved.

---

## Step 3: Hire a file clerk (CustomUserDetailsService)

**Story:** Rahul gives his email and password. The bank wants to check him, but nobody knows where his file is.

**Fix:** We hire a file clerk. You give him an email, and he brings that person's file from the database.

```java
public UserDetails loadUserByUsername(String email)
```

The file has the email, the hashed password, the role, and whether the account is active.

**Remember:** the clerk only brings the file. He does **not** check the password. Spring Security does that.

**Problem left:** Rahul would have to send his password with every request.

---

## Step 4: Buy a slip machine (JwtTokenProvider)

**Story:** Rahul checks his balance, sends ₹500, then opens his history. The bank forgets him after each request, so he must give his password three times. Each time, a thief may steal it.

**Fix:** Rahul shows his password once and gets a **stamped slip** (a JWT token). After that, he shows only the slip.

The slip has:

- who he is (his user id)
- when it ends
- a stamp made with the bank's secret key

```java
jwtTokenProvider.createAccessToken(userId);
jwtTokenProvider.isValid(token, "ACCESS");
```

If the thief changes the name on the slip, the stamp no longer matches. He can't make a new stamp, because he doesn't have the secret key.

**Remember:** anyone can read the slip, so we never put a password in it.

**Problem left:** nobody asks to see the slip.

---

## Step 5: Put a guard at the door (JwtAuthenticationFilter)

**Story:** Rahul has a slip. But the thief walks in with no slip, and nobody checks him.

**Fix:** A guard looks at every request before it reaches the counter. He does four things:

1. Takes the slip from the request header
2. Asks the slip machine: "Is this real?"
3. Asks the file clerk: "Bring this person's file"
4. Writes down: "This is Rahul"

```java
SecurityContextHolder.getContext().setAuthentication(authentication);
```

This line is where the guard writes down who is calling.

**Problem left:** the guard knows who is a stranger, but he still lets everyone in.

---

## Step 6: Hang a rule board (SecurityConfig)

**Story:** The guard tells the thief, "I don't know you... please go in." The thief takes ₹500.

**Fix:** We hang a rule board at the door:

- Register, login and refresh: open to all
- Everything else: a valid slip is needed

```java
.requestMatchers("/api/users/register", "/api/users/login", "/api/auth/refresh", "/error").permitAll()
.anyRequest().authenticated()
```

Register must stay open, because a new customer has no slip yet.

Now the thief gets **401**: "I don't know who you are."

**Problem left:** a real customer has no way to get a slip.

---

## Step 7: Open the front desk (login and refresh)

**Story:** Rahul wants a slip, but there is no desk that gives one. Until now, we printed it in the console ourselves.

**Fix:** We open a front desk. Rahul gives his email and password, and gets two things:

| What he gets | Real life | Valid for |
|---|---|---|
| Access token | Entry slip, shown every time | 15 minutes |
| Refresh token | Renewal card, used only to get a new slip | 7 days |

```java
authenticationManager.authenticate(...);   // wrong password stops here with 401
```

**Why two?** The entry slip is used all the time, so it is easier to steal. If a thief steals it, it stops working after 15 minutes.

**Problem left:** Rahul is a real customer with a real slip. What stops him from opening Priya's wallet?

---

## Step 8: Put a keeper at the lockers (OwnershipChecker)

**Story:** Rahul enters with a valid slip. He walks to Priya's locker and opens it. In the app, he only changes `/api/wallets/1` to `/api/wallets/2`.

**Fix:** A locker keeper checks one more thing: "Is this locker yours?"

```java
ownershipChecker.checkOwner(wallet);
```

If not, Rahul gets **403**: "I know you, but this is not yours."

In a transfer, we check only the **sender**. The receiver's wallet always belongs to someone else.

**Name of this problem:** IDOR (Insecure Direct Object Reference).

**Problem left:** the manager also gets 403 when he tries to help a customer.

---

## Step 9: Give the manager special permission (role rules)

**Story:** Rahul calls the bank: "My balance looks wrong." The manager wants to look at Rahul's wallet, but the keeper stops him.

**Fix:** The manager can **look**, but he can't **take money**.

| Action | Customer | Manager (ADMIN) |
|---|---|---|
| See a wallet, history or profile | Own only | Any |
| See the list of all customers | No | Yes |
| Close an account | Own only | Any |
| Move money or change a profile | Own only | Own only |

```java
ownershipChecker.checkOwnerOrAdmin(wallet.getUser());   // for looking
ownershipChecker.checkOwner(wallet);                    // for moving money
```

**Closed accounts:** a customer with a closed account can't log in, and his old slip stops working too.

**One more fix: write the id on the slip, not the email.** Rahul changes his email. Later, Amit registers with Rahul's old email. If the slip had the old email, Rahul's slip would open **Amit's** wallet. An id never changes, so the slip has the user id.

---

## Step 10: Show only what is needed (response DTOs)

**Story:** Rahul asks for his details. The clerk gives him a photocopy of the **whole** file, with the password hash in it.

**Fix:** We give a small form with only the safe details. We already did this in Phase 1, so there was no new code.

```java
UserResponse     // no password in it
WalletResponse
```

---

## Step 11: Practice day (seed data and final test)

**Story:** Before opening the new bank, the staff do a practice day with sample customers. They try to break every rule.

**Fix:** The app creates Rahul, Priya and an admin by itself at startup. Then we test every rule in Postman.

```java
@Profile("dev")   // only on our own computer, never on a real server
```

When every test passes, we add the tag `phase-2-security-jwt-done`. It is like a "final copy" stamp.

---

## The full story in one picture

Rahul logs in:

```
Rahul gives email + password
  -> File clerk brings his file           (CustomUserDetailsService)
  -> Password is compared with the hash   (BCrypt)
  -> Slip machine makes two tokens        (JwtTokenProvider)
```

Rahul tries to open Priya's wallet:

```
Request + token
  -> Guard: "The slip is real. This is Rahul."      (JwtAuthenticationFilter)
  -> Rule board: "He has a valid slip. Go in."      (SecurityConfig)
  -> Locker keeper: "This is Priya's. Stop!"        (OwnershipChecker)
  -> 403
```

---

## Quick revision

| Step | Story in one line | Name of the concept |
|---|---|---|
| 1 | Everyone gets a badge | Roles |
| 2 | The password becomes juice | Hashing, BCrypt |
| 3 | The clerk brings the file | `UserDetailsService` |
| 4 | The machine makes a stamped slip | JWT |
| 5 | The guard reads the slip | Filter, authentication |
| 6 | The rule board says who may enter | `SecurityFilterChain`, authorization |
| 7 | The front desk gives a slip and a renewal card | Login, access and refresh tokens |
| 8 | "Is this locker yours?" | Ownership check, IDOR |
| 9 | The manager can look, not take | Role-based access |
| 10 | Give a small form, not the whole file | DTO |
| 11 | Practice day before opening | Seed data, testing |

**401 or 403?**

- **401:** "I don't know who you are." (no slip, or a bad slip)
- **403:** "I know you, but this is not allowed."

---

## What is the next problem? (Phase 3)

The bank is now safe from strangers. But one morning, Rahul's balance shows ₹400 and he asks, "Where did my money go?"

We only keep the final number. There is no proper register of every rupee that came in and went out. In Phase 3, we build that register. It is called a **ledger**.