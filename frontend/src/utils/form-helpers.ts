import dayjs from 'dayjs'

export interface FieldMeta {
  fieldTablename: string
  fieldChinaName: string
  propName: string
  controlType: string
  dictCode?: string | null
  fieldIsNull: number
  encrypted: string
  labelZh: string
  labelEn: string
  formColumnType: number // 0=隐藏, 1=读写, 2=只读, 3=脱敏只读
}

export interface DictItem {
  dictLabel: string
  dictValue: string
  listClass?: string
}

export interface PageConfig {
  fields: Record<string, FieldMeta[]>
  dictionaries: Record<string, DictItem[]>
}

function findField(config: PageConfig | undefined, entityCode: string, propName: string): FieldMeta | undefined {
  return config?.fields?.[entityCode]?.find(f => f.propName === propName)
}

/** 获取字段权限值：0=隐藏, 1=读写, 2=只读, 3=脱敏只读 */
export function getFieldPower(config: PageConfig | undefined, entityCode: string, propName: string): number {
  const f = findField(config, entityCode, propName)
  return f ? f.formColumnType : 0
}

export function canView(config: PageConfig | undefined, entityCode: string, propName: string): boolean {
  return getFieldPower(config, entityCode, propName) !== 0
}

export function canEdit(config: PageConfig | undefined, entityCode: string, propName: string): boolean {
  return getFieldPower(config, entityCode, propName) === 1
}

export function getFieldLabel(config: PageConfig | undefined, entityCode: string, propName: string, fallback = ''): string {
  const f = findField(config, entityCode, propName)
  return f?.labelZh || f?.fieldChinaName || fallback || propName
}

export function getDictItems(config: PageConfig | undefined, dictCode: string): DictItem[] {
  return config?.dictionaries?.[dictCode] || []
}

export function getDictLabel(config: PageConfig | undefined, dictCode: string, value: string | number | null | undefined): string {
  if (value === null || value === undefined || value === '')
    return '-'
  const item = getDictItems(config, dictCode).find(d => d.dictValue === String(value))
  return item?.dictLabel || String(value)
}

export function getDictColor(config: PageConfig | undefined, dictCode: string, value: string | number | null | undefined): string {
  const item = getDictItems(config, dictCode).find(d => d.dictValue === String(value))
  return item?.listClass || 'secondary'
}

export function formatDate(val: string | Date | null | undefined, pattern = 'YYYY-MM-DD'): string {
  if (!val)
    return '-'
  return dayjs(val).format(pattern)
}
