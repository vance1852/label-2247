<template>
  <div class="my-process-page">
    <div class="page-header">
      <h1 class="page-title">我的办理</h1>
      <p class="page-desc">查看和管理您的所有办理记录</p>
    </div>

    <a-card class="filter-card">
      <a-form layout="inline" :model="filterForm">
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
            筛选
          </a-button>
          <a-button style="margin-left: 8px" @click="handleReset">
            <template #icon><ReloadOutlined /></template>
            重置
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <a-card class="list-card" :loading="loading">
      <template v-if="processList.length > 0">
        <div class="process-list">
          <div 
            v-for="item in processList" 
            :key="item.id" 
            class="process-item"
            @click="viewDetail(item)"
          >
            <div class="process-header">
              <div class="process-title">{{ item.guideTitle }}</div>
              <a-tag :color="getStatusColor(item.status)">
                {{ getStatusText(item.status) }}
              </a-tag>
            </div>
            <div class="process-body">
              <a-progress 
                :percent="item.progress" 
                :show-info="false"
                :stroke-color="getProgressColor(item.status)"
                style="margin-bottom: 8px"
              />
              <div class="process-meta">
                <span>进度：{{ item.completedSteps }} / {{ item.totalSteps }} 步</span>
                <span class="create-time">创建时间：{{ item.createTime }}</span>
              </div>
            </div>
          </div>
        </div>

        <a-pagination
          v-model:current="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :show-size-changer="true"
          :show-total="(total) => `共 ${total} 条`"
          style="margin-top: 16px; text-align: right"
          @change="handlePageChange"
          @showSizeChange="handlePageSizeChange"
        />
      </template>
      <a-empty v-else description="暂无办理记录" />
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import { getMyProcessList } from '@/api/process'

const router = useRouter()

const loading = ref(false)
const processList = ref([])

const filterForm = reactive({
  status: null
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0
})

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getMyProcessList({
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
  filterForm.status = null
  pagination.current = 1
  fetchData()
}

const handlePageChange = (page) => {
  pagination.current = page
  fetchData()
}

const handlePageSizeChange = (page, pageSize) => {
  pagination.current = page
  pagination.pageSize = pageSize
  fetchData()
}

const viewDetail = (item) => {
  router.push(`/gov/process/${item.id}`)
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
.my-process-page {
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

  .filter-card {
    margin-bottom: $spacing-md;
  }

  .list-card {
    .process-list {
      .process-item {
        padding: $spacing-md;
        border: 1px solid $border-color;
        border-radius: $border-radius-md;
        margin-bottom: $spacing-md;
        cursor: pointer;
        transition: all $transition-fast;

        &:hover {
          border-color: $primary-color;
          box-shadow: $box-shadow-md;
        }

        .process-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: $spacing-sm;

          .process-title {
            font-size: $font-size-lg;
            font-weight: 600;
            color: $text-color-primary;
          }
        }

        .process-body {
          .process-meta {
            display: flex;
            justify-content: space-between;
            font-size: $font-size-sm;
            color: $text-color-secondary;

            .create-time {
              color: $text-color-placeholder;
            }
          }
        }
      }
    }
  }
}
</style>
