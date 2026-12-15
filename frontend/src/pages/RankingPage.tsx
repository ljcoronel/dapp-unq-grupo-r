import { useEffect, useMemo, useRef, useState } from 'react'
import { useSearchParams } from 'react-router'

import FeedbackState from '../components/FeedbackState'
import RankingBanner from '../components/RankingBanner'
import RankingFilters from '../components/RankingFilters'
import type { RankingFiltersState } from '../components/RankingFilters'
import RankingPagination from '../components/RankingPagination'
import RankingResults from '../components/RankingResults'
import type { RankingPage as RankingPageResponse } from '../api/ranking'
import {
  getRankingFilterOptions,
  getRankingPage,
} from '../services/rankingService'
import type { RankingFilterOptions } from '../services/rankingService'

const PAGE_LIMIT = 20

const normalizeTextFilter = (value: string | null) => {
  const normalized = value?.trim()
  return normalized ? normalized : ''
}

const parsePositiveInteger = (value: string | null) => {
  if (!value || !/^[1-9]\d*$/.test(value)) {
    return 1
  }
  const parsed = Number(value)
  return Number.isSafeInteger(parsed) && parsed > 0 ? parsed : 1
}

const RankingPage = () => {
  const [searchParams, setSearchParams] = useSearchParams()
  const [ranking, setRanking] = useState<RankingPageResponse | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [retryKey, setRetryKey] = useState(0)
  const [filterOptions, setFilterOptions] = useState<RankingFilterOptions>({
    leagues: [],
    teams: [],
    positions: [],
  })
  const listStartRef = useRef<HTMLDivElement>(null)
  const shouldFocusListAfterPageChange = useRef(false)

  const rawPage = searchParams.get('page')
  const page = parsePositiveInteger(rawPage)
  const filters: RankingFiltersState = useMemo(() => ({
    league: normalizeTextFilter(searchParams.get('league')),
    team: normalizeTextFilter(searchParams.get('team')),
    position: normalizeTextFilter(searchParams.get('position')),
  }), [searchParams])

  const hasActiveFilters = Boolean(
    filters.league || filters.team || filters.position,
  )

  useEffect(() => {
    const normalizedParams = new URLSearchParams(searchParams)
    let changed = false

    if (rawPage !== null && rawPage !== String(page)) {
      normalizedParams.set('page', '1')
      changed = true
    }
    const filterKeys = ['league', 'team', 'position']
    filterKeys.forEach((key) => {
      const value = normalizedParams.get(key)
      if (value !== null && (!value.trim() || value !== value.trim())) {
        if (value.trim()) {
          normalizedParams.set(key, value.trim())
        } else {
          normalizedParams.delete(key)
        }
        changed = true
      }
    })

    if (changed) {
      setSearchParams(normalizedParams, { replace: true })
    }
  }, [page, rawPage, searchParams, setSearchParams])

  useEffect(() => {
    const controller = new AbortController()
    void getRankingFilterOptions()
      .then((options) => {
        if (!controller.signal.aborted) {
          setFilterOptions(options)
        }
      })
      .catch(() => undefined)
    return () => controller.abort()
  }, [])

  useEffect(() => {
    if (rawPage !== null && rawPage !== String(page)) {
      return
    }

    const controller = new AbortController()
    void getRankingPage({
      page,
      limit: PAGE_LIMIT,
      ...(filters.league ? { league: filters.league } : {}),
      ...(filters.team ? { team: filters.team } : {}),
      ...(filters.position ? { position: filters.position } : {}),
    }, controller.signal)
      .then((response) => {
        if (!controller.signal.aborted) {
          setRanking(response)
        }
      })
      .catch((requestError: unknown) => {
        if (!controller.signal.aborted) {
          setRanking(null)
          setError(requestError instanceof Error
            ? requestError.message
            : 'No se pudo cargar el ranking. Intente nuevamente.')
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setIsLoading(false)
        }
      })

    return () => controller.abort()
  }, [filters.league, filters.team, filters.position, page, rawPage, retryKey])

  const updateQuery = (
    nextFilters: RankingFiltersState,
    nextPage: number,
  ) => {
    setIsLoading(true)
    setError('')
    const nextParams = new URLSearchParams(searchParams)
    nextParams.delete('league')
    nextParams.delete('team')
    nextParams.delete('position')
    if (nextPage !== 1) {
      nextParams.set('page', String(nextPage))
    } else {
      nextParams.delete('page')
    }
    if (nextFilters.league) nextParams.set('league', nextFilters.league)
    if (nextFilters.team) nextParams.set('team', nextFilters.team)
    if (nextFilters.position) nextParams.set('position', nextFilters.position)
    setSearchParams(nextParams)
  }

  const handleFilterChange = (nextFilters: RankingFiltersState) => {
    updateQuery(nextFilters, 1)
  }

  const handleClearFilters = () => {
    updateQuery({ league: '', team: '', position: '' }, 1)
  }

  const handlePageChange = (nextPage: number) => {
    shouldFocusListAfterPageChange.current = true
    updateQuery(filters, nextPage)
  }

  useEffect(() => {
    if (isLoading || !shouldFocusListAfterPageChange.current) {
      return
    }

    shouldFocusListAfterPageChange.current = false
    listStartRef.current?.focus({ preventScroll: false })
  }, [isLoading])

  const totalPages = ranking
    ? Math.max(1, Math.ceil(ranking.total / ranking.limit))
    : 1
  const showPodium = page === 1 && !hasActiveFilters

  return (
    <section className="mx-auto w-full max-w-7xl space-y-5">
      <header>
        <p className="text-sm font-semibold uppercase tracking-wide text-emerald-700">Competencia</p>
        <h1 className="mt-1 text-2xl font-black tracking-tight text-stadium-950 sm:text-3xl">Ranking global de jugadores</h1>
      </header>
      <RankingBanner />
      <RankingFilters
        filters={filters}
        options={filterOptions}
        disabled={isLoading}
        onChange={handleFilterChange}
        onClear={handleClearFilters}
      />
      <div ref={listStartRef} tabIndex={-1} className="outline-none">
        {isLoading && (
          <div role="status" aria-live="polite" aria-label="Cargando el ranking">
            <span className="sr-only">Cargando el ranking...</span>
            <div className="grid gap-3 md:grid-cols-3">
              {[0, 1, 2].map((item) => (
                <div key={item} className="h-28 animate-pulse rounded-xl border border-stadium-200 bg-stadium-100" />
              ))}
            </div>
          </div>
        )}
        {!isLoading && error && (
          <FeedbackState
            variant="error"
            message={error}
            action={{
              label: 'Reintentar',
              onClick: () => {
                setIsLoading(true)
                setError('')
                setRetryKey((value) => value + 1)
              },
            }}
          />
        )}
        {!isLoading && !error && ranking && ranking.items.length === 0 && (
          hasActiveFilters ? (
            <FeedbackState
              variant="empty"
              title="Sin resultados"
              message="No hay jugadores que coincidan con los filtros seleccionados."
              action={{ label: 'Limpiar filtros', onClick: handleClearFilters }}
            />
          ) : (
            <FeedbackState
              variant="empty"
              title="Aún no hay jugadores disponibles"
              message="El ranking se actualizará el próximo martes a las 13:00 hs."
            />
          )
        )}
        {!isLoading && !error && ranking && ranking.items.length > 0 && (
          <div className="space-y-4">
            <RankingResults
              players={ranking.items}
              page={page}
              limit={ranking.limit || PAGE_LIMIT}
              showPodium={showPodium}
            />
            <RankingPagination
              page={page}
              totalPages={totalPages}
              total={ranking.total}
              disabled={isLoading}
              onPageChange={handlePageChange}
            />
          </div>
        )}
      </div>
    </section>
  )
}

export default RankingPage
