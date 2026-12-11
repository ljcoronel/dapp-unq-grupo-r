# UI Contracts: Football Token Market UX

These are frontend route, URL, and interaction contracts. They do not add or modify backend endpoints or DTOs. REST request and response shapes remain those in `docs/openapi.yaml`.

## Routes and Access

| Route | Access | Behavior |
|---|---|---|
| `/login` | Public | Existing login operation; show field and request feedback in Spanish. |
| `/register` | Public | Existing registration operation; show field and request feedback in Spanish. |
| `/ranking` | Public | Render the ranking inside the public layout. Preserve ranking query state. |
| `/app/*` | Authenticated | Render the shared authenticated layout and current user navigation. |
| `/app/ranking` | Authenticated | Render the same ranking content as `/ranking` within the authenticated layout. |

The app currently redirects `/ranking` to protected `/app/ranking`. Changing it to a public page is intentional per feature requirements. The protected app route remains available.

## Ranking Query Contract

- Supported state keys are `page`, `league`, `team`, and `position`.
- `page` is a positive integer; invalid values normalize to page 1.
- Filter changes set page to 1. Pagination changes only `page`.
- A removable filter chip removes only its own key.
- Clear filters removes `league`, `team`, and `position` and returns to page 1.
- Unrelated query parameters are not discarded while changing ranking state.
- Browser Back/Forward restores the address-matched results.
- Requests use the existing `GET /players/ranking` query contract. No API filter names or paging semantics change.

## Market and Valuation Presentation

- Ranking rows/cards show rank, player name, available team/league/position, representative value, and its origin from `RankingPlayer`.
- `CotizacionCredito` formats the available amount and displays provenance only when supported by the response. Unknown provenance is explicit.
- `BadgePosicion` provides a text abbreviation and accessible full position name; color is supplementary.
- The market-update banner states Tuesday at 13:00 Argentina time.
- Existing `GET /players`, ranking, and quote services remain the only data sources.

## Order and Portfolio Interaction

- Buy and sell use existing POST operations and the current `CrearOrdenRequest` shape.
- Unit price, quantity, tolerance, and estimated totals are visible before submission.
- Existing integer quantity, tolerance, quote availability, and sellable-holdings checks remain.
- Spendable-credit validation and a live balance display are deferred because the current contract provides no balance value. UI must not imply that an estimated buy is affordable.
- Pending order cancellation uses the existing DELETE operation and a confirmation step.
- Holdings, pending orders, and executed transactions remain distinct; refresh affected existing data after a successful operation.

## Invitations

- Email invitation submission uses `POST /users/{invitadorId}/invite`.
- Existing purchase-history eligibility behavior and API success/error feedback remain.
- Invitation status listing, status badges, and purchase-benefit banners are deferred until the API exposes those values.

## Feedback and Accessibility

- Loading, empty, error, and unavailable-data states are visibly distinct and written in Spanish.
- Retry or correction actions are provided only when meaningful.
- Inputs have labels and associated validation messages; dynamic errors use suitable status/alert semantics.
- All controls work by keyboard and have visible focus.
- At 320 px, tables switch to compact cards or otherwise avoid page-level horizontal overflow.
- Numeric market values, positions, quantities, and ranks use tabular numerals.
