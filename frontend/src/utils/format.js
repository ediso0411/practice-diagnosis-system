// 通用格式化与数据转换工具

export const TYPE_LABELS = {
  SINGLE: '单选题',
  MULTIPLE: '多选题',
  JUDGE: '判断题',
  FILL: '填空题'
}

export const TYPE_TAG_TYPES = {
  SINGLE: 'primary',
  MULTIPLE: 'success',
  JUDGE: 'warning',
  FILL: 'info'
}

export const MODE_LABELS = {
  RANDOM: '随机练习',
  WRONG: '错题重练',
  DIAGNOSIS: '推荐专项练习'
}

export const MODE_TAG_TYPES = {
  RANDOM: 'primary',
  WRONG: 'danger',
  DIAGNOSIS: 'warning'
}

export const DIFFICULTY_LABELS = {
  1: '易',
  2: '中',
  3: '难'
}

export const DIFFICULTY_TAG_TYPES = {
  1: 'success',
  2: 'warning',
  3: 'danger'
}

export const KP_STATUS_LABELS = {
  GOOD: '良好',
  WEAK: '薄弱',
  INSUFFICIENT: '数据不足'
}

export const KP_STATUS_TAG_TYPES = {
  GOOD: 'success',
  WEAK: 'danger',
  INSUFFICIENT: 'info'
}

export function typeLabel(type) {
  return TYPE_LABELS[type] || type || '-'
}

export function modeLabel(mode) {
  return MODE_LABELS[mode] || mode || '-'
}

export function difficultyLabel(difficulty) {
  if (difficulty === null || difficulty === undefined || difficulty === '') return '-'
  return DIFFICULTY_LABELS[Number(difficulty)] || String(difficulty)
}

/** 索引转选项字母：0 -> A */
export function letterAt(index) {
  return String.fromCharCode(65 + index)
}

/** 秒 -> mm:ss */
export function formatDuration(seconds) {
  const s = Math.max(0, Math.floor(Number(seconds) || 0))
  const m = Math.floor(s / 60)
  const r = s % 60
  return `${String(m).padStart(2, '0')}:${String(r).padStart(2, '0')}`
}

/** 分数展示：整数不带小数，其他保留一位 */
export function formatScore(value) {
  if (value === null || value === undefined || value === '') return '--'
  const n = Number(value)
  if (Number.isNaN(n)) return String(value)
  return Number.isInteger(n) ? String(n) : n.toFixed(1)
}

/** 掌握度等百分比展示 */
export function formatPercent(value) {
  if (value === null || value === undefined || value === '') return '--'
  const n = Number(value)
  if (Number.isNaN(n)) return '--'
  return `${Number.isInteger(n) ? n : n.toFixed(1)}%`
}

/** 解析 yyyy-MM-dd HH:mm:ss 为本地 Date（兼容各浏览器） */
export function parseDateTime(str) {
  if (!str) return null
  if (str instanceof Date) return str
  const m = String(str).match(/^(\d{4})-(\d{1,2})-(\d{1,2})(?:[ T](\d{1,2}):(\d{1,2})(?::(\d{1,2}))?)?/)
  if (m) {
    return new Date(
      Number(m[1]),
      Number(m[2]) - 1,
      Number(m[3]),
      Number(m[4] || 0),
      Number(m[5] || 0),
      Number(m[6] || 0)
    )
  }
  const d = new Date(str)
  return Number.isNaN(d.getTime()) ? null : d
}

/** 题干 / 内容截断 */
export function truncate(text, length = 40) {
  if (text === null || text === undefined) return ''
  const str = String(text)
  return str.length > length ? `${str.slice(0, length)}...` : str
}

/** 过滤掉空值，用于查询参数 */
export function cleanParams(obj) {
  const out = {}
  Object.keys(obj || {}).forEach((key) => {
    const value = obj[key]
    if (value === undefined || value === null || value === '') return
    if (Array.isArray(value) && value.length === 0) return
    out[key] = value
  })
  return out
}

/** 规范化知识点树：移除空的 children 数组，避免树组件出现无意义的展开箭头 */
export function normalizeTree(list) {
  if (!Array.isArray(list)) return []
  return list.map((node) => {
    const item = { ...node }
    if (Array.isArray(node.children) && node.children.length > 0) {
      item.children = normalizeTree(node.children)
    } else {
      delete item.children
    }
    return item
  })
}

/** 树拍平为数组 */
export function flattenTree(list, result = []) {
  if (!Array.isArray(list)) return result
  list.forEach((node) => {
    result.push(node)
    if (Array.isArray(node.children) && node.children.length > 0) {
      flattenTree(node.children, result)
    }
  })
  return result
}

/** 在树中查找节点及其所有后代 id（按字符串比较） */
export function collectSubtreeIds(tree, targetId) {
  const ids = []
  const target = String(targetId)
  const walk = (nodes) => {
    if (!Array.isArray(nodes)) return
    nodes.forEach((node) => {
      if (String(node.id) === target) {
        collectIds(node, ids)
      } else if (Array.isArray(node.children)) {
        walk(node.children)
      }
    })
  }
  const collectIds = (node, acc) => {
    acc.push(String(node.id))
    if (Array.isArray(node.children)) {
      node.children.forEach((child) => collectIds(child, acc))
    }
  }
  walk(tree)
  return ids
}

/** 从树中移除指定节点及其后代（用于父级选择时排除自身） */
export function excludeSubtree(tree, excludeIds) {
  const excluded = new Set((excludeIds || []).map((id) => String(id)))
  const walk = (nodes) =>
    (nodes || [])
      .filter((node) => !excluded.has(String(node.id)))
      .map((node) => {
        const item = { ...node }
        if (Array.isArray(node.children) && node.children.length > 0) {
          item.children = walk(node.children)
          if (item.children.length === 0) delete item.children
        } else {
          delete item.children
        }
        return item
      })
  return walk(tree)
}

/** 判断某个 item 是否已作答 */
export function hasAnswer(value) {
  if (value === null || value === undefined) return false
  if (Array.isArray(value)) return value.length > 0
  return String(value).trim() !== ''
}

/** 答案展示文本（填空多个答案用 / 分隔） */
export function formatAnswerText(type, answer) {
  if (answer === null || answer === undefined || String(answer).trim() === '') return '未作答'
  const raw = String(answer).trim()
  if (type === 'FILL') {
    return raw
      .split('|')
      .map((s) => s.trim())
      .filter(Boolean)
      .join(' / ')
  }
  return raw
}
