# Security policy

Initial development version: 0.1.0. No public remote, security mailbox or disclosure service is configured yet. The owner must designate an approved public security contact before publication; do not use or infer a private email address. Until then, report sanitized issues directly to the repository owner through the existing private collaboration channel.

Do not post payment credentials, personal identities, raw checkout/receipt data or device information. Reports should describe the module version, affected URL/config rule and a minimal non-personal fixture. Never make a real payment, probe third-party systems or open another person's checkout to demonstrate an issue.

Review priorities: enabled malformed/placeholder URLs, provider host confusion, unexpected external navigation, changes to donation destination, source/config tampering and accidental private data in source/history/artifacts. Syntax validation does not establish profile ownership or safe redirects. The publisher must verify the public destination before activation and after changes.

No source or binary is downloaded/executed dynamically by the runtime module. Development dependencies and Gradle are pinned; review dependency provenance and wrapper changes. No unsupported version is automatically upgraded on a user's device. Security fixes use a new reviewed release and pinned host gitlink.
