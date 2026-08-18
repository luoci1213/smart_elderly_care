<template>
  <span :class="type === 'money' ? 'money-text' : 'amount-text'">{{ display }}</span>
</template>

<script setup>
// 金额文本组件：统一千分位/两位小数格式化与配色（红=支出/金额，蓝=收入/费用）。
import { computed } from 'vue'

const props = defineProps({
  value: { type: [Number, String], default: 0 },
  // amount: 红色醒目（默认）；money: 蓝色。
  type: { type: String, default: 'amount' },
  prefix: { type: String, default: '' }
})

const display = computed(() => props.prefix + Number(props.value || 0).toFixed(2))
</script>
