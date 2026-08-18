<template>
  <el-empty :description="description" :image-size="imageSize" />
</template>

<script setup>
// 表格空状态封装，统一占位文案与样式。
defineProps({
  description: { type: String, default: '暂无数据' },
  imageSize: { type: Number, default: 100 }
})
</script>
