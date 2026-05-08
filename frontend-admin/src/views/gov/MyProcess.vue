<template>
  <div class="my-process-page">
    <div class="page-header">
      <h1 class="page-title">我的办理</h1>
      <p class="page-desc">查看您的所有办理实例及进度</p>
    </div>

    <div class="card">
      <div class="card-toolbar">
        <a-space>
          <a-select v-model:value="filterStatus" style="width: 120px" placeholder="状态筛选" @change="fetchData">
            <a-select-option value="">全部</a-select-option>
            <a-select-option value="processing">办理中</a-select-option>
            <a-select-option value="completed">已完成</a-select-option>
            <a-select-option value="abandoned">已放弃</a-select-option>
          </a-select>
        </a-space>
      </div>

      <a-table 
        :columns="columns" 
        :data-source="processList" 
        :loading="loading" 
        row-key="id"
        :pagination="pagination"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">{{ getStatusText(record.status) }}</a-tag>
          </template>
          <template v-if="column.key === 'progress'">
            <a-progress 
              :percent="calcProgress(record)" 
              :size="'small'"
              :status="record.status === 'completed' ? 'success' : record.status === 'abandoned' ? 'exception' : 'active'"
            />
          </template>
          <template v-if="column.key === 'action'">
            <a @click="viewDetail(record)">查看详情</a>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyInstances } from '@/api/processInstance'

const router = useRouter()

const loading = ref(false)
const filterStatus = ref('')
const processList = ref([])
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '办事指南', dataIndex: 'guideTitle', key: 'guideTitle' },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '进度', key: 'progress', width: 200 },
  { title: '发起时间', dataIndex: 'createTime', key: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 100 }
]

const getStatusColor = (status) => {
  const map = { processing: 'blue', completed: 'green', abandoned: 'default' }
  return map[status] || 'default'
}

const getStatusText = (status) => {
  const map = { processing: '办理中', completed: '已完成', abandoned: '已放弃' }
  return map[status] || '未知'
}

const calcProgress = (record) => {
  try {
    const steps = JSON.parse(record.steps || '[]')
    if (steps.length === 0) return 0
    const checked = (record.checkedSteps || '').split(',').filter(s => s.trim()).length
    return Math.round((checked / steps.length) * 100)
  } catch {
    return 0
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getMyInstances({
      status: filterStatus.value || undefined,
      page: pagination.value.current,
      size: pagination.value.pageSize
    })
    processList.value = data.records || []
    pagination.value.total = data.total
  } catch (error) {
    console.error('获取办理列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleTableChange = (pag) => {
  pagination.value.current = pag.current
  pagination.value.pageSize = pag.pageSize
  fetchData()
}

const viewDetail = (record) => {
  router.push(`/gov/process-detail/${record.id}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.my-process-page {
  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }
  .card-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-lg;
  }
}
</style>
