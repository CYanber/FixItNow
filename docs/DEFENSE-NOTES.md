# FixItNow: defense notes

## One-sentence pitch
FixItNow lets a household find a verified service provider, book a time, pay, and leave a rating, with every record saved in Firestore.

## The customer's story (demo order)
1. **Register / log in** as a customer. The role decides the dashboard.
2. **Find Providers**: filter by service, minimum rating and maximum price.
3. **Book**: choose date, time, address and problem. A provider cannot be booked twice for the same hour.
4. **Provider** logs in, accepts the request, and later marks it completed.
5. **Customer pays** the completed booking (demo payment) and gets a receipt.
6. **Customer rates** the provider. The rating appears in Find Providers.
7. **Provider** opens **Earnings** and sees the paid job. **Admin** opens **Revenue Reports** for totals by service and provider, and verifies providers.

## Design choices you can defend
| Question | Answer |
|---|---|
| Why Firestore? | Flexible documents, no schema migrations, free tier for a student project. |
| Why store payment and review inside the booking? | Each booking has at most one payment and one review, so one document keeps them together and consistent. |
| How is double booking prevented? | A `bookingSlots` document per provider and hour is created in the same transaction as the booking. |
| How are roles enforced? | The server checks the role on every endpoint and the booking owner on every change. Hiding a button is not the protection. |
| Why can a review only follow completion? | The server rejects it unless the stored booking status is COMPLETED. |
| Why is payment a demo? | A real gateway needs a business account and legal approval. The demo records the method and issues a receipt, and the design leaves room to add a gateway. |

## Not included, and why
- **Google sign-in:** the email and password login is complete; Google sign-in would need an OAuth client set up.
- **Distance search:** needs customer locations and a maps service. Filtering is by service, rating and price.
- **Portfolio photos:** needs file storage and moderation.
- **Service categories:** providers type their own service names; there is no admin-managed category list.
- **Provider availability calendar:** providers decline requests they cannot take, and double booking is blocked.
- **Real online payment:** see above.
- **Charts and date-range reports:** the revenue report shows totals by service and by provider, with no charts or date filters.
