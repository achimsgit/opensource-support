# Privacy and public identity

The module has no storage, telemetry, cookies, analytics, device fingerprinting, account system, payment tracking or network permission. It reads only packaged configuration/resources and the host's current locale/theme for local rendering. It does not collect identifiers or append app/device information to links. It discovers browser handlers locally and never transmits that inventory.

Clicking the action opens an external browser. Normal browser requests disclose web metadata such as IP address and browser headers; the provider/browser may use existing cookies, tracking or login state. The module cannot control checkout, third-party scripts, redirects, receipts or the user's browser. A provider may require the developer to supply legal identity/KYC information. The developer's identity is **not guaranteed to remain hidden from supporters**, even when a public profile uses a pseudonym.

Do not include a legal name, private email, address, bank details, credentials, tax data or identification documents in source, resources, screenshots, issue reports, commit authors, release metadata or configuration. A public support URL is not confidential and will be visible in the APK. Avoid logging config/URLs/checkout details. Do not take real checkout screenshots containing personal information for this repository.

## Publisher verification checklist

Perform before enabling any production link, and after changing providers/profile/checkout settings:

- [ ] Public support profile shows only the intended studio and pseudonym; check logged out and on mobile.
- [ ] Checkout page and every redirect display acceptable public identity, product and privacy information.
- [ ] Payment confirmation does not disclose unexpected personal details.
- [ ] Email receipt sender, reply-to, footer and invoice contain only information you intend/are required to disclose.
- [ ] Bank/card statement description is understood and checked with the provider; do not assume it equals the profile alias.
- [ ] Public Git commit author **and committer** names/emails are approved pseudonymous identities. Inspect the actual history, not just current settings.
- [ ] Repository ownership, account profile, homepage, issue templates, funding metadata and release descriptions do not expose private information.
- [ ] Application manifest, resources, package naming, About/credits, signing certificate subject and store metadata have been reviewed.
- [ ] Applicable legal disclosure requirements have been reviewed for the publisher's circumstances. A pseudonym is not a substitute for any required disclosures.
- [ ] Provider privacy policy, cookies, identity verification, fees, payout availability and any recurring-support options have been reviewed.
- [ ] The chosen page offers the intended voluntary one-time support without suggesting features, subscriptions or rewards.
- [ ] No automatic browser navigation, background requests, URL parameters or app/device identifiers are present.

Checking receipts/statement descriptions may require a separate controlled real payment authorized by the owner; automated tests never make payments. This repository provides no assurance of legal compliance, tax treatment or provider anonymity. Resolve any mandatory disclosures outside source/config and before publication.

For local development use an approved public Git alias and an appropriate public noreply address or a non-deliverable placeholder identity. Never automatically inherit the workstation's personal identity. In the initial local repository, a generic contributor identity is used, not the workstation owner's identity. Replace it with the owner's chosen public identity before future public commits if desired. See RELEASE_PROCESS.md.
