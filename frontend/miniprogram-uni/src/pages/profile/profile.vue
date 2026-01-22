<template>
  <view class="profile-page">
    <!-- 用户信息卡片 -->
    <view v-if="userInfo" class="user-header card mb-md">
      <view class="user-avatar">
        <text class="avatar-text">{{ userInfo.name.charAt(0) }}</text>
      </view>
      <view class="user-details">
        <view class="user-name">{{ userInfo.name }}</view>
        <view class="user-meta">
          <text class="user-class">{{ userInfo.class }}</text>
          <text class="separator">|</text>
          <text class="user-role">{{ roleName }}</text>
        </view>
      </view>
    </view>

    <!-- 扣分记录列表 -->
    <view class="records-section">
      <view class="section-title mb-md">扣分记录</view>

      <!-- 按日期分组显示 -->
      <view v-if="groupedRecords.length > 0" class="records-list">
        <view
          v-for="group in groupedRecords"
          :key="group.date"
          class="record-group"
        >
          <view class="record-date-header">{{ formatDate(group.date) }}</view>

          <view
            v-for="record in group.records"
            :key="record.recordId"
            class="record-card card"
          >
            <view class="record-header">
              <view class="record-category-row">
                <view
                  class="category-dot"
                  :style="{ backgroundColor: getCategoryColor(record.rule?.category) }"
                ></view>
                <text class="record-item-name">{{ record.rule?.itemName || '未知项' }}</text>
              </view>
              <text class="record-points">-{{ record.points }}分</text>
            </view>
            <view v-if="record.remarks" class="record-remarks">
              {{ record.remarks }}
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-else class="empty-state">
        <text class="empty-state-text">暂无扣分记录，继续保持好习惯！</text>
      </view>
    </view>

    <!-- 退出登录按钮 -->
    <view class="logout-section">
      <button class="logout-btn" @tap="handleLogout">退出登录</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { recordsApi } from '@/api'
import { formatRole, formatDate } from '@/utils/format'
import type { DeductionRecord } from '@/types'

// ========== 类型定义 ==========
interface RecordGroup {
  date: string
  records: DeductionRecord[]
}

// ========== 状态 ==========
const userStore = useUserStore()
const loading = ref(false)
const records = ref<DeductionRecord[]>([])

// ========== 计算属性 ==========
const userInfo = computed(() => userStore.userInfo)
const roleName = computed(() => userInfo.value ? formatRole(userInfo.value.role) : '')

/**
 * 按日期分组
 */
const groupedRecords = computed(() => {
  if (records.value.length === 0) return []

  const groupMap = new Map<string, DeductionRecord[]>()

  records.value.forEach((record) => {
    const date = record.deductionDate.split('T')[0]

    if (!groupMap.has(date)) {
      groupMap.set(date, [])
    }

    groupMap.get(date)!.push(record)
  })

  // 转换为数组并按日期排序
  return Array.from(groupMap.entries())
    .map(([date, records]) => ({ date, records }))
    .sort((a, b) => new Date(b.date).getTime() - new Date(a.date).getTime())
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
 * 加载扣分记录
 */
async function loadRecords() {
  if (!userInfo.value) return

  loading.value = true

  try {
    const res = await recordsApi.getStudentRecords(userInfo.value.studentId, 1, 100)

    if (res.code === 200 && res.data) {
      records.value = res.data.records || []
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
 * 退出登录
 */
function handleLogout() {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.showToast({
          title: '已退出登录',
          icon: 'success'
        })

        // TODO: 跳转到登录页
        setTimeout(() => {
          console.log('Redirect to login')
        }, 1500)
      }
    }
  })
}

/**
 * 获取分类颜色
 */
function getCategoryColor(category?: string): string {
  if (!category) return '#88C9A1'

  const colorMap: Record<string, string> = {
    '内务卫生': '#88C9A1',
    '纪律': '#FFB347',
    '安全': '#6BB6E6'
  }
  return colorMap[category] || '#88C9A1'
}
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: 100vh;
  padding: 32rpx;
}

/* 用户信息头部 */
.user-header {
  display: flex;
  align-items: center;
  gap: 24rpx;
  background: linear-gradient(135deg, #88C9A1 0%, #6FB087 100%);
  color: #FFFFFF;
}

.user-avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-text {
  font-size: 48rpx;
  font-weight: 600;
}

.user-details {
  flex: 1;
}

.user-name {
  font-size: 40rpx;
  font-weight: 600;
  margin-bottom: 8rpx;
}

.user-meta {
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 26rpx;
  opacity: 0.9;
}

.separator {
  opacity: 0.6;
}

/* 记录部分 */
.records-section {
  margin-top: 48rpx;
}

.section-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333333;
}

/* 记录列表 */
.records-list {
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.record-group {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.record-date-header {
  font-size: 28rpx;
  font-weight: 500;
  color: #888888;
  padding-left: 8rpx;
}

.record-card {
  background-color: #FFFFFF;
  padding: 24rpx;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16rpx;
}

.record-category-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex: 1;
}

.category-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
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

.record-remarks {
  font-size: 26rpx;
  color: #888888;
  line-height: 1.6;
  padding-left: 28rpx;
}

/* 退出登录 */
.logout-section {
  margin-top: 64rpx;
}

.logout-btn {
  width: 100%;
  background-color: #FFFFFF;
  color: #FFB347;
  border: 2rpx solid #FFB347;
  border-radius: 48rpx;
  padding: 24rpx;
  font-size: 32rpx;
  font-weight: 500;
}

.logout-btn::after {
  border: none;
}
</style>
