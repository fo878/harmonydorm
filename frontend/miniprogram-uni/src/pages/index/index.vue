<template>
  <view class="index-page">
    <!-- 用户信息卡片 -->
    <view v-if="userInfo" class="user-card card mb-md">
      <view class="user-info">
        <view class="user-name">{{ userInfo.name }}</view>
        <view class="user-details">
          <text class="user-class">{{ userInfo.class }}</text>
          <text class="separator">|</text>
          <text class="user-dorm">{{ dormNumber }}</text>
        </view>
        <view class="user-role">
          <text class="tag">{{ roleName }}</text>
        </view>
      </view>
    </view>

    <!-- 统计数据 -->
    <view v-if="stats" class="stats-grid mb-md">
      <view class="stat-card">
        <view class="stat-label">总扣分</view>
        <view class="stat-value stat-value-negative">{{ stats.totalPoints || 0 }}</view>
        <view class="stat-unit">分</view>
      </view>
      <view class="stat-card">
        <view class="stat-label">记录数</view>
        <view class="stat-value">{{ stats.recordCount || 0 }}</view>
        <view class="stat-unit">条</view>
      </view>
    </view>

    <!-- 最近记录 -->
    <view class="recent-records-section">
      <view class="section-header">
        <text class="section-title">最近记录</text>
        <text class="section-more" @tap="goToProfile">查看全部</text>
      </view>

      <view v-if="recentRecords.length > 0" class="record-list">
        <view
          v-for="record in recentRecords"
          :key="record.recordId"
          class="record-item"
        >
          <view class="record-header">
            <text class="record-item-name">{{ record.rule?.itemName || '未知项' }}</text>
            <text class="record-points">-{{ record.points }}分</text>
          </view>
          <view class="record-footer">
            <text class="record-date">{{ formatRelativeTime(record.deductionDate) }}</text>
            <text
              v-if="record.rule"
              class="record-category"
              :class="getCategoryClass(record.rule.category)"
            >
              {{ record.rule.category }}
            </text>
          </view>
        </view>
      </view>

      <view v-else class="empty-state">
        <text class="empty-state-text">暂无扣分记录，继续保持好习惯！</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onShow, onPullDownRefresh } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { statisticsApi, recordsApi } from '@/api'
import { formatRole, formatRelativeTime } from '@/utils/format'
import type { StudentStatisticsResponse, DeductionRecord } from '@/types'

// ========== 状态 ==========
const userStore = useUserStore()
const loading = ref(false)
const stats = ref<StudentStatisticsResponse | null>(null)
const recentRecords = ref<DeductionRecord[]>([])

// ========== 计算属性 ==========
const userInfo = computed(() => userStore.userInfo)
const roleName = computed(() => userInfo.value ? formatRole(userInfo.value.role) : '')
const dormNumber = computed(() => {
  // TODO: 从宿舍信息获取宿舍号
  return '101'
})

// ========== 生命周期 ==========
onShow(() => {
  if (userStore.isLoggedIn) {
    loadData()
  }
})

onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})

onMounted(() => {
  if (!userStore.isLoggedIn) {
    uni.showModal({
      title: '提示',
      content: '您还未登录，请先登录',
      showCancel: false,
      success: () => {
        // TODO: 跳转到登录页
        console.log('Redirect to login')
      }
    })
  }
})

// ========== 方法 ==========
/**
 * 加载数据
 */
async function loadData() {
  if (!userInfo.value) return

  loading.value = true

  try {
    await Promise.all([
      loadStats(),
      loadRecentRecords()
    ])
  } catch (error) {
    console.error('加载数据失败:', error)
    uni.showToast({
      title: '加载数据失败',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

/**
 * 加载统计数据
 */
async function loadStats() {
  if (!userInfo.value) return

  const res = await statisticsApi.getStudent(userInfo.value.studentId)
  if (res.code === 200 && res.data) {
    stats.value = res.data
  }
}

/**
 * 加载最近记录
 */
async function loadRecentRecords() {
  if (!userInfo.value) return

  const res = await recordsApi.getStudentRecords(userInfo.value.studentId, 1, 5)
  if (res.code === 200 && res.data) {
    recentRecords.value = res.data.records || []
  }
}

/**
 * 获取扣分类别样式类
 */
function getCategoryClass(category: string): string {
  const classMap: Record<string, string> = {
    '内务卫生': 'tag-hygiene',
    '纪律': 'tag-discipline',
    '安全': 'tag-safety'
  }
  return classMap[category] || 'tag-hygiene'
}

/**
 * 跳转到个人页
 */
function goToProfile() {
  uni.switchTab({
    url: '/pages/profile/profile'
  })
}
</script>

<style lang="scss" scoped>
.index-page {
  min-height: 100vh;
  padding: 32rpx;
}

/* 用户信息卡片 */
.user-card {
  background: linear-gradient(135deg, #88C9A1 0%, #6FB087 100%);
  color: #FFFFFF;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.user-name {
  font-size: 48rpx;
  font-weight: 600;
}

.user-details {
  display: flex;
  align-items: center;
  gap: 16rpx;
  font-size: 28rpx;
  opacity: 0.9;
}

.separator {
  opacity: 0.6;
}

.user-role .tag {
  background-color: rgba(255, 255, 255, 0.2);
  color: #FFFFFF;
  padding: 8rpx 24rpx;
  border-radius: 24rpx;
  font-size: 24rpx;
  align-self: flex-start;
}

/* 统计数据网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24rpx;
}

.stat-card {
  background-color: #FFFFFF;
  border-radius: 24rpx;
  padding: 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.stat-label {
  font-size: 28rpx;
  color: #888888;
  margin-bottom: 16rpx;
}

.stat-value {
  font-size: 56rpx;
  font-weight: 600;
  color: #88C9A1;
  margin-bottom: 8rpx;
}

.stat-value-negative {
  color: #FFB347;
}

.stat-unit {
  font-size: 24rpx;
  color: #AAAAAA;
}

/* 最近记录 */
.recent-records-section {
  margin-top: 48rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333333;
}

.section-more {
  font-size: 28rpx;
  color: #88C9A1;
}

/* 记录列表 */
.record-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.record-item {
  background-color: #FFFFFF;
  border-radius: 24rpx;
  padding: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.record-item-name {
  font-size: 32rpx;
  font-weight: 500;
  color: #333333;
}

.record-points {
  font-size: 36rpx;
  font-weight: 600;
  color: #FFB347;
}

.record-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.record-date {
  font-size: 24rpx;
  color: #888888;
}

.record-category {
  font-size: 24rpx;
  padding: 8rpx 16rpx;
  border-radius: 12rpx;
}
</style>
