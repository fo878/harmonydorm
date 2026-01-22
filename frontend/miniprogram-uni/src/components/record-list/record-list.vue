<template>
  <view class="record-list">
    <!-- 记录列表 -->
    <view v-if="records.length > 0" class="list">
      <view
        v-for="record in records"
        :key="record.recordId"
        class="record-item card"
        @tap="$emit('tap', record)"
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
        <view class="record-footer">
          <text class="record-date">{{ formatDateTime(record.deductionDate) }}</text>
          <text
            v-if="record.rule"
            class="record-category tag"
            :class="getCategoryClass(record.rule.category)"
          >
            {{ record.rule.category }}
          </text>
        </view>
        <view v-if="record.remarks" class="record-remarks">
          {{ record.remarks }}
        </view>
      </view>
    </view>

    <!-- 空状态 -->
    <view v-else-if="showEmpty" class="empty-state">
      <text class="empty-state-text">暂无扣分记录，继续保持好习惯！</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { formatDateTime } from '@/utils/format'
import type { DeductionRecord } from '@/types'

interface Props {
  records: DeductionRecord[]
  showEmpty?: boolean
}

withDefaults(defineProps<Props>(), {
  showEmpty: true
})

defineEmits<{
  tap: [record: DeductionRecord]
}>()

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

/**
 * 获取分类样式类
 */
function getCategoryClass(category: string): string {
  const classMap: Record<string, string> = {
    '内务卫生': 'tag-hygiene',
    '纪律': 'tag-discipline',
    '安全': 'tag-safety'
  }
  return classMap[category] || 'tag-hygiene'
}
</script>

<style lang="scss" scoped>
.record-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.record-item {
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
  flex-shrink: 0;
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
  margin-bottom: 12rpx;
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

.record-remarks {
  font-size: 26rpx;
  color: #888888;
  line-height: 1.6;
  padding-left: 28rpx;
  margin-top: 8rpx;
}
</style>
