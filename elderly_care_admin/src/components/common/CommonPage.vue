<template>
  <div class="common-page">
    <el-card shadow="never" class="search-card" v-if="$slots.search">
      <slot name="search" />
    </el-card>

    <el-card shadow="never" class="table-card">
      <template #header v-if="title || $slots.action">
        <div class="card-header">
          <span>{{ title }}</span>
          <div class="header-actions">
            <slot name="action" />
          </div>
        </div>
      </template>
      <slot />
    </el-card>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, default: '' }
})
</script>

<style scoped lang="scss">
.common-page {
  .search-card {
    margin-bottom: 16px;
  }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: bold;
  }
  .header-actions {
    display: flex;
    gap: 10px;
  }
}
</style>
