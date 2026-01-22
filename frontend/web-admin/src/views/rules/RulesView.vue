<template>
  <div class="rules-view" v-loading="loading">
    <!-- 类别标签 -->
    <el-radio-group v-model="activeCategory" @change="handleCategoryChange" class="category-tabs">
      <el-radio-button label="">全部</el-radio-button>
      <el-radio-button label="内务卫生">内务卫生</el-radio-button>
      <el-radio-button label="纪律">纪律</el-radio-button>
      <el-radio-button label="安全">安全</el-radio-button>
    </el-radio-group>

    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加规则
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" stripe border>
        <el-table-column prop="category" label="类别" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.category)">
              {{ row.category }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="itemName" label="扣分项" />
        <el-table-column prop="points" label="分值" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="danger">-{{ row.points }}分</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="isActive" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isActive"
              @change="handleToggleStatus(row)"
              :loading="row._toggling"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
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
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="类别" prop="category">
          <el-select v-model="formData.category" placeholder="请选择类别" style="width: 100%">
            <el-option label="内务卫生" value="内务卫生" />
            <el-option label="纪律" value="纪律" />
            <el-option label="安全" value="安全" />
          </el-select>
        </el-form-item>
        <el-form-item label="扣分项" prop="itemName">
          <el-input v-model="formData.itemName" placeholder="请输入扣分项名称" />
        </el-form-item>
        <el-form-item label="分值" prop="points">
          <el-input-number v-model="formData.points" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述（可选）"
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ruleApi } from '@/api/rules'
import type { DeductionRule, DeductionCategory } from '@/types'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()

const tableData = ref<Array<DeductionRule & { _toggling?: boolean }>>([])
const activeCategory = ref('')

const formData = reactive<Partial<DeductionRule>>({
  category: undefined as DeductionCategory | undefined,
  itemName: '',
  points: 1,
  description: ''
})

const dialogTitle = computed(() => (isEdit.value ? '编辑规则' : '添加规则'))

const formRules: FormRules = {
  category: [{ required: true, message: '请选择类别', trigger: 'change' }],
  itemName: [{ required: true, message: '请输入扣分项', trigger: 'blur' }],
  points: [{ required: true, message: '请输入分值', trigger: 'change' }]
}

const getCategoryType = (category: string) => {
  const typeMap: Record<string, any> = {
    内务卫生: 'success',
    纪律: 'warning',
    安全: 'danger'
  }
  return typeMap[category] || ''
}

// 获取规则列表
const fetchRules = async () => {
  loading.value = true
  try {
    const response = await ruleApi.getRules()
    let data = response.data

    // 按类别筛选
    if (activeCategory.value) {
      data = data.filter(r => r.category === activeCategory.value)
    }

    tableData.value = data
  } catch (error: any) {
    console.error('Failed to fetch rules:', error)
    ElMessage.error('获取规则列表失败')
  } finally {
    loading.value = false
  }
}

// 类别切换
const handleCategoryChange = () => {
  fetchRules()
}

// 添加规则
const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, {
    category: undefined,
    itemName: '',
    points: 1,
    description: ''
  })
  dialogVisible.value = true
}

// 编辑规则
const handleEdit = (row: DeductionRule) => {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 切换状态
const handleToggleStatus = async (row: DeductionRule & { _toggling?: boolean }) => {
  row._toggling = true
  try {
    await ruleApi.toggleRuleStatus(row.ruleId, row.isActive)
    ElMessage.success(row.isActive ? '已启用' : '已禁用')
    fetchRules()
  } catch (error: any) {
    console.error('Failed to toggle status:', error)
    ElMessage.error(error?.response?.data?.message || '操作失败')
    // 恢复原状态
    row.isActive = !row.isActive
  } finally {
    row._toggling = false
  }
}

// 删除规则
const handleDelete = async (row: DeductionRule) => {
  try {
    await ElMessageBox.confirm(`确定要删除规则 "${row.itemName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    loading.value = true
    await ruleApi.deleteRule(row.ruleId)
    ElMessage.success('删除成功')
    fetchRules()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Failed to delete rule:', error)
      ElMessage.error(error?.response?.data?.message || '删除失败')
    }
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (isEdit.value) {
      await ruleApi.updateRule(formData.ruleId!, formData)
      ElMessage.success('更新成功')
    } else {
      await ruleApi.createRule(formData)
      ElMessage.success('添加成功')
    }

    dialogVisible.value = false
    fetchRules()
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
  fetchRules()
})
</script>

<style scoped>
.rules-view {
  padding: 20px;
}

.category-tabs {
  margin-bottom: 20px;
}

.toolbar {
  margin-bottom: 20px;
}

.table-card {
  position: relative;
}
</style>
