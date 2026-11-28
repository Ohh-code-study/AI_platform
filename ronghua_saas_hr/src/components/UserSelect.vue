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
      :label="userLabel(item)"
      :value="item.id"
    />
  </el-select>
</template>

<script setup>
import { ref, watch } from 'vue'
import { fetchUserOptions, userLabel } from '../utils/options'

const props = defineProps({
  modelValue: { type: [String, Number], default: undefined },
  tenantId: { type: [String, Number], default: undefined },
  placeholder: { type: String, default: '请选择用户' },
  disabled: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'change'])

const options = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    options.value = await fetchUserOptions(props.tenantId)
  } finally {
    loading.value = false
  }
}

watch(
  () => props.tenantId,
  () => {
    options.value = []
    load()
  }
)

load()
</script>
