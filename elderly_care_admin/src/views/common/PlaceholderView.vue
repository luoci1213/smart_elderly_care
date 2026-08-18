<template>
  <CommonPage :title="route.meta.title">
    <el-empty :description="`【${route.meta.title}】功能开发中，敬请期待`">
      <el-tag type="info">{{ route.meta.group || route.meta.title }}</el-tag>
    </el-empty>
  </CommonPage>
</template>

<script setup>
import { useRoute } from 'vue-router'
import CommonPage from '@/components/common/CommonPage.vue'

const route = useRoute()
</script>
