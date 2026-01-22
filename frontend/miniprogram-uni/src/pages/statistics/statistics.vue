<template>
  <view class="statistics-page">
    <!-- 时间范围选择 -->
    <view class="time-range-selector mb-md">
      <view
        v-for="range in timeRanges"
        :key="range.value"
        class="time-range-item"
        :class="{ active: selectedRange === range.value }"
        @tap="selectRange(range.value)"
      >
        {{ range.label }}
      </view>
    </view>

    <!-- 统计卡片 -->
    <view v-if="categoryStats.length > 0" class="category-stats mb-md">
      <view
        v-for="stat in categoryStats"
        :key="stat.category"
        class="category-stat-card card"
      >
        <view class="stat-header">
          <text class="stat-category">{{ stat.category }}</text>
          <text class="stat-count">{{ stat.count }}次</text>
        </view>
        <view class="stat-progress">
          <view
            class="stat-progress-bar"
            :style="{
              width: `${stat.percentage}%`,
              backgroundColor: getCategoryColor(stat.category)
            }"
          ></view>
        </view>
        <view class="stat-footer">
          <text class="stat-points">-{{ stat.totalPoints }}分</text>
          <text class="stat-percentage">{{ stat.percentage.toFixed(1) }}%</text>
        </view>
      </view>
    </view>

    <!-- 空状态 -->
    <view v-else class="empty-state">
      <text class="empty-state-text">该时间段内暂无扣分记录</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { recordsApi } from '@/api'
// import { getCategoryColor } from '@/utils/format'
import type { DeductionRecord } from '@/types'

// ========== 类型定义 ==========
interface TimeRange {
  label: string
  value: string
}

interface CategoryStat {
  category: string
  count: number
  totalPoints: number
  percentage: number
}

// ========== 状态 ==========
const userStore = useUserStore()
const loading = ref(false)
const selectedRange = ref('week')
const records = ref<DeductionRecord[]>([])

// 时间范围选项
const timeRanges: TimeRange[] = [
  { label: '本周', value: 'week' },
  { label: '本月', value: 'month' },
  { label: '本学期', value: 'semester' }
]

// ========== 计算属性 ==========
const userInfo = computed(() => userStore.userInfo)

/**
 * 分类统计数据
 */
const categoryStats = computed(() => {
  if (records.value.length === 0) return []

  // 按分类分组
  const categoryMap = new Map<string, CategoryStat>()

  records.value.forEach((record) => {
    const category = record.rule?.category || '未知'

    if (!categoryMap.has(category)) {
      categoryMap.set(category, {
        category,
        count: 0,
        totalPoints: 0,
        percentage: 0
      })
    }

    const stat = categoryMap.get(category)!
    stat.count++
    stat.totalPoints += record.points
  })

  // 计算百分比
  const totalPoints = Array.from(categoryMap.values()).reduce(
    (sum, stat) => sum + stat.totalPoints,
    0
  )

  categoryMap.forEach((stat) => {
    stat.percentage = totalPoints > 0 ? (stat.totalPoints / totalPoints) * 100 : 0
  })

  // 转换为数组并排序
  return Array.from(categoryMap.values()).sort((a, b) => b.totalPoints - a.totalPoints)
})

// ========== 生命周期 ==========
onMounted(() => {
  loadRecords()
})

onPullDownRefresh(async () => {
  await loadRecords()
  uni.stopPullDownRefresh()
})

// ========== 方法 ==========
/**
 * 选择时间范围
 */
function selectRange(range: string) {
  selectedRange.value = range
  loadRecords()
}

/**
 * 加载扣分记录
 */
async function loadRecords() {
  if (!userInfo.value) return

  loading.value = true

  try {
    const res = await recordsApi.getStudentRecords(userInfo.value.studentId, 1, 100)

    if (res.code === 200 && res.data) {
      // 根据时间范围筛选记录
      const allRecords = res.data.records || []
      records.value = filterRecordsByRange(allRecords, selectedRange.value)
    }
  } catch (error) {
    console.error('加载记录失败:', error)
    uni.showToast({
      title: '加载失败',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

/**
 * 根据时间范围筛选记录
 */
function filterRecordsByRange(records: DeductionRecord[], range: string): DeductionRecord[] {
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())

  let startDate: Date

  switch (range) {
    case 'week':
      // 本周一
      const dayOfWeek = today.getDay()
      const diff = dayOfWeek === 0 ? 6 : dayOfWeek - 1
      startDate = new Date(today)
      startDate.setDate(today.getDate() - diff)
      break

    case 'month':
      // 本月1号
      startDate = new Date(now.getFullYear(), now.getMonth(), 1)
      break

    case 'semester':
      // 本学期开学时间 (假设为9月1日或2月1日)
      const currentMonth = now.getMonth() + 1
      if (currentMonth >= 2 && currentMonth <= 7) {
        // 春季学期：2月1日
        startDate = new Date(now.getFullYear(), 1, 1)
      } else {
        // 秋季学期：9月1日
        const year = currentMonth >= 9 ? now.getFullYear() : now.getFullYear() - 1
        startDate = new Date(year, 8, 1)
      }
      break

    default:
      startDate = new Date(0)
  }

  return records.filter((record) => {
    const recordDate = new Date(record.deductionDate)
    return recordDate >= startDate && recordDate <= now
  })
}

/**
 * 获取分类颜色
 */
function getCategoryColor(category: string): string {
  const colorMap: Record<string, string> = {
    '内务卫生': '#88C9A1',
    '纪律': '#FFB347',
    '安全': '#6BB6E6'
  }
  return colorMap[category] || '#88C9A1'
}
</script>

<style lang="scss" scoped>
.statistics-page {
  min-height: 100vh;
  padding: 32rpx;
}

/* 时间范围选择器 */
.time-range-selector {
  display: flex;
  gap: 16rpx;
  background-color: #FFFFFF;
  border-radius: 24rpx;
  padding: 16rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.time-range-item {
  flex: 1;
  text-align: center;
  padding: 16rpx;
  border-radius: 16rpx;
  font-size: 28rpx;
  color: #666666;
  transition: all 150ms;
}

.time-range-item.active {
  background-color: #88C9A1;
  color: #FFFFFF;
  font-weight: 500;
}

/* 分类统计卡片 */
.category-stats {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.category-stat-card {
  background-color: #FFFFFF;
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.stat-category {
  font-size: 32rpx;
  font-weight: 500;
  color: #333333;
}

.stat-count {
  font-size: 28rpx;
  color: #888888;
}

.stat-progress {
  height: 16rpx;
  background-color: #F5F5F5;
  border-radius: 8rpx;
  overflow: hidden;
  margin-bottom: 16rpx;
}

.stat-progress-bar {
  height: 100%;
  border-radius: 8rpx;
  transition: width 300ms;
}

.stat-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-points {
  font-size: 36rpx;
  font-weight: 600;
  color: #FFB347;
}

.stat-percentage {
  font-size: 24rpx;
  color: #888888;
}
</style>
