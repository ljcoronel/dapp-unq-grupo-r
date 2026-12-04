# UI Contract: Ranking navigation

## Destinations

- **Current Home**: `/app/catalogo`, rendered by `CatalogoPage`.
- **Ranking in the application**: `/app/ranking`, rendered by the existing
  `RankingPage` inside `AppLayout`.
- **Legacy ranking URL**: `/ranking`, retained as a compatibility entry point.

The Ranking link is available in the shared application navigation and from
the current Home view. The shared navigation marks Ranking active while
`/app/ranking` is open. Navigation uses React Router and does not reload the
document.

## Compatibility redirect

Opening `/ranking` redirects declaratively with history replacement to
`/app/ranking`. The redirect appends the original `location.search` unchanged.
It preserves every query key and value, including repeated keys, blank values,
encoded values, and keys not recognized by the ranking page.

The redirect does not interpret or normalize ranking state. After the redirect,
filter and pagination updates retain the existing `RankingPage` behavior for
the parameters it owns (`page`, `league`, `team`, and `position`).

## Ranking state

At `/app/ranking`, the existing ranking page continues to own filter and
pagination behavior through `useSearchParams`. Its player data, filters,
results, pagination, request flow, and loading/error/empty feedback are
unchanged. Back and Forward restore application destinations and ranking
states as represented in browser history.

## Access and login return

`/app/ranking` is a child route of `/app` and uses the same protected-route
rules and layout as other application destinations. When a user must sign in,
the original internal path and query are retained in navigation state. After
successful sign-in, return to that destination; if there is no recorded
destination, use the existing `/app/catalogo` fallback.

## Responsive behavior

The new navigation entry uses the existing responsive sidebar/menu. At 320px
wide, navigation remains usable and the existing ranking presentation and
controls remain available without a route-specific redesign.

## Out of scope

This UI contract does not add or modify backend endpoints, OpenAPI schemas,
ranking calculations, cache behavior, or ranking presentation components.
