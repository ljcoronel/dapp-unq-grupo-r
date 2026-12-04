# Research: Integrate ranking navigation

## Route tree and application layout

**Decision**: register `ranking` as a child of `/app` and render the existing
`RankingPage` there. Keep `/ranking` as a declarative compatibility route that
redirects to `/app/ranking` using `<Navigate replace>` and the original
`location.search`.

**Rationale**: `frontend/src/App.tsx` already nests application screens under
`/app`, wrapped by `ProtectedRoute` and rendered through `AppLayout`'s
`<Outlet />`. The existing `/ranking` route is currently outside this tree.
`location.search` includes the leading `?` and can be appended unchanged,
preserving parameter order, repeated keys, blank values, encoded values, and
unknown parameters without parsing or rebuilding the query.

**Alternatives considered**: keeping ranking outside `/app` would omit the
shared application layout and access rules. Parsing the query into a new
`URLSearchParams` could normalize or lose details on the compatibility
redirect.

## Navigation and landing destination

**Decision**: add `/app/ranking` to the `NavLink` destinations in
`frontend/src/components/Sidebar.tsx`, and add a React Router `Link` in
`frontend/src/pages/CatalogoPage.tsx`.

**Rationale**: the existing sidebar already supplies active-link styling and a
mobile menu. The repository has no separate Home component: the `/app` index
redirects to `/app/catalogo`, which renders `CatalogoPage`. The user confirmed
that this current landing view is the intended Home shortcut location.

**Alternatives considered**: introducing a new Home page would expand scope and
change the current `/app` landing behavior. A plain anchor could cause a full
document reload rather than SPA navigation.

## Login return behavior

**Decision**: preserve the requested internal location, including `pathname`,
`search`, and (if present) `hash`, in React Router navigation state when
`ProtectedRoute` sends a user to `/login`; after a successful login,
`LoginPage` returns to that location and falls back to `/app/catalogo` when no
destination was recorded.

**Rationale**: `/app/ranking` must inherit the existing `/app` protection, but
the current guard stores only `location.pathname` and `LoginPage` always
navigates to `/app/catalogo`. Carrying the location as router state restores
the intended route and filter/page query after sign-in without adding another
access policy.

**Alternatives considered**: redirecting every successful login to the catalog
would fail the deep-link acceptance scenario. Persisting the target separately
would introduce unnecessary storage and lifecycle behavior.

## Ranking state and existing presentation

**Decision**: leave `frontend/src/pages/RankingPage.tsx`, ranking components,
service, API module, and request contracts unchanged. Verify their current
`useSearchParams` behavior at `/app/ranking` manually.

**Rationale**: `RankingPage` already reads page and filter state from the URL,
updates search params when filters or pagination change, and uses the existing
ranking service. Changing its route parent does not require rewriting its
business logic, API calls, loading/error/empty states, or visual design.

The legacy redirect itself must preserve all original query parameters. Later
user actions continue to follow the current ranking page behavior, which
updates the parameters it owns (`page`, `league`, `team`, and `position`).

**Alternatives considered**: duplicating page or filter state in component
state would create a second source of truth; rewriting ranking components is
explicitly outside scope.

## Validation and scope

**Decision**: use the existing `npm run lint`, `npm run typecheck`, and
`npm run build` scripts, plus the manual scenarios in `quickstart.md`. Add no
frontend testing dependencies. Do not change backend code, OpenAPI documents,
or the `GET /players/ranking` and `GET /players` endpoints.

**Rationale**: the frontend package has no configured test runner, and the
feature request explicitly excludes new test libraries and backend/API
changes. Manual checks cover SPA routing, compatibility query preservation,
session return behavior, history, and the 320px layout.

**Alternatives considered**: introducing a test framework or changing API
contracts would violate the requested scope and is unnecessary for this
navigation integration.
