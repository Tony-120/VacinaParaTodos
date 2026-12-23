# Security hardening — VacinaParaTodos

## Implemented in this branch
- JDBC credentials are required through environment variables; no default database account/password is embedded.
- TLS verification is enabled by default with `DB_SSL_MODE=VERIFY_IDENTITY`.
- New passwords are stored with BCrypt (work factor 12); new registrations and password changes require 12–72 characters.
- Existing plaintext passwords are upgraded to BCrypt after a successful login, including legacy passwords shorter than the new policy. Users should be prompted to replace weak legacy passwords in a future reset workflow.
- User queries no longer select or display password hashes.
- User-management DAO operations require an authenticated Admin session.
- Patient DAO operations require an authenticated session.
- JDBC statements use prepared parameters and try-with-resources in the reviewed DAO paths.

## Required operator actions
1. Rotate any database credentials that were ever committed to Git. Removing a secret from the current branch does not erase it from Git history.
2. Create a dedicated MySQL account for this application. Do not use `root`. Grant only the required SELECT/INSERT/UPDATE/DELETE privileges on the application schema; restrict the account to the application host.
3. Configure `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and `DB_PASSWORD`. Keep `DB_SSL_MODE=VERIFY_IDENTITY` in production and install a certificate whose SAN matches the database hostname. `DB_SSL_MODE=DISABLED` is only for isolated local development.
4. Back up the database before first deployment. Successful logins migrate legacy plaintext passwords in place; verify that every account has logged in or force a password reset for dormant accounts.
5. Review and clean Git history if a credential was exposed. Rotate first; history rewriting alone does not invalidate credentials.

## Important architecture limitation
This is a Swing desktop application connecting directly to MySQL. A client-side role/session check is defense in depth, not a strong security boundary: a user who can modify the client or connect to the database directly may bypass it. For production, move database access behind an authenticated service/API, enforce authorization there, and never distribute database credentials with the desktop client.

## Validation still required
Run `mvn --batch-mode clean test package`, test against a disposable database with the real schema, verify the migration path, and perform an authorization review of all screens and DAO entry points. No production database or live credentials were accessed by this remediation.
