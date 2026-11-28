<template>
  <el-select
    :model-value="modelValue"
    clearable
    filterable
    :disabled="disabled"
    :loading="loading"
    :placeholder="placeholder"
    style="width: 100%"
    @update:model-value="emit('update:modelValue', $event)"
    @change="emit('change', $event)"
  >
    <el-option
      v-for="item in options"
      :key="item.id"
      :label="appLabel(item)"
      :value="item.id"
    />
  </el-select>
</template>

<script setup>
import { ref, watch } from 'vue'
import { appLabel, fetchAppOptions } from '../utils/options'

const props = defineProps({
  modelValue: { type: [String, Number], default: undefined },
  tenantId: { type: [String, Number], default: undefined },
  placeholder: { type: String, default: '请选择应用' },
  disabled: { type: Boolean, default: false },
  /** 可选：只加载指定状态的应用，如 1=启用 */
  status: { type: [String, Number], default: undefined }
})
const emit = defineEmits(['update:modelValue', 'change'])

const options = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    options.value = await fetchAppOptions(props.tenantId, props.status)
  } finally {
    loading.value = false
  }
}

watch(
  () => [props.tenantId, props.status],
  () => {
    options.value = []
    load()
  }
)

load()
</script>
