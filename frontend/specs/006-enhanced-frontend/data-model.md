# Data Model: Football Token Market UX

This design adds client-side view projections only. It adds no persistence, API DTOs, backend entities, or REST operations. Canonical field names below refer to the current generated OpenAPI schema.

## Player Market Entry

- **Source**: `PlayerResponse`, `RankingPlayer`, and, where requested, `ValuationResponse`.
- **Fields**:
  - Player identifier and name.
  - Team, league, and field position when supplied by the source response.
  - Displayed price in credits.
  - Provenance: strategy-calculated, base quote, or unknown/not reported.
- **Rules**:
  - `RankingPlayer.origin` distinguishes `ESTRATEGIA_A`, `ESTRATEGIA_B`, and `Cotizacion base`.
  - A `ValuationResponse.tipoEstrategia` identifies a strategy-backed quote but does not state that a missing quote means a base quote.
  - Missing player fields are shown as unavailable; they are not synthesized.
  - Credit values use locale formatting and tabular numerals.

## Ranking State and Page

- **URL state**: `page` (positive integer, default 1), `league`, `team`, and `position`.
- **Response**: `RankingPage` containing `items`, `total`, `page`, and `limit`.
- **Rules**:
  - Query state is the source of truth and is restored by browser Back/Forward.
  - A filter change resets `page` to 1.
  - Removing a filter removes only that criterion; clearing filters removes all three.
  - Unrelated query parameters are retained when the ranking updates its own parameters.
  - The podium is shown only on page 1 when no ranking filters are active.

## Account and Authentication

- **Source**: `UserResponse` for profile name; JWT for the existing authenticated user identity.
- **Available fields for this feature**: profile `nombre`, JWT-backed `userId`, and session state from `AuthContext`.
- **Unavailable field**: current spendable credit balance.
- **Rules**:
  - Do not add a derived/synthetic wallet model or persist client-calculated balances.
  - Do not run client-side buy affordability checks without a supported balance source.
  - The backend remains authoritative for order acceptance.

## Order and Transaction

- **Order input**: existing `CrearOrdenRequest` fields `usuarioId`, `playerId`, `quantity`, `price`, and `tolerance`.
- **Sources**: buy/sell POST operations, pending-order GET, cancellation DELETE, and transaction GET.
- **Rules**:
  - Buy and sell remain distinct operations; show unit price, integer quantity, tolerance, and estimated amount using existing semantics.
  - Existing allowed quantity and tolerance checks remain.
  - Sellable quantity remains based on holdings minus pending sell quantities.
  - A proposed buy total is informational only until a balance field is available; it is not described as affordable.
  - Confirmation is required before canceling a pending order.
  - Order creation/cancellation updates the visible order/portfolio state by refreshing the relevant existing data; no balance refresh is possible.

## Portfolio Holding

- **Source**: `HoldingResponse`, joined with player catalog data for identity context.
- **Fields**: player ID, token count, unit valuation, total valuation, and available identity fields.
- **Rules**: Display holdings, pending orders, and executed transactions in distinct sections; unavailable player details remain explicit.

## Valuation Strategy

- **Source**: `StrategyStateResponse` and `StrategyConfig`.
- **Fields**: current/pending strategy identifier, metric weights, state, and effective date when provided.
- **Rules**: Present the active weights and status from the response without calculating or promising market prices client-side.

## Invitation Submission and Eligibility

- **Source**: supported invitation POST response and existing executed-transaction history used by the current eligibility check.
- **Fields**: submitted email, request outcome, and current eligibility result.
- **Unavailable data**: invitation list, per-invitation status, and active/eligible purchase benefit details.
- **Rules**: Show form validation and submission outcome; do not create pending/accepted/benefit-applied records or imply a discount without API data.

## Market Update Schedule

- **Source**: product requirement, not a live API response.
- **Value**: every Tuesday at 13:00, Argentina time.
- **Rules**: Present as a static schedule statement; do not add an unsubstantiated countdown or claim that a recalculation has completed.

## Shared View States

- **Loading**: view-specific state represented by structural skeletons.
- **Empty**: Spanish explanation plus a relevant navigation or filter-reset action.
- **Error**: Spanish message from the existing typed service/client path, with retry when the request is retryable.
- **Unknown**: explicit unavailable/unknown presentation for fields absent from a successful response; never substitute a plausible-looking value.
