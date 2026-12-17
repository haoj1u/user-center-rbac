interface Option {
  label: string
  value: number
}

export const STATUS_OPTIONS: Option[] = [
  { label: '启用', value: 1 },
  { label: '禁用', value: 0 },
]

export const SUCCESS_OPTIONS: Option[] = [
  { label: '成功', value: 1 },
  { label: '失败', value: 0 },
]

export const GENDER_OPTIONS: Option[] = [
  { label: '未知', value: 0 },
  { label: '男', value: 1 },
  { label: '女', value: 2 },
]

export const DATA_SCOPE_OPTIONS: Option[] = [
  { label: '全部数据', value: 1 },
  { label: '本部门数据', value: 2 },
  { label: '仅本人数据', value: 3 },
]

export const PERMISSION_TYPE_OPTIONS: Option[] = [
  { label: '目录', value: 1 },
  { label: '菜单', value: 2 },
  { label: '按钮', value: 3 },
  { label: '接口', value: 4 },
]

export const HTTP_METHOD_OPTIONS = ['GET', 'POST', 'PUT', 'DELETE', 'PATCH']

export function labelOf(options: Option[], value?: number | null): string {
  if (value === undefined || value === null) {
    return '-'
  }
  return options.find((item) => item.value === value)?.label ?? String(value)
}

export function permissionTypeTag(type: number): 'primary' | 'success' | 'warning' | 'info' | 'danger' {
  switch (type) {
    case 1:
      return 'info'
    case 2:
      return 'primary'
    case 3:
      return 'success'
    default:
      return 'warning'
  }
}
