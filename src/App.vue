<script setup>
import { RouterLink, RouterView } from 'vue-router'
import ShowPage from './views/ShowPage/ShowView.vue'
</script>
<template>
    <ShowPage/>
</template>

<style scoped>
    html, body, #app {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
}

/* 消除所有默认间距 */
* {
  box-sizing: border-box;
}
</style>
