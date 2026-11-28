// 后端 Long 统一按字符串返回；前端所有 ID 也统一用字符串，避免大整数精度问题。
export function toIdString(value) {
  return value === null || value === undefined || value === '' ? value : String(value)
}

export function normalizePage(result) {
  if (Array.isArray(result)) {
    return { records: result, total: result.length, current: 1, size: result.length || 10 }
  }

  const source = result?.data ?? result ?? {}
  const records = source.records ?? source.rows ?? source.list ?? []
  return {
    records: Array.isArray(records) ? records : [],
    total: Number(source.total ?? source.count ?? 0),
    current: Number(source.current ?? source.pageNum ?? 1),
    size: Number(source.size ?? source.pageSize ?? 10)
  }
}

export function normalizeList(result) {
  if (Array.isArray(result)) return result
  const source = result?.data ?? result ?? {}
  const list = source.list ?? source.records ?? source.rows ?? source.items ?? []
  return Array.isArray(list) ? list : []
}

export function buildTree(list, options = {}) {
  const {
    idKey = 'id',
    parentKey = 'parentId',
    childrenKey = 'children'
  } = options
  const items = Array.isArray(list) ? list : []
  const nodeMap = new Map()

  items.forEach((item) => {
    const node = {
      ...item,
      [idKey]: toIdString(item[idKey]),
      [parentKey]: toIdString(item[parentKey]),
      [childrenKey]: []
    }
    nodeMap.set(node[idKey], node)
  })

  const roots = []
  nodeMap.forEach((node) => {
    const parent = nodeMap.get(toIdString(node[parentKey]))
    if (parent && parent !== node) {
      parent[childrenKey].push(node)
    } else {
      roots.push(node)
    }
  })
  return roots
}

export function ensureTree(result, options = {}) {
  const list = normalizeList(result)
  const childrenKey = options.childrenKey || 'children'
  const hasNestedChildren = list.some(
    (item) => Array.isArray(item[childrenKey]) && item[childrenKey].length > 0
  )
  return hasNestedChildren ? list : buildTree(list, options)
}

export function splitCsv(value) {
  if (Array.isArray(value)) return value.filter(Boolean)
  if (!value) return []
  return String(value)
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
}

export function joinCsv(value) {
  return Array.isArray(value) ? value.filter(Boolean).join(',') : value || ''
}

export function toIdArray(value) {
  const source = Array.isArray(value) ? value : splitCsv(value)
  const seen = new Set()
  return source
    .map((item) => toIdString(item))
    .filter((item) => {
      if (item === null || item === undefined || item === '') return false
      if (seen.has(item)) return false
      seen.add(item)
      return true
    })
}

/** 判断字符串是否是可解析的 JSON；空值视为合法。 */
export function isValidJson(value) {
  if (value === null || value === undefined || value === '') return true
  if (typeof value === 'object') return true
  try {
    JSON.parse(value)
    return true
  } catch {
    return false
  }
}

/** 把 JSON 字符串或对象格式化为缩进文本，解析失败时原样返回。 */
export function formatJsonText(value) {
  if (value === null || value === undefined || value === '') return ''
  try {
    const parsed = typeof value === 'string' ? JSON.parse(value) : value
    return JSON.stringify(parsed, null, 2)
  } catch {
    return String(value)
  }
}

/** 读取 JSON 数组/对象中的字段，失败时回退。 */
export function parseJson(value, fallback = null) {
  if (value === null || value === undefined || value === '') return fallback
  if (typeof value === 'object') return value
  try {
    return JSON.parse(value)
  } catch {
    return fallback
  }
}

/** 把数组 ID 序列化为 JSON 字符串，供 role_ids / sync_scope 等 JSON 列提交。 */
export function toJsonArray(ids) {
  return JSON.stringify(toIdArray(ids))
}

export function formatDateTime(value) {
  return value || '-'
}

export function formatDuration(startTime, endTime) {
  if (!startTime) return '-'
  const start = new Date(String(startTime).replace(/-/g, '/')).getTime()
  if (Number.isNaN(start)) return '-'
  const end = endTime ? new Date(String(endTime).replace(/-/g, '/')).getTime() : Date.now()
  if (Number.isNaN(end)) return '-'
  const seconds = Math.max(0, Math.round((end - start) / 1000))
  if (seconds < 60) return `${seconds} 秒`
  const minutes = Math.floor(seconds / 60)
  if (minutes < 60) return `${minutes} 分 ${seconds % 60} 秒`
  return `${Math.floor(minutes / 60)} 时 ${minutes % 60} 分`
}