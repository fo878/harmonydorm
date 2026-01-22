<template>
  <div class="records-view" v-loading="loading">
    <el-row :gutter="20">
      <!-- 快速录入 -->
      <el-col :span="8">
        <el-card class="entry-card">
          <template #header>
            <div class="card-header">
              <span>快速录入</span>
              <el-icon color="#409EFF"><EditPen /></el-icon>
            </div>
          </template>
          <el-form
            ref="formRef"
            :model="recordForm"
            :rules="formRules"
            label-width="80px"
          >
            <el-form-item label="学生" prop="studentId">
              <el-select
                v-model="recordForm.studentId"
                filterable
                placeholder="搜索学号或姓名"
                style="width: 100%"
              >
                <el-option
                  v-for="s in students"
                  :key="s.studentId"
                  :label="`${s.name} (${s.studentId})`"
                  :value="s.studentId"
                >
                  <span>{{ s.name }}</span>
                  <span style="float: right; color: #8492a6; font-size: 13px">
                    {{ s.studentId }}
                  </span>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="扣分项" prop="ruleId">
              <el-select
                v-model="recordForm.ruleId"
                placeholder="选择扣分项"
                style="width: 100%"
                @change="handleRuleChange"
              >
                <el-option
                  v-for="r in activeRules"
                  :key="r.ruleId"
                  :label="`${r.itemName} (-${r.points}分)`"
                  :value="r.ruleId"
                >
                  <span>{{ r.itemName }}</span>
                  <el-tag size="small" style="float: right" type="danger">
                    -{{ r.points }}分
                  </el-tag>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="日期" prop="deductionDate">
              <el-date-picker
                v-model="recordForm.deductionDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            <el-form-item label="备注" prop="remarks">
              <el-input
                v-model="recordForm.remarks"
                type="textarea"
                :rows="2"
                placeholder="请简要说明情况（可选）"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                style="width: 100%"
                :loading="submitLoading"
                @click="handleAdd"
              >
                <el-icon><Plus /></el-icon>
                添加记录
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 最近记录 -->
      <el-col :span="16">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <span>最近记录</span>
              <div>
                <el-button size="small" @click="handleRefresh">
                  <el-icon><Refresh /></el-icon>
                </el-button>
                <el-button size="small" type="primary" @click="handleBatchEntry">
                  <el-icon><Upload /></el-icon>
                  批量录入
                </el-button>
              </div>
            </div>
          </template>
          <el-table :data="recentRecords" stripe border max-height="600">
            <el-table-column prop="studentId" label="学号" width="100" />
            <el-table-column prop="studentName" label="姓名" width="100" />
            <el-table-column prop="itemName" label="扣分项" />
            <el-table-column prop="points" label="分值" width="80" align="center">
              <template #default="{ row }">
                <el-tag type="danger">-{{ row.points }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="deductionDate" label="日期" width="120" />
            <el-table-column prop="remarks" label="备注" show-overflow-tooltip />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button
                  link
                  type="danger"
                  @click="handleDeleteRecord(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  EditPen,
  Plus,
  Refresh,
  Upload
} from '@element-plus/icons-vue'
import { recordApi } from '@/api/records'
import { studentApi } from '@/api/students'
import { ruleApi } from '@/api/rules'
import type { DeductionRecord, Student, DeductionRule } from '@/types'
import { useRoute } from 'vue-router'
import dayjs from 'dayjs'

const route = useRoute()
const loading = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const students = ref<Student[]>([])
const activeRules = ref<DeductionRule[]>([])
const recentRecords = ref<any[]>([])

const recordForm = reactive<Partial<DeductionRecord>>({
  studentId: '',
  ruleId: undefined,
  deductionDate: dayjs().format('YYYY-MM-DD'),
  remarks: ''
})

const formRules: FormRules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  ruleId: [{ required: true, message: '请选择扣分项', trigger: 'change' }],
  deductionDate: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

// 获取学生列表
const fetchStudents = async () => {
  try {
    const response = await studentApi.getStudents({ page: 1, size: 1000 })
    students.value = response.data.records
  } catch (error) {
    console.error('Failed to fetch students:', error)
  }
}

// 获取启用的规则
const fetchRules = async () => {
  try {
    const response = await ruleApi.getActiveRules()
    activeRules.value = response.data
  } catch (error) {
    console.error('Failed to fetch rules:', error)
  }
}

// 获取最近记录
const fetchRecentRecords = async () => {
  loading.value = true
  try {
    const today = dayjs().format('YYYY-MM-DD')
    const response = await recordApi.getRecordsByDate(today)

    recentRecords.value = response.data.map((record: DeductionRecord) => ({
      recordId: record.recordId,
      studentId: record.studentId,
      studentName: record.student?.name || '',
      itemName: record.rule?.itemName || '',
      points: record.points,
      deductionDate: record.deductionDate,
      remarks: record.remarks || ''
    }))
  } catch (error: any) {
    console.error('Failed to fetch recent records:', error)
    ElMessage.error('获取记录失败')
  } finally {
    loading.value = false
  }
}

// 规则变化
const handleRuleChange = (ruleId: number) => {
  // 可以根据规则自动填充备注
  const rule = activeRules.value.find(r => r.ruleId === ruleId)
  if (rule?.description) {
    recordForm.remarks = rule.description
  }
}

// 添加记录
const handleAdd = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitLoading.value = true

    await recordApi.createRecord(recordForm)
    ElMessage.success('添加成功')

    // 重置表单
    recordForm.studentId = ''
    recordForm.ruleId = undefined
    recordForm.remarks = ''
    recordForm.deductionDate = dayjs().format('YYYY-MM-DD')

    // 刷新列表
    fetchRecentRecords()
  } catch (error: any) {
    console.error('Failed to add record:', error)
    ElMessage.error(error?.response?.data?.message || '添加失败')
  } finally {
    submitLoading.value = false
  }
}

// 刷新
const handleRefresh = () => {
  fetchRecentRecords()
}

// 批量录入
const handleBatchEntry = () => {
  ElMessage.info('批量录入功能开发中...')
}

// 删除记录
const handleDeleteRecord = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    loading.value = true
    await recordApi.deleteRecord(row.recordId)
    ElMessage.success('删除成功')
    fetchRecentRecords()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Failed to delete record:', error)
      ElMessage.error(error?.response?.data?.message || '删除失败')
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  // 检查是否从学生管理页面跳转过来
  const studentId = route.query.studentId as string
  if (studentId) {
    recordForm.studentId = studentId
  }

  fetchStudents()
  fetchRules()
  fetchRecentRecords()
})
</script>

<style scoped>
.records-view {
  padding: 20px;
}

.entry-card {
  position: sticky;
  top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.list-card {
  height: 100%;
}
</style>
