<template>
  <div class="crm-page">
    <section class="page-card">
      <el-form :model="queryForm" inline class="query-form" @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="queryForm.keyword" clearable placeholder="订单号 / 客户" style="width: 220px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" clearable placeholder="全部状态" style="width: 150px">
            <el-option v-for="item in STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="page-card">
      <div class="table-toolbar">
        <div class="table-title">销售订单<small>合同生效自动生成，订单行保留产品快照</small></div>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" border>
        <el-table-column prop="orderNo" label="订单号" width="190" show-overflow-tooltip />
        <el-table-column prop="customerName" label="客户" min-width="180" show-overflow-tooltip />
        <el-table-column prop="orderDate" label="下单日期" width="120" />
        <el-table-column prop="totalAmount" label="订单金额" width="120" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="optionTagType(STATUS_OPTIONS, row.status)">{{ optionLabel(STATUS_OPTIONS, row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="负责人" width="110" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openLines(row)">订单行</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </section>
  </div>

  <el-dialog v-model="linesVisible" title="订单行（产品快照）" width="900px">
    <el-table :data="lines" border>
      <el-table-column prop="productCode" label="产品编码" width="130" />
      <el-table-column prop="productName" label="产品名称" min-width="180" />
      <el-table-column prop="quantity" label="数量" width="90" />
      <el-table-column prop="unitPrice" label="单价" width="110" />
      <el-table-column prop="amount" label="金额" width="110" />
      <el-table-column prop="receivedAmount" label="已收" width="110" />
      <el-table-column prop="remainingAmount" label="剩余应收" width="120" />
    </el-table>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import { getOrderLines, getOrderPage } from '../../../api/order'

const STATUS_OPTIONS = [
  { value: 'CREATED', label: '已创建', type: 'info' },
  { value: 'PARTIAL_PAID', label: '部分回款', type: 'warning' },
  { value: 'PAID', label: '已回款', type: 'success' },
  { value: 'DELIVERED', label: '已交付', type: 'primary' },
  { value: 'CLOSED', label: '已关闭', type: 'info' }
]
function optionLabel(options, value) { return options.find((i) => i.value === value)?.label || value || '-' }
function optionTagType(options, value) { return options.find((i) => i.value === value)?.type || 'info' }

const loading = ref(false)
const rows = ref([])
const lines = ref([])
const linesVisible = ref(false)
const queryForm = reactive({ keyword: '', status: undefined })
const pagination = reactive({ current: 1, size: 10, total: 0 })

async function loadData() {
  loading.value = true
  try {
    const result = await getOrderPage({
      pageNum: pagination.current, pageSize: pagination.size,
      keyword: queryForm.keyword || undefined, status: queryForm.status
    })
    rows.value = result?.list || []
    pagination.total = result?.total || 0
  } finally { loading.value = false }
}
function handleSearch() { pagination.current = 1; loadData() }
function handleReset() { queryForm.keyword = ''; queryForm.status = undefined; pagination.current = 1; loadData() }
async function openLines(row) {
  lines.value = (await getOrderLines(row.id)) || []
  linesVisible.value = true
}
onMounted(loadData)
</script>

<style scoped>
.crm-page { display: flex; flex-direction: column; gap: 16px; }
</style>
