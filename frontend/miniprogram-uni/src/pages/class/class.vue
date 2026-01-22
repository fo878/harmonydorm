<template>
  <view class="class-page">
    <!-- 权限检查 -->
    <view v-if="!canViewClassStats" class="permission-denied">
      <text class="denied-text">您没有权限查看班级统计</text>
    </view>

    <!-- 班级统计内容 -->
    <view v-else>
      <!-- 班级统计卡片 -->
      <view v-if="classStats" class="class-stats-card card mb-md">
        <view class="stats-header">
          <text class="stats-title">{{ classStats.class }}</text>
          <text class="stats-rank">排名: {{ classStats.rank }}</text>
        </view>
        <view class="stats-grid">
          <view class="stat-item">
            <view class="stat-label">学生数</view>
            <view class="stat-value">{{ classStats.studentCount }}</view>
          </view>
          <view class="stat-item">
            <view class="stat-label">总扣分</view>
            <view class="stat-value stat-value-negative">{{ classStats.totalPoints }}</view>
          </view>
          <view class="stat-item">
            <view class="stat-label">平均分</view>
            <view class="stat-value">{{ classStats.avgPoints.toFixed(1) }}</view>
          </view>
        </view>
      </view>

      <!-- 学生排名列表 -->
      <view class="student-ranking-section">
        <view class="section-title mb-md">学生排名</view>

        <view v-if="studentRankings.length > 0" class="ranking-list">
          <view
            v-for="(student, index) in studentRankings"
            :key="student.studentId"
            class="ranking-item card"
          >
            <view class="ranking-number">{{ index + 1 }}</view>
            <view class="ranking-info">
              <view class="student-name">{{ student.name }}</view>
              <view class="student-dorm">{{ student.dormNumber }}</view>
            </view>
            <view class="ranking-points">
              <text class="points-value">{{ student.totalPoints }}</text>
              <text class="points-label">分</text>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view v-else class="empty-state">
          <text class="empty-state-text">暂无学生数据</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { statisticsApi } from '@/api'
import type { ClassStatisticsResponse, StudentStatisticsResponse } from '@/types'

// ========== 状态 ==========
const userStore = useUserStore()
const loading = ref(false)
const classStats = ref<ClassStatisticsResponse | null>(null)
const studentRankings = ref<StudentStatisticsResponse[]>([])

// ========== 计算属性 ==========
const userInfo = computed(() => userStore.userInfo)
const canViewClassStats = computed(() => userStore.canViewClassStats)

// ========== 生命周期 ==========
onMounted(() => {
  if (canViewClassStats.value) {
    loadData()
  }
})

onPullDownRefresh(async () => {
  if (canViewClassStats.value) {
    await loadData()
  }
  uni.stopPullDownRefresh()
})

// ========== 方法 ==========
/**
 * 加载数据
 */
async function loadData() {
  if (!userInfo.value) return

  loading.value = true

  try {
    // 加载班级统计
    if (userInfo.value.role === 'TEACHER' && userInfo.value.class) {
      await loadClassStats(userInfo.value.class)
    } else if (userInfo.value.role === 'ADMIN') {
      // 管理员可以选择查看哪个班级，这里简化处理
      // TODO: 实现班级选择功能
      uni.showToast({
        title: '请选择班级',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    uni.showToast({
      title: '加载失败',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

/**
 * 加载班级统计
 */
async function loadClassStats(class_: string) {
  const res = await statisticsApi.getClassStatisticsByClass(class_)

  if (res.code === 200 && res.data) {
    classStats.value = res.data
    // TODO: 加载该班级的学生排名
    // studentRankings.value = await loadStudentRankings(class_)
  }
}
</script>

<style lang="scss" scoped>
.class-page {
  min-height: 100vh;
  padding: 32rpx;
}

/* 权限不足 */
.permission-denied {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 80vh;
}

.denied-text {
  font-size: 32rpx;
  color: #888888;
}

/* 班级统计卡片 */
.class-stats-card {
  background: linear-gradient(135deg, #88C9A1 0%, #6FB087 100%);
  color: #FFFFFF;
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.stats-title {
  font-size: 40rpx;
  font-weight: 600;
}

.stats-rank {
  font-size: 28rpx;
  opacity: 0.9;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24rpx;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.stat-label {
  font-size: 24rpx;
  opacity: 0.9;
}

.stat-value {
  font-size: 48rpx;
  font-weight: 600;
}

.stat-value-negative {
  color: #FFE082;
}

/* 学生排名 */
.student-ranking-section {
  margin-top: 48rpx;
}

.section-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333333;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 24rpx;
}

.ranking-number {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background-color: #88C9A1;
  color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: 600;
}

.ranking-info {
  flex: 1;
}

.student-name {
  font-size: 32rpx;
  font-weight: 500;
  color: #333333;
  margin-bottom: 8rpx;
}

.student-dorm {
  font-size: 24rpx;
  color: #888888;
}

.ranking-points {
  display: flex;
  align-items: baseline;
  gap: 4rpx;
}

.points-value {
  font-size: 40rpx;
  font-weight: 600;
  color: #FFB347;
}

.points-label {
  font-size: 24rpx;
  color: #888888;
}
</style>
