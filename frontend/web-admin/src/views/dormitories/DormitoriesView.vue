<template>
  <div class="dormitories-view" v-loading="loading">
    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams" class="filter-form">
        <el-form-item label="楼层">
          <el-select v-model="queryParams.floor" placeholder="全部楼层" clearable style="width: 150px">
            <el-option v-for="f in floors" :key="f" :label="f + '楼'" :value="f" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleFilter">
            <el-icon><Search /></el-icon>
            筛选
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加宿舍
      </el-button>
      <el-button type="success" @click="handleBatchCreate">
        <el-icon><Upload /></el-icon>
        批量创建
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" stripe border>
        <el-table-column prop="dormNumber" label="宿舍号" width="120" />
        <el-table-column prop="floor" label="楼层" width="100">
          <template #default="{ row }">
            {{ row.floor }}楼
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="容量" width="100">
          <template #default="{ row }">
            {{ row.capacity }}人
          </template>
        </el-table-column>
        <el-table-column prop="currentStudents" label="当前人数" width="120">
          <template #default="{ row }">
            <el-tag :type="getOccupancyType(row.currentStudents, row.capacity)">
              {{ row.currentStudents || 0 }}/{{ row.capacity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="building" label="楼栋" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button link type="primary" @click="handleViewStudents(row)">
              <el-icon><User /></el-icon>
              学生
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="宿舍号" prop="dormNumber">
          <el-input v-model="formData.dormNumber" placeholder="请输入宿舍号" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="formData.floor" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="formData.capacity" :min="1" :max="12" />
        </el-form-item>
        <el-form-item label="楼栋" prop="building">
          <el-input v-model="formData.building" placeholder="请输入楼栋（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Search,
  RefreshLeft,
  Plus,
  Upload,
  Edit,
  Delete,
  User
} from '@element-plus/icons-vue'
import { dormitoryApi } from '@/api/dormitories'
import type { Dormitory } from '@/types'

const router = useRouter()
const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()

const tableData = ref<Dormitory[]>([])
const floors = ref<number[]>([])

const queryParams = reactive({
  floor: undefined as number | undefined
})

const formData = reactive<Partial<Dormitory>>({
  dormNumber: '',
  floor: 1,
  capacity: 6,
  building: ''
})

const dialogTitle = computed(() => (isEdit.value ? '编辑宿舍' : '添加宿舍'))

const formRules: FormRules = {
  dormNumber: [
    { required: true, message: '请输入宿舍号', trigger: 'blur' }
  ],
  floor: [{ required: true, message: '请输入楼层', trigger: 'change' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'change' }]
}

const getOccupancyType = (current: number, capacity: number) => {
  if (!current) return 'info'
  const ratio = current / capacity
  if (ratio >= 1) return 'danger'
  if (ratio >= 0.8) return 'warning'
  return 'success'
}

// 获取宿舍列表
const fetchDormitories = async () => {
  loading.value = true
  try {
    const response = await dormitoryApi.getDormitories()
    let data = response.data

    // 按楼层筛选
    if (queryParams.floor !== undefined && queryParams.floor !== null) {
      data = data.filter(d => d.floor === queryParams.floor)
    }

    tableData.value = data

    // 提取楼层列表
    const floorSet = new Set(response.data.map(d => d.floor))
    floors.value = Array.from(floorSet).sort((a, b) => a - b)
  } catch (error: any) {
    console.error('Failed to fetch dormitories:', error)
    ElMessage.error('获取宿舍列表失败')
  } finally {
    loading.value = false
  }
}

// 筛选
const handleFilter = () => {
  fetchDormitories()
}

// 重置
const handleReset = () => {
  queryParams.floor = undefined
  fetchDormitories()
}

// 添加宿舍
const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {
    dormNumber: '',
    floor: 1,
    capacity: 6,
    building: ''
  })
  dialogVisible.value = true
}

// 编辑宿舍
const handleEdit = (row: Dormitory) => {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 查看学生
const handleViewStudents = (row: Dormitory) => {
  router.push({
    path: '/students',
    query: { dormId: row.dormId.toString() }
  })
}

// 删除宿舍
const handleDelete = async (row: Dormitory) => {
  try {
    await ElMessageBox.confirm(`确定要删除宿舍 "${row.dormNumber}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    loading.value = true
    await dormitoryApi.deleteDormitory(row.dormId)
    ElMessage.success('删除成功')
    fetchDormitories()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Failed to delete dormitory:', error)
      ElMessage.error(error?.response?.data?.message || '删除失败')
    }
  } finally {
    loading.value = false
  }
}

// 批量创建
const handleBatchCreate = () => {
  ElMessage.info('批量创建功能开发中...')
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (isEdit.value) {
      await dormitoryApi.updateDormitory(formData.dormId!, formData)
      ElMessage.success('更新成功')
    } else {
      await dormitoryApi.createDormitory(formData)
      ElMessage.success('添加成功')
    }

    dialogVisible.value = false
    fetchDormitories()
  } catch (error: any) {
    console.error('Failed to submit form:', error)
    ElMessage.error(error?.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  fetchDormitories()
})
</script>

<style scoped>
.dormitories-view {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  margin-bottom: 0;
}

.toolbar {
  margin-bottom: 20px;
}

.table-card {
  position: relative;
}
</style>
