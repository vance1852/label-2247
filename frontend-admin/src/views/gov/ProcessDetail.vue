<template>
  <div class="process-detail-page">
    <div class="page-header">
      <a-button type="link" @click="goBack" style="padding: 0; margin-right: 16px">
        <template #icon><ArrowLeftOutlined /></template>
        返回
      </a-button>
      <div class="header-content">
        <h1 class="page-title">{{ process?.guideTitle }}</h1>
        <p class="page-desc">
          状态：
          <a-tag :color="statusColor">
            {{ statusText }}
          </a-tag>
        </p>
      </div>
    </div>

    <a-card class="progress-card" v-if="process">
      <div class="progress-header">
        <span class="progress-label">办理进度</span>
        <span class="progress-value">{{ process.completedSteps }} / {{ process.totalSteps }} 步</span>
      </div>
      <a-progress 
        :percent="process.progress" 
        :status="process.status === 'completed' ? 'success' : process.status === 'abandoned' ? 'exception' : 'active'"
        :stroke-color="progressColor"
      />
    </a-card>

    <a-card class="steps-card" title="办理步骤" v-if="steps.length > 0">
      <div class="steps-list">
        <div 
          v-for="(step, index) in steps" 
          :key="step.id" 
          class="step-item"
          :class="{ completed: step.isCompleted }"
        >
          <div class="step-checkbox" @click="handleToggleStep(step)">
            <template v-if="step.isCompleted">
              <CheckCircleFilled class="check-icon completed" />
            </template>
            <template v-else>
              <CheckCircleOutlined class="check-icon" />
            </template>
          </div>
          <div class="step-content">
            <div class="step-header">
              <span class="step-number">第 {{ step.stepNumber }} 步</span>
              <span v-if="step.completedTime" class="step-time">
                完成于 {{ step.completedTime }}
              </span>
            </div>
            <div class="step-text">{{ step.stepContent }}</div>
          </div>
        </div>
      </div>

      <div class="steps-footer" v-if="process?.status === 'processing'">
        <a-button type="primary" danger @click="handleAbandon">
          <template #icon><StopOutlined /></template>
          放弃办理
        </a-button>
      </div>
    </a-card>

    <a-empty v-else description="暂无步骤数据" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import { 
  ArrowLeftOutlined, 
  CheckCircleOutlined, 
  CheckCircleFilled,
  StopOutlined
} from '@ant-design/icons-vue'
import { getProcessDetail, toggleStep, abandonProcess } from '@/api/process'

const router = useRouter()
const route = useRoute()

const process = ref(null)
const steps = ref([])
let refreshTimer = null

const statusText = computed(() => {
  const map = {
    'processing': '进行中',
    'completed': '已完成',
    'abandoned': '已放弃'
  }
  return map[process.value?.status] || '未知'
})

const statusColor = computed(() => {
  const map = {
    'processing': 'blue',
    'completed': 'green',
    'abandoned': 'red'
  }
  return map[process.value?.status] || 'default'
})

const progressColor = computed(() => {
  if (process.value?.status === 'completed') {
    return '#52c41a'
  }
  if (process.value?.status === 'abandoned') {
    return '#ff4d4f'
  }
  return '#6366f1'
})

const fetchData = async () => {
  try {
    const data = await getProcessDetail(route.params.id)
    process.value = data.process
    steps.value = data.steps || []
  } catch (error) {
    console.error('获取办理详情失败:', error)
  }
}

const handleToggleStep = async (step) => {
  if (process.value?.status !== 'processing') {
    message.warning('该办理已结束，无法修改步骤')
    return
  }

  try {
    await toggleStep(step.id)
    await fetchData()
    
    if (process.value?.status === 'completed') {
      message.success('恭喜！所有步骤已完成')
    }
  } catch (error) {
    console.error('切换步骤状态失败:', error)
  }
}

const handleAbandon = () => {
  Modal.confirm({
    title: '确认放弃',
    content: '确定要放弃办理吗？放弃后无法继续操作。',
    okText: '确定放弃',
    okType: 'danger',
    cancelText: '继续办理',
    onOk: async () => {
      try {
        await abandonProcess(route.params.id)
        message.success('已放弃办理')
        await fetchData()
      } catch (error) {
        console.error('放弃办理失败:', error)
      }
    }
  })
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  fetchData()
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style lang="scss" scoped>
.process-detail-page {
  .page-header {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-md;
    
    .header-content {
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
  }

  .progress-card {
    margin-bottom: $spacing-md;

    .progress-header {
      display: flex;
      justify-content: space-between;
      margin-bottom: $spacing-sm;

      .progress-label {
        font-weight: 500;
        color: $text-color-primary;
      }

      .progress-value {
        color: $text-color-secondary;
      }
    }
  }

  .steps-card {
    .steps-list {
      .step-item {
        display: flex;
        align-items: flex-start;
        gap: $spacing-md;
        padding: $spacing-md;
        border-radius: $border-radius-md;
        transition: all $transition-fast;
        margin-bottom: $spacing-sm;
        cursor: pointer;

        &:hover {
          background: $bg-color;
        }

        &.completed {
          background: rgba(82, 196, 26, 0.05);
          border: 1px solid rgba(82, 196, 26, 0.2);

          .step-text {
            text-decoration: line-through;
            color: $text-color-disabled;
          }
        }

        .step-checkbox {
          flex-shrink: 0;
          margin-top: 2px;

          .check-icon {
            font-size: 24px;
            color: $border-color;
            transition: all $transition-fast;

            &.completed {
              color: #52c41a;
            }
          }
        }

        .step-content {
          flex: 1;
          min-width: 0;

          .step-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: $spacing-xs;

            .step-number {
              font-weight: 500;
              color: $text-color-primary;
            }

            .step-time {
              font-size: $font-size-xs;
              color: $text-color-secondary;
            }
          }

          .step-text {
            color: $text-color-secondary;
            line-height: 1.6;
          }
        }
      }
    }

    .steps-footer {
      margin-top: $spacing-lg;
      padding-top: $spacing-md;
      border-top: 1px solid $border-color;
      text-align: right;
    }
  }
}
</style>
