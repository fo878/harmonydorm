<template>
  <div class="students-view" v-loading="loading">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="角色">
          <el-select v-model="queryParams.role" placeholder="全部角色" clearable style="width: 120px">
            <el-option label="学生" value="STUDENT" />
            <el-option label="班主任" value="TEACHER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="queryParams.class_" placeholder="全部班级" clearable style="width: 150px">
            <el-option v-for="c in classes" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="姓名或学号"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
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
        添加学生
      </el-button>
      <el-button type="success" @click="handleBatchImport">
        <el-icon><Upload /></el-icon>
        批量导入
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" stripe border>
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="class_" label="班级" width="120" />
        <el-table-column prop="dormitory.dormNumber" label="宿舍" width="100">
          <template #default="{ row }">
            {{ row.dormitory?.dormNumber || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">
              {{ getRoleName(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button link type="primary" @click="handleViewRecords(row)">
              <el-icon><Document /></el-icon>
              记录
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="学号" prop="studentId">
          <el-input
            v-model="formData.studentId"
            placeholder="请输入学号"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="formData.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="班级" prop="class_">
          <el-select v-model="formData.class_" placeholder="请选择班级" style="width: 100%">
            <el-option v-for="c in classes" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="宿舍" prop="dormId">
          <el-select v-model="formData.dormId" placeholder="请选择宿舍" style="width: 100%">
            <el-option
              v-for="d in dormitories"
              :key="d.dormId"
              :label="`${d.dormNumber} (${d.floor}楼)`"
              :value="d.dormId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入电话（可选）" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="formData.role">
            <el-radio label="STUDENT">学生</el-radio>
            <el-radio label="TEACHER">班主任</el-radio>
            <el-radio label="ADMIN">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="isEdit" label="修改密码">
          <el-checkbox v-model="changePassword">修改密码</el-checkbox>
        </el-form-item>
        <el-form-item v-if="isEdit && changePassword" label="新密码" prop="newPassword">
          <el-input
            v-model="newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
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
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Search,
  RefreshLeft,
  Plus,
  Upload,
  Edit,
  Delete,
  Document
} from '@element-plus/icons-vue'
import { studentApi, type StudentQueryParams } from '@/api/students'
import { dormitoryApi } from '@/api/dormitories'
import type { Student, UserRole } from '@/types'

const router = useRouter()
const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const changePassword = ref(false)
const formRef = ref<FormInstance>()

const tableData = ref<Student[]>([])
const total = ref(0)
const classes = ref<string[]>([])
const dormitories = ref<any[]>([])

const queryParams = reactive<StudentQueryParams>({
  page: 0,  // Spring Data Page 从 0 开始
  size: 20,
  keyword: '',
  class_: '',
  role: ''
})

const formData = reactive<Partial<Student>>({
  studentId: '',
  name: '',
  class_: '',
  dormId: undefined,
  phone: '',
  role: 'STUDENT' as UserRole
})

const newPassword = ref('')

const dialogTitle = computed(() => (isEdit.value ? '编辑学生' : '添加学生'))

const formRules: FormRules = {
  studentId: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度应为 3-20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '账号只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  class_: [{ required: true, message: '请选择班级', trigger: 'change' }],
  dormId: [{ required: true, message: '请选择宿舍', trigger: 'change' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ]
}

const getRoleName = (role: string) => {
  const roleMap: Record<string, string> = {
    ADMIN: '管理员',
    TEACHER: '班主任',
    STUDENT: '学生'
  }
  return roleMap[role] || role
}

const getRoleType = (role: string) => {
  const typeMap: Record<string, any> = {
    ADMIN: 'danger',
    TEACHER: 'warning',
    STUDENT: 'success'
  }
  return typeMap[role] || ''
}

// 获取学生列表
const fetchStudents = async () => {
  loading.value = true
  try {
    const response = await studentApi.getStudents(queryParams)
    tableData.value = response.data.content
    total.value = response.data.totalElements
  } catch (error: any) {
    console.error('Failed to fetch students:', error)
    ElMessage.error('获取学生列表失败')
  } finally {
    loading.value = false
  }
}

// 获取班级列表
const fetchClasses = async () => {
  try {
    // 这里应该从后端获取班级列表，暂时使用固定值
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
  } catch (error) {
    console.error('Failed to fetch classes:', error)
  }
}

// 获取宿舍列表
const fetchDormitories = async () => {
  try {
    const response = await dormitoryApi.getDormitories()
    dormitories.value = response.data
  } catch (error) {
    console.error('Failed to fetch dormitories:', error)
  }
}

// 搜索
const handleSearch = () => {
  queryParams.page = 0  // Spring Data Page 从 0 开始
  fetchStudents()
}

// 重置
const handleReset = () => {
  queryParams.page = 0  // Spring Data Page 从 0 开始
  queryParams.keyword = ''
  queryParams.class_ = ''
  queryParams.role = ''
  fetchStudents()
}

// 分页变化
const handlePageChange = (page: number) => {
  queryParams.page = page - 1  // UI 是 1-based，后端是 0-based
  fetchStudents()
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  queryParams.page = 0  // 重置到第一页
  fetchStudents()
}

// 监听分页变化
watch(() => queryParams.page, () => {
  fetchStudents()
})

watch(() => queryParams.size, () => {
  queryParams.page = 0  // 重置到第一页（Spring Data Page 从 0 开始）
  fetchStudents()
})

// 添加学生
const handleAdd = () => {
  isEdit.value = false
  changePassword.value = false
  newPassword.value = ''
  Object.assign(formData, {
    studentId: '',
    name: '',
    class_: '',
    dormId: undefined,
    phone: '',
    role: 'STUDENT'
  })
  dialogVisible.value = true
}

// 编辑学生
const handleEdit = (row: Student) => {
  isEdit.value = true
  changePassword.value = false
  newPassword.value = ''
  Object.assign(formData, {
    ...row
  })
  dialogVisible.value = true
}

// 查看记录
const handleViewRecords = (row: Student) => {
  router.push({
    path: '/records',
    query: { studentId: row.studentId }
  })
}

// 删除学生
const handleDelete = async (row: Student) => {
  try {
    await ElMessageBox.confirm(`确定要删除学生 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    loading.value = true
    await studentApi.deleteStudent(row.studentId)
    ElMessage.success('删除成功')
    fetchStudents()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Failed to delete student:', error)
      ElMessage.error(error?.response?.data?.message || '删除失败')
    }
  } finally {
    loading.value = false
  }
}

// 批量导入（预留功能）
const handleBatchImport = () => {
  ElMessage.info('批量导入功能开发中...')
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (isEdit.value) {
      // 编辑模式
      if (changePassword.value) {
        await studentApi.changePassword(
          formData.studentId!,
          '',
          newPassword.value
        )
      }
      await studentApi.updateStudent(formData.studentId!, formData)
      ElMessage.success('更新成功')
    } else {
      // 新增模式
      await studentApi.createStudent(formData)
      ElMessage.success('添加成功')
    }

    dialogVisible.value = false
    fetchStudents()
  } catch (error: any) {
    console.error('Failed to submit form:', error)
    ElMessage.error(error?.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  fetchStudents()
  fetchClasses()
  fetchDormitories()
})
</script>

<style scoped>
.students-view {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 0;
}

.toolbar {
  margin-bottom: 20px;
}

.table-card {
  position: relative;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
