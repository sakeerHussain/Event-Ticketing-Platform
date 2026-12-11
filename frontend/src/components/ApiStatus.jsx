import { useEffect, useState } from 'react'
import { getHealth } from '../api/health'

// There is no "empty" state: a health check either answers "ok" or it has failed.
export default function ApiStatus() {
  const [state, setState] = useState('loading') // 'loading' | 'ok' | 'error'
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()

    getHealth({ signal: controller.signal })
      .then((health) => setState(health.status === 'ok' ? 'ok' : 'error'))
      .catch(() => {
        // An aborted request is not a failure (StrictMode runs effects twice in dev)
        if (!controller.signal.aborted) setState('error')
      })

    return () => controller.abort()
  }, [attempt])

  function retry() {
    setState('loading')
    setAttempt((n) => n + 1)
  }

  return (
    <div className="flex flex-col items-center gap-3">
      <p role="status" className="font-medium">
        {state === 'loading' && <span className="text-slate-400">Checking API…</span>}
        {state === 'ok' && <span className="text-emerald-400">API: ok</span>}
        {state === 'error' && <span className="text-rose-400">API: unreachable</span>}
      </p>
      {state === 'error' && (
        <button
          type="button"
          onClick={retry}
          className="rounded-md border border-slate-600 px-4 py-2 text-sm hover:bg-slate-800 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-slate-300"
        >
          Retry
        </button>
      )}
    </div>
  )
}
