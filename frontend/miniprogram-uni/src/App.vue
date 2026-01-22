<script setup lang="ts">
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { createPinia } from 'pinia'
import { useUserStore } from '@/stores/user'

// 初始化 Pinia
const pinia = createPinia()

onLaunch(() => {
  console.log('App Launch')

  // 初始化用户 store
  const userStore = useUserStore()
  userStore.loadFromStorage()

  // 检查登录状态
  if (!userStore.isLoggedIn) {
    console.log('User not logged in')
    // TODO: 跳转到登录页
  }
})

onShow(() => {
  console.log('App Show')
})

onHide(() => {
  console.log('App Hide')
})
</script>

<style lang="scss">
/* 引入全局样式 */
@import '@/styles/global.scss';
</style>
