interface FeedbackStateProps {
  title?: string
  message: string
  variant?: 'loading' | 'error' | 'empty' | 'info' | 'unavailable'
  retryLabel?: string
  action?: {
    label: string
    onClick: () => void
  }
}

const variantStyles = {
  loading: 'border-stadium-200 bg-white text-stadium-700',
  error: 'border-rose-200 bg-rose-50 text-rose-800',
  empty: 'border-stadium-200 bg-white text-stadium-700',
  info: 'border-emerald-200 bg-emerald-50 text-emerald-900',
  unavailable: 'border-amber-200 bg-amber-50 text-amber-900',
}

const FeedbackState = ({
  title,
  message,
  variant = 'info',
  retryLabel,
  action,
}: FeedbackStateProps) => (
  <div
    className={`rounded-xl border p-6 text-center shadow-sm ${variantStyles[variant]}`}
    role={variant === 'error' ? 'alert' : 'status'}
    aria-live={variant === 'error' ? 'assertive' : 'polite'}
  >
    {variant === 'loading' && (
      <div
        className="mx-auto mb-4 h-7 w-7 animate-spin rounded-full border-4 border-stadium-200 border-t-emerald-600"
        aria-hidden="true"
      />
    )}
    {title && <h2 className="font-semibold">{title}</h2>}
    <p className={title ? 'mt-1 text-sm' : 'text-sm'}>{message}</p>
    {(action || retryLabel) && (
      <button
        type="button"
        onClick={action?.onClick}
        className="mt-4 rounded-lg bg-emerald-700 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-800"
      >
        {action?.label ?? retryLabel}
      </button>
    )}
  </div>
)

export default FeedbackState
