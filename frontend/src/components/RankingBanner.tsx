const RankingBanner = () => (
  <aside
    className="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-950"
    aria-label="Información de actualización del ranking"
  >
    <span className="font-semibold">Próxima actualización:</span>{' '}
    martes a las <time>13:00</time> (hora de Argentina).
  </aside>
)

export default RankingBanner
