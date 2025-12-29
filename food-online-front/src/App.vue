<template>
    <router-view />
</template>
<script setup>
import { useRouter } from 'vue-router'
</script>
<style>
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
  width: 100%;
}
</style>
// 若需路由功能，需同步配置router/index.js