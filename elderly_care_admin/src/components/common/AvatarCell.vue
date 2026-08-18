<template>
  <div class="avatar-cell">
    <el-avatar :size="size" :src="resolvedSrc">{{ name ? name.charAt(0) : '' }}</el-avatar>
    <span v-if="!hideName" class="avatar-name">{{ name }}</span>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  name: { type: String, default: '' },
  // 头像地址（两种写法兼容：:src 或 :avatar 均可）
  src: { type: String, default: '' },
  avatar: { type: String, default: '' },
  size: { type: Number, default: 30 },
  hideName: { type: Boolean, default: false }
})

// avatar 优先（后端接口返回字段名），其次 src（getAvatar 工具函数等场景）
const resolvedSrc = computed(() => props.avatar || props.src || undefined)
</script>
