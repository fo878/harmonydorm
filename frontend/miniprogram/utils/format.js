// utils/format.js - 格式化工具

// 格式化日期
function formatDate(date, format = 'YYYY-MM-DD') {
  if (!date) return ''
  
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

// 格式化相对时间（今天、昨天等）
function formatRelativeTime(date) {
  if (!date) return ''
  
  const d = new Date(date)
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)

  const dDate = d.toDateString()
  const todayDate = today.toDateString()
  const yesterdayDate = yesterday.toDateString()

  if (dDate === todayDate) {
    return '今天'
  } else if (dDate === yesterdayDate) {
    return '昨天'
  } else {
    return formatDate(date, 'MM-DD')
  }
}

// 格式化角色名称
function formatRole(role) {
  const roleMap = {
    'ADMIN': '管理员',
    'TEACHER': '班主任',
    'STUDENT': '学生'
  }
  return roleMap[role] || role
}

// 格式化扣分类别颜色
function getCategoryColor(category) {
  const colorMap = {
    '内务卫生': '#67C23A',
    '纪律': '#E6A23C',
    '安全': '#F56C6C'
  }
  return colorMap[category] || '#409EFF'
}

// 格式化数字（超过1000显示为1k）
function formatNumber(num) {
  if (!num && num !== 0) return ''
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

module.exports = {
  formatDate,
  formatRelativeTime,
  formatRole,
  getCategoryColor,
  formatNumber
}
