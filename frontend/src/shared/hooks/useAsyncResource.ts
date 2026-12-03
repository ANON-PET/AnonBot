import { useCallback, useEffect, useState, type DependencyList } from 'react'

export type AsyncState<Value> =
  | { status: 'loading' }
  | { status: 'ready'; value: Value }
  | { status: 'error'; message: string }

export function useAsyncResource<Value>(
  loader: () => Promise<Value>,
  dependencies: DependencyList,
) {
  const [state, setState] = useState<AsyncState<Value>>({ status: 'loading' })
  const [revision, setRevision] = useState(0)

  const reload = useCallback(() => setRevision((value) => value + 1), [])

  useEffect(() => {
    let active = true
    setState({ status: 'loading' })
    loader()
      .then((value) => {
        if (active) setState({ status: 'ready', value })
      })
      .catch((error: unknown) => {
        if (active) {
          setState({
            status: 'error',
            message: error instanceof Error ? error.message : '加载失败',
          })
        }
      })

    return () => {
      active = false
    }
  }, [...dependencies, revision])

  return { state, reload }
}
