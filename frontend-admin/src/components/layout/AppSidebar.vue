<template>
  <aside class="app-sidebar" :class="{ collapsed }">
    <a-menu
      v-model:selectedKeys="selectedKeys"
      v-model:openKeys="openKeys"
      mode="inline"
      :inline-collapsed="collapsed"
      class="sidebar-menu"
      @click="handleMenuClick"
    >
      <a-menu-item key="Dashboard">
        <template #icon><DashboardOutlined /></template>
        <span>工作台</span>
      </a-menu-item>

      <a-sub-menu key="oa">
        <template #icon><DesktopOutlined /></template>
        <template #title>OA办公</template>
        <a-menu-item key="OaTodo">
          <template #icon><CheckSquareOutlined /></template>
          <span>待办事项</span>
        </a-menu-item>
        <a-menu-item key="OaNotice">
          <template #icon><NotificationOutlined /></template>
          <span>公告通知</span>
        </a-menu-item>
        <a-menu-item key="OaSchedule">
          <template #icon><CalendarOutlined /></template>
          <span>日程管理</span>
        </a-menu-item>
      </a-sub-menu>

      <a-sub-menu key="study">
        <template #icon><ReadOutlined /></template>
        <template #title>学习中心</template>
        <a-menu-item key="StudyCourse">
          <template #icon><BookOutlined /></template>
          <span>课程学习</span>
        </a-menu-item>
        <a-menu-item key="StudyExam">
          <template #icon><FormOutlined /></template>
          <span>考试中心</span>
        </a-menu-item>
        <a-menu-item key="StudyRecord">
          <template #icon><HistoryOutlined /></template>
          <span>学习记录</span>
        </a-menu-item>
      </a-sub-menu>

      <a-sub-menu key="gov">
        <template #icon><BankOutlined /></template>
        <template #title>政务服务</template>
        <a-menu-item key="GovPolicy">
          <template #icon><FileTextOutlined /></template>
          <span>政策法规</span>
        </a-menu-item>
        <a-menu-item key="GovGuide">
          <template #icon><CompassOutlined /></template>
          <span>办事指南</span>
        </a-menu-item>
        <a-menu-item key="GovApply">
          <template #icon><AuditOutlined /></template>
          <span>在线申报</span>
        </a-menu-item>
        <a-menu-item key="MyProcess">
          <template #icon><UnorderedListOutlined /></template>
          <span>我的办理</span>
        </a-menu-item>
      </a-sub-menu>

      <a-sub-menu key="admin">
        <template #icon><SettingOutlined /></template>
        <template #title>系统管理</template>
        <a-menu-item key="UserManage">
          <template #icon><TeamOutlined /></template>
          <span>用户管理</span>
        </a-menu-item>
        <a-menu-item key="ProcessManage">
          <template #icon><ReconciliationOutlined /></template>
          <span>办理管理</span>
        </a-menu-item>
      </a-sub-menu>
    </a-menu>
  </aside>
</template>

<script setup>
import { computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  DashboardOutlined,
  DesktopOutlined,
  CheckSquareOutlined,
  NotificationOutlined,
  CalendarOutlined,
  ReadOutlined,
  BookOutlined,
  FormOutlined,
  HistoryOutlined,
  BankOutlined,
  FileTextOutlined,
  CompassOutlined,
  AuditOutlined,
  UnorderedListOutlined,
  SettingOutlined,
  TeamOutlined,
  ReconciliationOutlined
} from '@ant-design/icons-vue'
import { useAppStore } from '@/store'

const router = useRouter()
const route = useRoute()
const appStore = useAppStore()

const collapsed = computed(() => appStore.sidebarCollapsed)
const selectedKeys = computed({
  get: () => appStore.selectedKeys,
  set: (val) => appStore.setSelectedKeys(val)
})
const openKeys = computed({
  get: () => appStore.openKeys,
  set: (val) => appStore.setOpenKeys(val)
})

// 路由映射
const routeMap = {
  Dashboard: '/dashboard',
  OaTodo: '/oa/todo',
  OaNotice: '/oa/notice',
  OaSchedule: '/oa/schedule',
  StudyCourse: '/study/course',
  StudyExam: '/study/exam',
  StudyRecord: '/study/record',
  GovPolicy: '/gov/policy',
  GovGuide: '/gov/guide',
  GovApply: '/gov/apply',
  MyProcess: '/gov/my-process',
  UserManage: '/admin/user',
  ProcessManage: '/admin/process'
}

// 菜单点击处理
const handleMenuClick = ({ key }) => {
  const path = routeMap[key]
  if (path) {
    router.push(path)
  }
}

// 监听路由变化，同步菜单状态
watch(
  () => route.name,
  (name) => {
    if (name) {
      appStore.setSelectedKeys([name])
      // 自动展开父菜单
      if (name.startsWith('Oa')) {
        appStore.setOpenKeys(['oa'])
      } else if (name.startsWith('Study')) {
        appStore.setOpenKeys(['study'])
      } else if (name.startsWith('Gov') || name === 'MyProcess' || name === 'ProcessDetail') {
        appStore.setOpenKeys(['gov'])
      } else if (name === 'UserManage' || name === 'ProcessManage') {
        appStore.setOpenKeys(['admin'])
      }
    }
  },
  { immediate: true }
)
</script>

<style lang="scss" scoped>
.app-sidebar {
  position: fixed;
  top: $header-height;
  left: 0;
  bottom: 0;
  width: $sidebar-width;
  background: $bg-color-white;
  box-shadow: $box-shadow-sm;
  overflow-y: auto;
  overflow-x: hidden;
  transition: width $transition-normal;
  z-index: 99;

  &.collapsed {
    width: $sidebar-collapsed-width;
  }

  .sidebar-menu {
    height: 100%;
    border-right: none;
    padding: $spacing-sm 0;

    :deep(.ant-menu-item),
    :deep(.ant-menu-submenu-title) {
      margin: 4px 8px;
      border-radius: $border-radius-sm;
      
      &:hover {
        background: $bg-color;
      }
    }

    :deep(.ant-menu-item-selected) {
      background: rgba($primary-color, 0.1);
      
      &::after {
        display: none;
      }
    }

    :deep(.ant-menu-submenu-selected > .ant-menu-submenu-title) {
      color: $primary-color;
    }
  }
}
</style>
