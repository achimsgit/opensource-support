# Support providers

All providers use the same flow: a static reviewed HTTPS URL, then external browser navigation on a click. No SDK, key, API client, payment callback, login, recurring billing or verification of contributions is integrated. The app never changes behavior based on payment.

| Configuration key | Allowed hosts | Owner action |
| --- | --- | --- |
| buymeacoffee | buymeacoffee.com, www.buymeacoffee.com | Supply the exact public profile URL. Beer is original copy/artwork, not a platform product. |
| ko-fi | ko-fi.com, www.ko-fi.com | Use your reviewed public support link. |
| liberapay | liberapay.com, www.liberapay.com | Check that the provider's contribution model fits your no-subscriptions requirement before choosing it. |
| opencollective | opencollective.com, www.opencollective.com | Review the public collective/profile and payment options. |
| stripe | buy.stripe.com, donate.stripe.com | Use an existing static production payment link; never a secret/session/API URL. |
| paypal | paypal.com, www.paypal.com, paypal.me, www.paypal.me | Prefer a static public page; query-based button links are intentionally rejected. |
| itchio | itch.io and its subdomains | Use a reviewed HTTPS support page that does not imply unlocking paid content. |
| custom | Other public-looking HTTPS DNS host | Publish/review a specific static support page under your control. |

Provider availability, terms, fees, currencies, identity requirements, receipts and checkout options can change. They are outside this module; the host publisher must review them before activation. Registering a host in this table does not certify the provider or imply every donation model fits the project. In particular, do not enable a recurring-support/subscription model in a project promising no subscriptions. One-time support only; no rewards or paid functionality.

If the provider only supplies query-string links, choose a static support page under your control that presents the reviewed link. Redirects beyond the initial validated URL are controlled by that page/provider, not this library. The module does not guarantee account existence, ownership, anonymity, successful payments or a production checkout.

No external accounts are created by the example, build, tests or release tools. Never test a real payment without separate authorization.
