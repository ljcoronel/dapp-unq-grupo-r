# Research: Football Token Market UX

## Existing Application Architecture

**Decision**: Extend the existing React Router and page/component/service layers. Add shared primitives under `src/components/ui/` and organize new or substantially redesigned view composition under domain folders in `src/features/`; do not move all existing services or route pages as a preparatory refactor.

**Rationale**: The frontend already has `App.tsx` routes, `AppLayout`, `AuthContext`, ranking/catalog/portfolio/order/strategy/referral pages, and typed domain services. This supports a focused visual and interaction redesign without replacing the existing architecture.

**Alternatives considered**: Move every page and service into feature folders before implementing the redesign. Rejected because it adds broad churn without enabling the requested UX; feature folders can be introduced incrementally.

## API Contract and Data Availability

**Decision**: Use only existing generated types and REST operations; do not alter the backend or `docs/openapi.yaml`. Defer UI features whose underlying data is absent instead of deriving or fabricating it.

**Rationale**: `openapi.yaml` defines public `GET /players/ranking` with page, limit, league, team, and position query parameters; ranking entries include position, identity, representative value, and origin (`ESTRATEGIA_A`, `ESTRATEGIA_B`, or `Cotizacion base`). Current quote responses include unit value and strategy type. Existing operations cover authentication, player catalog, buy/sell orders, pending orders, transactions, holdings, strategy state/configuration, profile, and invitation submission.

**Contract limitations found**:
- `UserResponse` exposes only `nombre`; no balance/credits field or wallet endpoint exists.
- There is no invitation list/status or eligible purchase-benefit read operation. The existing invitation API is a POST that returns a message.
- Quote provenance is present in ranking entries, but the current-quote DTO does not include an explicit fallback origin. Other views must not infer the base/fallback source from a failed request.
- Error responses use message text (`message`/`mensaje`); the contract does not define stable business error codes for insufficient credit, non-cancelable order, or unavailable catalog.

**Alternatives considered**: Infer a wallet from transaction history/holdings, treat a missing quote as a base quote, or display invitation status based on submission success. Rejected because these are not equivalent to current balance, explicit provenance, or invitation status and would mislead users. Adding new REST fields/endpoints was rejected by the user's unchanged-contract constraint.

## Ranking Routes and URL State

**Decision**: Provide a public `/ranking` route and retain `/app/ranking` as a protected route; both compose the same ranking experience. Keep ranking filters and page in `useSearchParams`, reset page to one when filters change, and preserve unrelated query parameters during ranking updates.

**Rationale**: The user explicitly listed `/ranking` as a public route. The current app redirects `/ranking` to protected `/app/ranking`, so making it genuinely public is an intentional routing change. The ranking endpoint is public in OpenAPI (`security: []`) and the existing ranking page already uses `useSearchParams`.

**Alternatives considered**: Keep `/ranking` as a redirect to `/app/ranking`. Rejected because that would not meet the stated public route requirement. Use local component state for filters. Rejected because it would break shareable URLs and browser Back/Forward behavior.

## Design Tokens and Accessibility

**Decision**: Add semantic Tailwind theme colors and shared component conventions; use Tailwind's existing `tabular-nums` utility for monetary amounts, quantities, and ranks. Use textual labels in addition to color for position and state.

**Rationale**: TailwindCSS 3.4 is already configured, and the constitution requires Tailwind and responsive utilities. Shared tokens and primitives reduce inconsistent styling while preserving the existing stack.

**Alternatives considered**: Add a component library or separate design-system dependency. Rejected because the existing stack supports the requirements and no additional dependency is needed.

## Client-Side Validation and Error Handling

**Decision**: Keep client validation limited to information available locally and preserve server validation as authoritative. Keep current sell-side validation using holdings and pending sell orders. Add Spanish user-facing mapping for known response shapes/statuses, retain a safe fallback for unknown errors, and do not invent business codes.

**Rationale**: Current order forms validate quantity, tolerance, quote availability, and sellable holdings. No spendable-balance value is exposed, and the OpenAPI contract does not enumerate stable business error codes.

**Alternatives considered**: Disable all order-side validation or estimate available credits from historical transactions. Rejected: the former discards valid existing safeguards, while the latter is incorrect. Buy-credit prevalidation remains deferred.

## Verification Approach

**Decision**: Use existing lint, TypeScript strict typecheck, production build, and manual browser validation. Do not install or configure frontend test tooling.

**Rationale**: The feature explicitly excludes automated frontend suites. Existing package scripts provide static/build validation; the feature's interaction, accessibility, and responsive outcomes require manual checks.

**Alternatives considered**: Add component, browser, or end-to-end testing frameworks. Rejected by scope.
