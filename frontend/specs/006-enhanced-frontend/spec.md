# Feature Specification: Football Token Market UX

**Feature Branch**: `refactor/frontend`

**Created**: 2026-12-08

**Status**: Draft

**Input**: User description: Redesign the frontend UX/UI as a coherent, responsive market for football-player tokens, combining market valuation and trading clarity with sports scouting context while preserving existing business rules and service capabilities.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Navigate the market with financial context (Priority: P1)

As an authenticated investor, I want to move between the market's main areas while keeping my available credit balance visible, so I can make decisions without losing my place or financial context.

**Why this priority**: Clear navigation and a current balance are prerequisites for discovering and safely using the market's other features.

**Independent Test**: From the application home, visit each main destination and verify that the active location and available credits are clear. Create and cancel an order and confirm the displayed balance updates without reloading the page.

**Acceptance Scenarios**:

1. **Given** an authenticated user is in the application, **When** they use the main navigation, **Then** they can reach Home / Summary, Player Ranking, Players / Market, My Orders and Portfolio, Valuation Strategies, and Invitations, and the current destination is identified.
2. **Given** an authenticated user views any application destination, **When** the page is displayed, **Then** their available credit balance is accessible in the persistent header or navigation area.
3. **Given** a user executes or cancels an order, **When** the operation completes, **Then** the displayed available balance reflects the resulting balance without a page reload.
4. **Given** a user opens the application on a 320 px-wide device, **When** they navigate between sections, **Then** the navigation remains usable through a compact menu or an equivalent mobile navigation pattern.

---

### User Story 2 - Compare players in the global ranking (Priority: P1)

As a visitor or investor, I want to scan the global player ranking and filter it by league, team, and position, so I can identify highly valued players and compare their market context.

**Why this priority**: The ranking is the primary discovery surface for understanding player valuations across the market.

**Independent Test**: Open either ranking address, inspect the top three entries, combine and remove filters, change pages, and verify that results and the address remain synchronized on desktop and mobile.

**Acceptance Scenarios**:

1. **Given** the initial ranking page is displayed, **When** the first three ranked players are viewed, **Then** places #1, #2, and #3 have distinct podium emphasis and their values in credits are prominent.
2. **Given** a user selects league, team, or position filters, **When** the filters are combined, **Then** the results reflect all active filters and each active filter is shown as a removable chip.
3. **Given** one or more filters are active, **When** the user removes a chip or selects “Clear filters”, **Then** the corresponding filters are removed and the ranking updates.
4. **Given** filters or a page are changed, **When** the ranking updates, **Then** the address reflects the selected ranking state and browser navigation restores the corresponding state.
5. **Given** a user opens `/ranking` or `/app/ranking`, **When** the ranking loads, **Then** the ranking is available to the same visitor or authenticated audience as before the redesign.
6. **Given** a ranking is shown at a narrow or wide viewport, **When** its entries are displayed, **Then** it uses compact cards on small screens and a legible structured table on medium and large screens without horizontal overflow at 320 px.
7. **Given** a ranking contains multiple pages, **When** the user navigates it, **Then** the current page and total available results are clear and page navigation stays synchronized with the address.

---

### User Story 3 - Understand a player's market value (Priority: P1)

As an investor, I want each player profile and market listing to show the player's football context and how their token value was determined, so I can evaluate the asset before trading.

**Why this priority**: A price is actionable only when users can identify the player and understand whether the displayed value is calculated or a fallback.

**Independent Test**: Inspect player entries in the ranking and market, then inspect the valuation strategies and their weights. Verify that player identity, credit price, price source, and strategy explanation are understandable.

**Acceptance Scenarios**:

1. **Given** a player appears in the ranking or market, **When** the entry is displayed, **Then** it presents the player's name, position badge, team, league, current token value in credits, and a clear purchase or sale entry point where the user is permitted to trade.
2. **Given** a token value comes from a calculated quote or a base/fallback value, **When** the value is displayed, **Then** its source is explicitly distinguished from the other source.
3. **Given** a user opens Valuation Strategies, **When** active strategies are shown, **Then** the user can understand each strategy's role and relative weighting in determining market value.
4. **Given** a player identity or value is shown in a portfolio or order, **When** the user reviews it, **Then** the same identifying football context and relevant value-source information remain available.
5. **Given** users compare players or market values, **When** values, rankings, and positions are displayed, **Then** aligned figures and a consistent high-contrast color system distinguish positive values, podium places, sales or alerts, and the four labeled position groups without relying on color alone.
6. **Given** a user views market or valuation status, **When** the next update schedule is shown, **Then** it states that ranking and valuations update every Tuesday at 13:00 Argentina time.

---

### User Story 4 - Place orders and manage a portfolio (Priority: P1)

As an authenticated investor, I want clear buy and sell flows and an organized view of my holdings and orders, so I can trade with an understanding of quantities, estimated totals, and available funds or tokens.

**Why this priority**: Clear validation and portfolio visibility reduce mistakes in the product's core financial actions.

**Independent Test**: Attempt a valid and invalid buy and sell, review any invitation benefit before confirming a buy, then inspect holdings, a pending order, cancellation confirmation, and executed transaction history.

**Acceptance Scenarios**:

1. **Given** a user opens an order panel, **When** they choose Buy or Sell and enter a token quantity, **Then** the operation type, unit price in credits, quantity, and automatically updated estimated total are clearly differentiated.
2. **Given** a buy exceeds available credits or a sale exceeds available holdings, **When** the user enters the quantity, **Then** the interface explains the constraint and prevents submitting an invalid order.
3. **Given** a user has an active invitation purchase benefit, **When** they prepare a buy, **Then** the benefit and its effect are visible before order confirmation.
4. **Given** an authenticated user opens My Orders and Portfolio, **When** their account data is displayed, **Then** current holdings with current valuations, pending orders, and executed transaction history are distinguishable.
5. **Given** a user requests cancellation of a pending order, **When** cancellation is initiated, **Then** the user receives a clear confirmation step and, on completion, the order state, holdings or credits, and visible balance reflect the result.

---

### User Story 5 - Join and participate in the market (Priority: P2)

As a new or returning user, I want the login, registration, and invitation experiences to use the same football-market identity and explain their outcomes clearly, so I can enter the platform and understand invitation benefits.

**Why this priority**: Consistent entry and invitation experiences support account access and explain benefits that may affect trading.

**Independent Test**: Review login and registration feedback, follow a successful sign-in to the application, and use the invitation area to send an invitation and inspect its possible states.

**Acceptance Scenarios**:

1. **Given** a user visits login or registration, **When** the form is displayed or validation fails, **Then** the page matches the market identity and communicates field errors in clear Spanish.
2. **Given** a user completes authentication, **When** the operation succeeds, **Then** they are taken into the application as expected.
3. **Given** an authenticated user opens Invitations, **When** invitations and benefits are displayed, **Then** pending, accepted/eligible, and benefit-applied states are visually distinguishable.
4. **Given** an authenticated user wants to invite someone, **When** they complete the invitation form, **Then** required inputs and the submission result are clear.

---

### User Story 6 - Use a resilient, accessible market interface (Priority: P2)

As a visitor or investor, I want clear loading, empty, and error feedback and usable controls at different screen sizes, so I can continue or recover when data is unavailable.

**Why this priority**: Predictable feedback, responsive behavior, and accessible controls are necessary across every market journey.

**Independent Test**: Review loading, empty, and error states across ranking, market, portfolio, and invitations; use keyboard navigation and retry where offered at mobile and desktop widths.

**Acceptance Scenarios**:

1. **Given** market data is loading, **When** the user waits for results, **Then** loading placeholders preserve the shape of the relevant cards, tables, or metrics and avoid disruptive layout shifts.
2. **Given** a search, filter, holding, or order list has no results, **When** the empty state is displayed, **Then** it explains the situation in Spanish and offers a relevant next action.
3. **Given** a request fails or a business constraint prevents an operation, **When** feedback is displayed, **Then** the user receives an understandable Spanish message and an appropriate retry or correction action when available.
4. **Given** a user navigates with a keyboard or uses a 320 px-wide viewport, **When** they access forms, navigation, filters, and order controls, **Then** controls have visible focus, meaningful labels, adequate contrast, and remain operable without horizontal page overflow.
5. **Given** the redesigned experience is reviewed against current market behavior, **When** its scope is checked, **Then** existing business rules and service capabilities remain unchanged and no new automated frontend test suite is included.

### Edge Cases

- A filter combination returns no ranking entries; the user can identify and clear the active filters.
- A ranking address contains multiple filters, page state, or unrecognized query values; ranking navigation does not silently lose unrelated state.
- A player has a base/fallback value rather than a calculated quote; the source remains explicit and is not presented as a calculated market quote.
- A player record lacks a team, league, position, or other identifying detail; the interface does not invent a value and makes unavailable information apparent.
- A catalog, ranking, or portfolio request fails temporarily; the error explains what happened and offers retry when retry is possible.
- The user's balance or holdings are exactly equal to an order's required amount, below it, or unavailable; validation follows the existing business rules and explains rejected orders.
- An invitation benefit is absent, inactive, or already applied; the buy flow shows only the applicable benefit state and does not imply an unavailable discount.
- A user cancels or completes an order while viewing portfolio information; all affected visible balances and order/holding states remain consistent.
- Long player names, league names, large credit amounts, or many filters are displayed at 320 px; content remains readable and actions remain reachable.
- A user moves between ranking filters and pages with browser Back or Forward; the displayed ranking matches the restored address state.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The visual identity MUST consistently present the application as a football-player token market, using a high-contrast stadium-slate foundation, emerald accents for positive market values and primary actions, amber/gold for podium and highlights, and coral for sales, declines, and alerts.
- **FR-002**: Critical credit values, ranking positions, token quantities, order totals, and available balances MUST use visually uniform-width numerals so users can scan and compare figures.
- **FR-003**: Position badges MUST use consistent, distinct color coding and clear abbreviations for goalkeeper (ARQ), defender (DEF), midfielder (MED), and forward (DEL); color MUST NOT be the only indication of position.
- **FR-004**: Whenever player information appears in ranking, market, holdings, or orders, the interface MUST identify the player by name, position, team, and league when that information is available.
- **FR-005**: The current token value MUST be prominent, expressed in credits, and labeled to distinguish a calculated quote from a base/fallback value.
- **FR-006**: Relevant market and valuation views MUST communicate that ranking and valuation updates occur weekly on Tuesdays at 13:00 Argentina time.
- **FR-007**: The authenticated application MUST provide unified access to Home / Summary, Player Ranking, Players / Market, My Orders and Portfolio, Valuation Strategies, and Invitations, and MUST identify the current destination.
- **FR-008**: The authenticated user's available credit balance MUST remain accessible in the application header or navigation and MUST update after order execution or cancellation without requiring a page reload.
- **FR-009**: Navigation MUST adapt between desktop and mobile layouts and remain usable at viewport widths starting at 320 px.
- **FR-010**: The ranking MUST be available at `/ranking` and `/app/ranking` in accordance with existing access behavior and MUST visually emphasize the first three ranked entries on the initial ranking page.
- **FR-011**: The ranking MUST allow users to combine league, team, and position filters, remove individual active filters, clear all filters, and see active filters as removable labels.
- **FR-012**: Ranking filter and page state MUST remain synchronized with the address, pagination MUST show the current page and total available results, and browser Back/Forward MUST restore the corresponding state.
- **FR-013**: Ranking results MUST use a structured table on medium and larger viewports and compact cards on small viewports, without horizontal page overflow at 320 px.
- **FR-014**: Player market entries MUST show the available football identity, current value and value source, and an appropriate direct purchase or sale action.
- **FR-015**: Valuation Strategies MUST explain the active strategies and their relative weights in terms understandable to investors.
- **FR-016**: Buy and sell order flows MUST distinguish the operation type and show the unit credit price, token quantity, and automatically recalculated estimated total.
- **FR-017**: Order entry MUST validate proposed purchases against available credits and proposed sales against available holdings before submission, using the existing business rules and explaining invalid amounts.
- **FR-018**: An active invitation purchase benefit MUST be visible in the buy flow before confirmation, including its applicable effect.
- **FR-019**: The portfolio MUST distinguish current holdings and their current valuations, pending orders, and executed transaction history; pending-order cancellation MUST include a clear confirmation and result.
- **FR-020**: Login and registration MUST align with the market identity, provide understandable Spanish validation feedback, and continue to the application after successful authentication according to existing behavior.
- **FR-021**: Invitations MUST distinguish pending, accepted/eligible, and benefit-applied states and provide a clear form and submission feedback for sending an invitation.
- **FR-022**: Loading states MUST use structure-appropriate placeholders; empty states MUST explain the absence of results and offer a relevant next action.
- **FR-023**: Request and business errors MUST be expressed in clear Spanish, with retry or corrective action when appropriate, instead of exposing unexplained technical messages.
- **FR-024**: Forms and controls MUST have meaningful labels, keyboard-visible focus, sufficient contrast, and remain usable from 320 px through desktop viewport sizes.
- **FR-025**: The redesign MUST preserve current business rules and leave existing service contracts unchanged, MUST NOT introduce or change server-side behavior, and MUST NOT include a new automated frontend test suite in its scope.

### Key Entities *(include if feature involves data)*

- **Player market profile**: A football player's identity (name, position, team, and league) together with the current token value and whether that value is calculated or a base/fallback.
- **Ranking entry and state**: A player's global rank and credit valuation, plus the active league, team, position, and page selections.
- **Valuation strategy**: An active market valuation factor and its relative weight in the resulting player-token value.
- **Account balance**: The authenticated user's available credits as affected by completed or cancelled orders under existing business rules.
- **Order and transaction**: A proposed or pending buy/sell operation, its player, quantity, unit value, estimated total, status, and any resulting executed transaction.
- **Portfolio holding**: The user's token quantity for a player and its current valuation.
- **Invitation and benefit**: An invitation's status and any purchase benefit made available or applied to an account.
- **Market update schedule**: The weekly Tuesday 13:00 Argentina-time update point for ranking and valuations.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: At viewport widths of 320 px and 1440 px, users can access every in-scope destination and complete its primary action without horizontal page overflow.
- **SC-002**: In all reviewed player entries across ranking, market, holdings, and orders, the available name, position, team, league, credit value, and value source are identifiable without opening a separate detail view.
- **SC-003**: In all ranking checks, selected filters and page state match the address, and browser Back/Forward restores the expected results.
- **SC-004**: In every tested order execution and cancellation scenario, the visible available-credit balance updates without a manual page reload and reflects the resulting account state.
- **SC-005**: At least 90% of participants in task-based usability review can locate a player, identify the value source, reach the buy/sell flow, and find their holdings or pending orders without assistance.
- **SC-006**: Every reviewed loading, empty, and error state communicates its status in Spanish; empty states and recoverable errors offer a relevant next action.
- **SC-007**: Users can identify the weekly valuation and ranking update schedule as Tuesday at 13:00 Argentina time from the designated market status indicator.

## Assumptions

- Existing player, ranking, account, order, invitation, and valuation data remain available through current application behavior; this feature does not expand or alter server-side capabilities.
- The existing business rules remain authoritative for balances, order totals, invitation benefits, validation, and portfolio updates.
- The frontend experience is in Spanish, and “créditos” is the displayed unit for token values and account balances.
- A dark stadium-slate visual foundation is selected from the two permitted high-contrast design directions; all semantic colors and text maintain accessible contrast.
- When a player attribute is unavailable in existing data, the interface identifies it as unavailable instead of fabricating a value.
- Responsive navigation may use either a compact collapsible menu or an equivalent mobile navigation pattern, provided all destinations remain operable at 320 px.
- Scope includes specification and UX/UI behavior only; it excludes backend changes and new automated frontend test suites.
