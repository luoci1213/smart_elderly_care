<template>
  <div class="op-btns">
    <el-button
      v-for="act in actions"
      :key="act.key || act.label"
      link
      :type="act.type || 'primary'"
      :icon="act.icon"
      :disabled="resolveDisabled(act)"
      @click="act.onClick && act.onClick(row)"
    >{{ act.label }}</el-button>
  </div>
</template>

<script setup>
// 操作列图标按钮组，配置驱动，消除每个页面重复的 .op-btns 模板。
// actions: [{ key?, label, icon?, type?, disabled?, onClick(row) }]
// disabled 可为布尔值或 (row) => boolean 函数。
const props = defineProps({
  row: { type: Object, default: () => ({}) },
  actions: { type: Array, default: () => [] }
})

function resolveDisabled(act) {
  if (typeof act.disabled === 'function') return act.disabled(props.row)
  return !!act.disabled
}
</script>
