<template>
  <div class="page-toolbar">
    <div class="toolbar-left">
      <span v-if="title" class="toolbar-title">{{ title }}</span>
      <slot name="left" />
    </div>
    <div class="toolbar-right">
      <slot name="right" />
    </div>
  </div>
</template>

<script setup>
// 搜索 + 操作工具栏外壳，统一卡片化外观；左插槽放查询条件，右插槽放操作按钮。
defineProps({
  title: { type: String, default: '' }
})
</script>
