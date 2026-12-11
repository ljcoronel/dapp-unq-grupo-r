# Quickstart: Football Token Market UX

## Prerequisites

- Node.js and npm compatible with the existing Vite project.
- Dependencies already installed in `frontend/` (`node_modules` is present in the current checkout).
- Backend available at `VITE_API_BASE_URL`, or the existing local default `http://localhost:8080`.
- A usable account and player catalog for authenticated market/order checks.

No test dependencies or frontend test suite are installed or added for this feature.

## Static and Build Validation

From `frontend/`, run:

```powershell
npm run lint
npm run typecheck
npm run build
```

Expected outcome: ESLint, strict TypeScript checking, and Vite production build complete successfully. Do not add or invoke a frontend unit/E2E test runner.

## Manual Browser Validation

Start the app from `frontend/` with `npm run dev`, then perform the following checks:

1. **Public/auth navigation**
   - Open `/ranking` in a signed-out browser and confirm the ranking renders without redirecting to login.
   - Open `/login` and `/register` and confirm public market navigation and Spanish field feedback.
   - Open `/app/ranking` while signed out and confirm protected-route behavior remains.
   - Sign in and navigate across app destinations; verify active navigation and compact mobile navigation.
2. **Ranking URL state**
   - Combine league, team, and position filters; check that each chip removes only its own filter and clear-all resets all filters.
   - Change pages and use browser Back/Forward; verify visible results match `page`, `league`, `team`, and `position` in the address.
   - Include an unrelated query parameter, change ranking state, and verify it is retained.
   - Check the podium only on the unfiltered first page.
3. **Market and valuation**
   - Review player context, price formatting, source labels, schedule message, and unavailable-data messaging.
   - Confirm ranking source labels reflect `RankingPlayer.origin`; do not label missing quote provenance as a base quote.
4. **Orders and portfolio**
   - Exercise supported buy and sell submission with valid and invalid quantity/tolerance input.
   - Verify sell quantity cannot exceed holdings remaining after pending sell orders.
   - Confirm order feedback, cancellation confirmation, and refreshed pending-order/holding/transaction views.
   - Verify no simulated credit balance or unsupported affordability promise is shown.
5. **Auth and invitations**
   - Check login/register field errors, server failures, and successful navigation.
   - Submit an invitation where existing eligibility allows; verify email validation and server result.
   - Verify no invitation status or purchase benefit is fabricated.
6. **Responsive and accessibility**
   - Check layouts at 320 px, an intermediate mobile/tablet width, and 1440 px; there should be no page-level horizontal overflow.
   - Navigate forms, menus, filters, cards, and order controls by keyboard; verify visible focus and labels.
   - Inspect text, badge, positive, warning, and error contrast; labels must supplement color.
7. **Request feedback**
   - Exercise loading, empty, and recoverable error states for ranking and account views; retry only where offered.
   - Confirm Spanish feedback and relevant recovery actions.

## Acceptance References

- Route and URL behavior: [UI contracts](./contracts/ui-contract.md)
- DTO-backed view fields and unavailable data: [data model](./data-model.md)
- Feature success criteria: [specification](./spec.md)
