export function formatDateTime(value?: string | null): string {
  if (!value) {
    return '-'
  }
  return value.replace('T', ' ').slice(0, 19)
}

/** 过滤掉 undefined / null / 空字符串，作为查询参数提交 */
export function cleanParams<T extends Record<string, unknown>>(source: T): Record<string, unknown> {
  const result: Record<string, unknown> = {}
  Object.entries(source).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      result[key] = value
    }
  })
  return result
}
