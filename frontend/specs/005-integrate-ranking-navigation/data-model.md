# Data Model: Integrate ranking navigation

This feature adds no persisted data, API models, or ranking domain entities. It
integrates existing application destinations and URL-backed ranking state.

## ApplicationDestination

A React Router destination rendered within the authenticated application
layout.

| Property | Representation | Rule |
|---|---|---|
| `path` | URL pathname | Ranking is `/app/ranking`; the current Home destination is `/app/catalogo`. |
| `active` | React Router `NavLink` state | The sidebar marks the matching destination as active. |
| `access` | Existing route guard | `/app/ranking` inherits the same `ProtectedRoute` behavior as other `/app` children. |

Navigation uses React Router links so changing destinations does not reload the
document.

## RankingViewState

The ranking page and filters remain represented in the URL rather than being
duplicated as a new model or persisted state.

| Query key | Meaning | Existing behavior |
|---|---|---|
| `page` | Selected ranking page | Positive integer, base 1; absent or invalid values follow the ranking page's existing normalization. |
| `league` | Selected league | Optional text filter. |
| `team` | Selected team | Optional text filter. |
| `position` | Selected player position | Optional text filter. |

Changing filters resets the page to 1; changing the page retains active
filters. `useSearchParams` remains the source of truth, so browser Back and
Forward restore the prior URL-backed state.

## LegacyRankingLocation

The old `/ranking` route carries an opaque query-string suffix to the new
destination.

| Property | Representation | Rule |
|---|---|---|
| `search` | Original `location.search` string | Append unchanged to `/app/ranking`; do not parse or filter during redirection. |

Repeated keys, empty values, encoded values, and unrecognized keys are retained
by the compatibility redirect. This preservation requirement applies to the
redirect; subsequent filter or page interactions continue to follow the
existing ranking page's parameter-update behavior.

## LoginReturnLocation

When authentication is required, the protected route records the internal
requested location in React Router state.

| Property | Representation | Rule |
|---|---|---|
| `pathname` | Internal path | Resume the requested `/app` destination after login. |
| `search` | Query string | Preserve ranking page and filters through login. |
| `hash` | Optional fragment | Preserve when present. |

If there is no recorded destination, successful login retains the existing
fallback destination `/app/catalogo`.
