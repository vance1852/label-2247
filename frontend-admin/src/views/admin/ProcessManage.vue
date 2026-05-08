<template>
  <div class="process-manage-page">
    <div class="page-header">
      <h1 class="page-title">办理管理</h1>
      <p class="page-desc">查看和管理所有用户的办理记录</p>
    </div>

    <a-card class="filter-card">
      <a-form layout="inline" :model="filterForm">
        <a-form-item label="关键词">
          <a-input 
            v-model:value="filterForm.keyword" 
            placeholder="指南标题" 
            style="width: 200px"
            @pressEnter="handleSearch"
          />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="filterForm.status" placeholder="全部状态" style="width: 150px" allow-clear>
            <a-select-option value="processing">进行中</a-select-option>
            <a-select-option value="completed">已完成</a-select-option>
            <a-select-option value="abandoned">已放弃</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="handleSearch">
            <template #icon><SearchOutlined /></template>
            搜索
          </a-button>
          <a-button style="margin-left: 8px" @click="handleReset">
            <template #icon><ReloadOutlined /></template>
            重置
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <a-card class="table-card">
      <a-table 
        :columns="columns" 
        :data-source="processList" 
        :loading="loading"
        :pagination="pagination"
        @change="handleTableChange"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ getStatusText(record.status) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'progress'">
            <div class="progress-cell">
              <a-progress 
                :percent="record.progress" 
                :show-info="false"
                :stroke-color="getProgressColor(record.status)"
                style="width: 100px; margin-right: 8px"
              />
              <span>{{ record.progress }}%</span>
            </div>
          </template>
          <template v-else-if="column.key === 'steps'">
            {{ record.completedSteps }} / {{ record.totalSteps }}
          </template>
          <template v-else-if="column.key === 'action'">
            <a-button type="link" @click="viewDetail(record)">
              查看详情
            </a-button>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { getAllProcessList } from '@/api/process'

const router = useRouter()

const loading = ref(false)
const processList = ref([])

const filterForm = reactive({
  keyword: '',
  status: null
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '用户ID', dataIndex: 'userId', key: 'userId', width: 80 },
  { title: '指南标题', dataIndex: 'guideTitle', key: 'guideTitle' },
  { title: '进度', key: 'progress', width: 180 },
  { title: '步骤', key: 'steps', width: 100 },
  { title: '状态', key: 'status', width: 100 },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 180 },
  { title: '操作', key: 'action', width: 100 }
]

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getAllProcessList({
      keyword: filterForm.keyword,
      status: filterForm.status,
      page: pagination.current,
      size: pagination.pageSize
    })
    processList.value = data.records || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('获取办理列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  filterForm.keyword = ''
  filterForm.status = null
  pagination.current = 1
  fetchData()
}

const handleTableChange = (paginationInfo) => {
  pagination.current = paginationInfo.current
  pagination.pageSize = paginationInfo.pageSize
  fetchData()
}

const viewDetail = (record) => {
  router.push(`/gov/process/${record.id}`)
}

const getStatusText = (status) => {
  const map = {
    'processing': '进行中',
    'completed': '已完成',
    'abandoned': '已放弃'
  }
  return map[status] || '未知'
}

const getStatusColor = (status) => {
  const map = {
    'processing': 'blue',
    'completed': 'green',
    'abandoned': 'red'
  }
  return map[status] || 'default'
}

const getProgressColor = (status) => {
  if (status === 'completed') return '#52c41a'
  if (status === 'abandoned') return '#ff4d4f'
  return '#6366f1'
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.process-manage-page {
  .page-header {
    margin-bottom: $spacing-md;
    
    .page-title {
      font-size: $font-size-xl;
      font-weight: 600;
      color: $text-color-primary;
      margin: 0 0 $spacing-xs;
    }
    
    .page-desc {
      font-size: $font-size-sm;
      color: $text-color-secondary;
      margin: 0;
    }
  }

  .filter-card,
  .table-card {
    margin-bottom: $spacing-md;
  }

  .progress-cell {
    display: flex;
    align-items: center;
  }
}
</style>
