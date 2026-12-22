# Security policy

Initial development version: 0.1.0. Public source: [https://github.com/achimsgit/opensource-support](https://github.com/achimsgit/opensource-support). A dedicated private security mailbox/disclosure service is not configured. For non-sensitive, sanitized reports use the [issue tracker](https://github.com/achimsgit/opensource-support/issues). For sensitive reports, arrange a private channel with the repository owner before sending details; do not infer or use a private email address. The owner still needs to designate a public security contact.

Do not post payment credentials, personal identities, raw checkout/receipt data or device information. Reports should describe the module version, affected URL/config rule and a minimal non-personal fixture. Never make a real payment, probe third-party systems or open another person's checkout to demonstrate an issue.

Review priorities: enabled malformed/placeholder URLs, provider host confusion, unexpected external navigation, changes to donation destination, source/config tampering and accidental private data in source/history/artifacts. Syntax validation does not establish profile ownership or safe redirects. The publisher must verify the public destination before activation and after changes.

No source or binary is downloaded/executed dynamically by the runtime module. Development dependencies and Gradle are pinned; review dependency provenance and wrapper changes. No unsupported version is automatically upgraded on a user's device. Security fixes use a new reviewed release and pinned host gitlink.
