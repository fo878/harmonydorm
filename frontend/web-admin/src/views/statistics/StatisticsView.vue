<template>
  <div class="statistics-view" v-loading="loading">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- 班级统计 -->
      <el-tab-pane label="班级统计" name="class">
        <el-card class="stats-card">
          <template #header>
            <div class="card-header">
              <span>班级统计</span>
              <div>
                <el-radio-group v-model="classOrderBy" size="small" @change="fetchClassStats">
                  <el-radio-button label="totalPoints">按总扣分</el-radio-button>
                  <el-radio-button label="avgPoints">按平均扣分</el-radio-button>
                </el-radio-group>
                <el-button size="small" type="primary" @click="handleExportClass">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
              </div>
            </div>
          </template>
          <el-table :data="classStats" stripe border>
            <el-table-column prop="class" label="班级" width="120" />
            <el-table-column prop="studentCount" label="人数" width="100" align="center" />
            <el-table-column prop="totalPoints" label="总扣分" width="120" align="center">
              <template #default="{ row }">
                <el-tag type="danger">{{ row.totalPoints }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="avgPoints" label="人均扣分" width="120" align="center">
              <template #default="{ row }">
                <el-tag type="warning">{{ row.avgPoints.toFixed(2) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="rank" label="排名" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.rank <= 3" type="success">第{{ row.rank }}名</el-tag>
                <span v-else>第{{ row.rank }}名</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 宿舍统计 -->
      <el-tab-pane label="宿舍统计" name="dorm">
        <el-card class="stats-card">
          <template #header>
            <div class="card-header">
              <span>宿舍统计</span>
              <div>
                <el-select
                  v-model="selectedFloor"
                  placeholder="全部楼层"
                  size="small"
                  style="width: 120px"
                  @change="fetchDormStats"
                >
                  <el-option label="全部楼层" :value="null" />
                  <el-option v-for="f in floors" :key="f" :label="f + '楼'" :value="f" />
                </el-select>
                <el-button size="small" type="primary" @click="handleExportDorm">
                  <el-icon><Download /></el-icon>
                  导出
                </el-button>
              </div>
            </div>
          </template>
          <el-table :data="dormStats" stripe border>
            <el-table-column prop="dormNumber" label="宿舍号" width="120" />
            <el-table-column prop="floor" label="楼层" width="80" align="center">
              <template #default="{ row }">
                {{ row.floor }}楼
              </template>
            </el-table-column>
            <el-table-column prop="currentStudents" label="人数" width="80" align="center" />
            <el-table-column prop="capacity" label="容量" width="80" align="center" />
            <el-table-column prop="totalPoints" label="总扣分" width="100" align="center">
              <template #default="{ row }">
                <el-tag type="danger">{{ row.totalPoints }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="avgPoints" label="人均扣分" width="120" align="center">
              <template #default="{ row }">
                <el-tag type="warning">{{ row.avgPoints?.toFixed(2) || '0.00' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="rank" label="排名" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.rank && row.rank <= 3" type="success">第{{ row.rank }}名</el-tag>
                <span v-else>第{{ row.rank || '-' }}名</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 学生排名 -->
      <el-tab-pane label="学生排名" name="student">
        <el-card class="stats-card">
          <template #header>
            <div class="card-header">
              <span>学生排名</span>
              <el-select
                v-model="selectedClass"
                placeholder="全部班级"
                size="small"
                style="width: 150px"
                @change="fetchStudentRanking"
              >
                <el-option label="全部班级" value="" />
                <el-option v-for="c in classes" :key="c" :label="c" :value="c" />
              </el-select>
            </div>
          </template>
          <el-table :data="studentRanking" stripe border>
            <el-table-column prop="rank" label="排名" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.rank <= 3" type="success">{{ row.rank }}</el-tag>
                <span v-else>{{ row.rank }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="studentId" label="学号" width="120" />
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="class" label="班级" width="120" />
            <el-table-column prop="dormNumber" label="宿舍" width="100" />
            <el-table-column prop="totalPoints" label="总扣分" width="100" align="center">
              <template #default="{ row }">
                <el-tag type="danger">{{ row.totalPoints }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="recordCount" label="记录数" width="80" align="center" />
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 趋势分析 -->
      <el-tab-pane label="趋势分析" name="trend">
        <el-card class="stats-card">
          <template #header>
            <div class="card-header">
              <span>趋势分析</span>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                size="small"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                @change="fetchTrendData"
              />
            </div>
          </template>
          <div ref="chartRef" style="height: 400px"></div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { statisticsApi } from '@/api/statistics'
import type { ClassStatisticsResponse, DormitoryStatisticsResponse, StudentStatisticsResponse, TrendDataResponse } from '@/types'
import * as echarts from 'echarts/core'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { BarChart, LineChart } from 'echarts/charts'
import { CanvasRenderer } from 'echarts/renderers'
import dayjs from 'dayjs'

echarts.use([GridComponent, TooltipComponent, LegendComponent, BarChart, LineChart, CanvasRenderer])

const loading = ref(false)
const activeTab = ref('class')
const chartRef = ref<HTMLElement>()
const chart = ref<echarts.ECharts>()

// 班级统计
const classStats = ref<ClassStatisticsResponse[]>([])
const classOrderBy = ref<'totalPoints' | 'avgPoints'>('totalPoints')

// 宿舍统计
const dormStats = ref<DormitoryStatisticsResponse[]>([])
const selectedFloor = ref<number | null>(null)
const floors = ref<number[]>([])

// 学生排名
const studentRanking = ref<StudentStatisticsResponse[]>([])
const selectedClass = ref('')
const classes = ref<string[]>([])

// 趋势分析
const dateRange = ref<[string, string]>([
  dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])

// 获取班级统计
const fetchClassStats = async () => {
  loading.value = true
  try {
    const response = await statisticsApi.getClassStatistics(classOrderBy.value)
    classStats.value = response.data
  } catch (error: any) {
    console.error('Failed to fetch class stats:', error)
    ElMessage.error('获取班级统计失败')
  } finally {
    loading.value = false
  }
}

// 获取宿舍统计
const fetchDormStats = async () => {
  loading.value = true
  try {
    const response = await statisticsApi.getDormitoryStatistics()
    let data = response.data

    // 按楼层筛选
    if (selectedFloor.value !== null) {
      data = data.filter(d => d.floor === selectedFloor.value)
    }

    dormStats.value = data

    // 提取楼层列表
    const floorSet = new Set(response.data.map(d => d.floor))
    floors.value = Array.from(floorSet).sort((a, b) => a - b)
  } catch (error: any) {
    console.error('Failed to fetch dorm stats:', error)
    ElMessage.error('获取宿舍统计失败')
  } finally {
    loading.value = false
  }
}

// 获取学生排名
const fetchStudentRanking = async () => {
  loading.value = true
  try {
    // 这里应该调用获取学生排名的API，暂时使用班级统计
    // 实际应该有专门的学生排名API
    ElMessage.info('学生排名功能开发中...')
  } catch (error: any) {
    console.error('Failed to fetch student ranking:', error)
    ElMessage.error('获取学生排名失败')
  } finally {
    loading.value = false
  }
}

// 获取趋势数据
const fetchTrendData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) return

  loading.value = true
  try {
    const [startDate, endDate] = dateRange.value
    const response = await statisticsApi.getTrend(startDate, endDate)
    renderTrendChart(response.data)
  } catch (error: any) {
    console.error('Failed to fetch trend data:', error)
    ElMessage.error('获取趋势数据失败')
  } finally {
    loading.value = false
  }
}

// 渲染趋势图表
const renderTrendChart = (data: TrendDataResponse[]) => {
  if (!chartRef.value) return

  if (!chart.value) {
    chart.value = echarts.init(chartRef.value)
  }

  const dates = data.map(d => d.date)
  const counts = data.map(d => d.totalCount)
  const points = data.map(d => d.totalPoints)

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['扣分次数', '扣分总数']
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: [
      {
        type: 'value',
        name: '次数',
        position: 'left'
      },
      {
        type: 'value',
        name: '分数',
        position: 'right'
      }
    ],
    series: [
      {
        name: '扣分次数',
        type: 'bar',
        data: counts,
        itemStyle: {
          color: '#409EFF'
        }
      },
      {
        name: '扣分总数',
        type: 'line',
        yAxisIndex: 1,
        data: points,
        itemStyle: {
          color: '#F56C6C'
        }
      }
    ]
  }

  chart.value.setOption(option)
}

// 导出班级统计
const handleExportClass = () => {
  ElMessage.info('导出功能开发中...')
}

// 导出宿舍统计
const handleExportDorm = () => {
  ElMessage.info('导出功能开发中...')
}

// 标签切换
const handleTabChange = (tabName: string) => {
  if (tabName === 'trend' && chartRef.value) {
    nextTick(() => {
      fetchTrendData()
    })
  }
}

onMounted(() => {
  // 获取班级列表
  classes.value = [
    '高一1班',
    '高一2班',
    '高一3班',
    '高二1班',
    '高二2班',
    '高二3班',
    '高三1班',
    '高三2班',
    '高三3班'
  ]

  fetchClassStats()
  fetchDormStats()
})
</script>

<style scoped>
.statistics-view {
  padding: 20px;
}

.stats-card {
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header > div {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>
