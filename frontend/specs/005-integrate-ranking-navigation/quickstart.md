# Quickstart: Verify ranking navigation

## Prerequisites

- Node.js and the frontend dependencies from `frontend/package-lock.json`.
- A backend instance available at the configured API base URL with player
  catalog and ranking data for populated-result scenarios.
- A browser with developer tools available for checking the address bar,
  document reloads, viewport size, and optional network throttling.

## Static validation

From `frontend/`, run the existing checks:

```powershell
npm run lint
npm run typecheck
npm run build
```

No frontend test runner is configured for this feature. Do not add or install
testing libraries; complete the interface checks below manually.

## Manual scenarios

1. **Home shortcut and shared navigation (desktop)**  
   Sign in and open `/app` (which currently resolves to `/app/catalogo`). Select
   the Ranking shortcut and verify the address is `/app/ranking`, the shared
   application layout remains visible, and the browser does not perform a full
   document reload. From another `/app` destination, select Ranking in the
   shared navigation and verify its active style. Select the Home/catalog
   destination and verify it returns to `/app/catalogo`.

2. **Legacy URL and complete query preservation**  
   Open a URL such as
   `/ranking?page=2&league=Premier%20League&tag=&tag=blue%2Fgreen&unknown=1`.
   Verify the final pathname is `/app/ranking` and the original query keys and
   values—including both `tag` entries, the blank value, encoding, and
   unrecognized parameter—remain present. Also verify the legacy redirect
   replaces rather than adds a history entry.

3. **Protected route and login return**  
   Clear the session, then open `/app/ranking?page=3&league=Premier%20League`.
   Verify the same sign-in behavior used by other `/app` routes. After a
   successful sign-in, verify the browser returns to `/app/ranking` with its
   original page and filter query. Opening `/app/ranking` while already signed
   in should display the ranking directly.

4. **Filter, pagination, and browser history**  
   At `/app/ranking`, select a league, team, and position; verify the URL and
   results reflect the selections. Change page and verify the filters remain
   represented. Use browser Back and Forward across filter, page, and
   application-destination changes; confirm both the address and displayed
   state match. Clear filters and verify the existing reset-to-first-page
   behavior.

5. **Ranking feedback and presentation**  
   Verify the existing loading, populated, empty, and error/retry states still
   render at `/app/ranking`. Confirm the ranking table/cards, filters, and
   pagination have not been redesigned.

6. **Mobile navigation and ranking at 320px**  
   Set the viewport to 320 CSS pixels. Open and close the sidebar menu, follow
   its Ranking link, and verify the active state and ranking controls remain
   usable. Check for clipped controls or unintended horizontal overflow in
   both the ranking and the current Home/catalog view.

## Expected outcome

The existing lint, type, and production build checks pass. The manual scenarios
confirm the legacy redirect, application navigation, login return, URL-backed
ranking history, and 320px responsive behavior without changing backend/API
contracts or ranking presentation.
