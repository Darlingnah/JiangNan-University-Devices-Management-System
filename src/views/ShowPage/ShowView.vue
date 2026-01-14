<script lang="ts" setup>

</script>

<template>
  <!-- 去掉 el-container 的类名限制 -->
  <div class="app-wrapper">
    <!-- router-view 会在这里渲染你的设备管理页面 -->
    <router-view>

    </router-view>
  </div>
</template>

<style scoped>
.app-wrapper 
{
  min-height: 100vh;
  width: 100%;
  background-color: #f8f9fa; 
  display: block; 
  margin: 0;
  padding: 0;
}
</style>