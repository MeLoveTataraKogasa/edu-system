<template>
  <!-- 路由挂载出口，所有页面渲染在这里 -->
  <router-view />
</template>

<script setup>
// 无需额外逻辑，仅作为根容器
</script>

<style>
/* 全局通用样式，非scoped，全局生效 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
html, body, #app {
  width: 100%;
  height: 100%;
}
</style>