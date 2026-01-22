<template>
  <div class="dashboard" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalStudents }}</div>
              <div class="stat-label">总学生数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon><House /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalDormitories }}</div>
              <div class="stat-label">总宿舍数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalRecords }}</div>
              <div class="stat-label">总扣分次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalPoints }}</div>
              <div class="stat-label">总扣分数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>今日扣分统计</span>
              <el-button type="primary" link @click="fetchData">
                <el-icon><Refresh /></el-icon>
              </el-button>
            </div>
          </template>
          <div v-if="todayStats.totalCount > 0">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="扣分次数">
                {{ todayStats.totalCount }}
              </el-descriptions-item>
              <el-descriptions-item label="扣分总数">
                {{ todayStats.totalPoints }}
              </el-descriptions-item>
            </el-descriptions>
            <div style="margin-top: 20px">
              <h4>扣分项排名</h4>
              <el-table :data="todayStats.topItems" style="width: 100%">
                <el-table-column prop="itemName" label="扣分项" />
                <el-table-column prop="count" label="次数" width="100" />
              </el-table>
            </div>
          </div>
          <el-empty v-else description="今日暂无扣分记录" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>欢迎回来</span>
          </template>
          <div class="welcome-content">
            <h3>{{ userStore.userInfo?.name }}</h3>
            <p>角色：{{ getRoleName(userStore.userInfo?.role) }}</p>
            <p v-if="userStore.userInfo?.class">班级：{{ userStore.userInfo?.class }}</p>
            <p>今日日期：{{ currentDate }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>最近扣分记录</span>
          </template>
          <el-table :data="recentRecords" stripe>
            <el-table-column prop="studentId" label="学号" width="120" />
            <el-table-column prop="studentName" label="姓名" width="100" />
            <el-table-column prop="itemName" label="扣分项" />
            <el-table-column prop="points" label="分值" width="80" />
            <el-table-column prop="deductionDate" label="日期" width="120" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { User, House, Document, DataAnalysis, Refresh } from '@element-plus/icons-vue'
import { statisticsApi } from '@/api/statistics'
import { recordApi } from '@/api/records'
import type { OverallStatisticsResponse, TodayStatisticsResponse, DeductionRecord } from '@/types'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)

const stats = ref<OverallStatisticsResponse>({
  totalStudents: 0,
  totalDormitories: 0,
  totalRecords: 0,
  totalPoints: 0,
  avgPointsPerStudent: 0
})

const todayStats = ref<TodayStatisticsResponse>({
  date: '',
  totalCount: 0,
  totalPoints: 0,
  topItems: []
})

const recentRecords = ref<any[]>([])

const currentDate = computed(() => dayjs().format('YYYY-MM-DD'))

const getRoleName = (role?: string) => {
  const roleMap: Record<string, string> = {
    ADMIN: '管理员',
    TEACHER: '班主任',
    STUDENT: '学生'
  }
  return roleMap[role || ''] || role || ''
}

const fetchData = async () => {
  loading.value = true
  try {
    // 获取总体统计
    const overallRes = await statisticsApi.getOverall()
    stats.value = overallRes.data

    // 获取今日统计
    const todayRes = await statisticsApi.getToday()
    todayStats.value = todayRes.data

    // 获取最近的扣分记录
    const today = dayjs().format('YYYY-MM-DD')
    const recordsRes = await recordApi.getRecordsByDate(today)
    recentRecords.value = recordsRes.data.map((record: DeductionRecord) => ({
      studentId: record.studentId,
      studentName: record.student?.name || '',
      itemName: record.rule?.itemName || '',
      points: record.points,
      deductionDate: record.deductionDate
    }))
  } catch (error: any) {
    console.error('Failed to fetch dashboard data:', error)
    // 使用默认值，不显示错误提示
    ElMessage.warning('无法获取统计数据，使用模拟数据')
    stats.value = {
      totalStudents: 0,
      totalDormitories: 0,
      totalRecords: 0,
      totalPoints: 0,
      avgPointsPerStudent: 0
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.welcome-content {
  padding: 20px 0;
}

.welcome-content h3 {
  margin: 0 0 15px 0;
  font-size: 24px;
  color: #333;
}

.welcome-content p {
  margin: 8px 0;
  color: #666;
}
</style>
