<script lang="ts" setup>
import { reactive } from 'vue'
</script>

<template>
  <el-container class = "common-layout">
  <router-view></router-view>
  </el-container>
</template>


<style scoped>
.common-layout {
  height: 100vh;
  width: 100vw;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  justify-content: center;
  align-items: center;
}
</style>