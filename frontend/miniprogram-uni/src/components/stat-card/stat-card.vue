<template>
  <view class="stat-card" :style="{ backgroundColor: bgColor || '#FFFFFF' }">
    <view class="stat-label">{{ label }}</view>
    <view class="stat-value" :style="{ color: color || '#333333' }">
      {{ value }}
    </view>
    <view v-if="unit" class="stat-unit">{{ unit }}</view>
  </view>
</template>

<script setup lang="ts">
interface Props {
  label: string
  value: string | number
  unit?: string
  color?: string
  bgColor?: string
}

withDefaults(defineProps<Props>(), {
  unit: '',
  color: '#333333',
  bgColor: '#FFFFFF'
})
</script>

<style lang="scss" scoped>
.stat-card {
  border-radius: 24rpx;
  padding: 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.stat-label {
  font-size: 28rpx;
  color: #888888;
}

.stat-value {
  font-size: 56rpx;
  font-weight: 600;
}

.stat-unit {
  font-size: 24rpx;
  color: #AAAAAA;
}
</style>
