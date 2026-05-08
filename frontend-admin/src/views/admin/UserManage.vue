<template>
  <div class="user-manage-page">
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
      <p class="page-desc">管理系统用户账号和权限</p>
    </div>

    <div class="card">
      <div class="card-toolbar">
        <a-space>
          <a-input-search v-model:value="searchText" placeholder="搜索用户名/姓名/部门" style="width: 240px" @search="fetchData" />
          <a-select v-model:value="filterStatus" style="width: 120px" placeholder="状态筛选" @change="fetchData">
            <a-select-option :value="null">全部</a-select-option>
            <a-select-option :value="1">启用</a-select-option>
            <a-select-option :value="0">禁用</a-select-option>
          </a-select>
        </a-space>
      </div>

      <a-table 
        :columns="columns" 
        :data-source="userList" 
        :loading="loading" 
        row-key="id"
        :pagination="pagination"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-badge :status="record.status === 1 ? 'success' : 'error'" :text="record.status === 1 ? '启用' : '禁用'" />
          </template>
          <template v-if="column.key === 'role'">
            <a-tag :color="record.role === 'admin' ? 'blue' : 'default'">{{ record.role === 'admin' ? '管理员' : '普通用户' }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-popconfirm
              v-if="record.status === 1 && record.username !== 'admin'"
              title="确定禁用该用户？"
              @confirm="handleToggleStatus(record)"
            >
              <a class="danger-link">禁用</a>
            </a-popconfirm>
            <a-popconfirm
              v-if="record.status === 0"
              title="确定启用该用户？"
              @confirm="handleToggleStatus(record)"
            >
              <a>启用</a>
            </a-popconfirm>
            <span v-if="record.username === 'admin'" style="color: #bfbfbf; font-size: 12px;">超级管理员</span>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getUserList, updateUserStatus } from '@/api/user'

const loading = ref(false)
const searchText = ref('')
const filterStatus = ref(null)
const userList = ref([])
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0,
  showTotal: (total) => `共 ${total} 条`
})

const columns = [
  { title: '用户名', dataIndex: 'username', key: 'username' },
  { title: '真实姓名', dataIndex: 'realName', key: 'realName' },
  { title: '邮箱', dataIndex: 'email', key: 'email' },
  { title: '手机', dataIndex: 'phone', key: 'phone' },
  { title: '部门', dataIndex: 'department', key: 'department' },
  { title: '角色', dataIndex: 'role', key: 'role', width: 100 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 120 }
]

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getUserList({
      keyword: searchText.value || undefined,
      status: filterStatus.value,
      page: pagination.value.current,
      size: pagination.value.pageSize
    })
    userList.value = data.records || []
    pagination.value.total = data.total
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleTableChange = (pag) => {
  pagination.value.current = pag.current
  pagination.value.pageSize = pag.pageSize
  fetchData()
}

const handleToggleStatus = async (record) => {
  try {
    const newStatus = record.status === 1 ? 0 : 1
    await updateUserStatus(record.id, newStatus)
    message.success(newStatus === 1 ? '已启用' : '已禁用')
    fetchData()
  } catch (error) {
    message.error('操作失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.user-manage-page {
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
  .danger-link {
    color: $error-color;
    &:hover { color: darken(#ff4d4f, 10%); }
  }
}
</style>
