export function parsePositiveInteger(value: string | null | undefined): number | null {
  if (value === null || value === undefined || value.trim() === '') return null

  const parsed = Number(value)
  return Number.isSafeInteger(parsed) && parsed > 0 ? parsed : null
}
