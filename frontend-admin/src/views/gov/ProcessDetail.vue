<template>
  <div class="process-detail-page">
    <div class="page-header">
      <h1 class="page-title">办理详情</h1>
      <p class="page-desc">追踪您的办理进度</p>
    </div>

    <div v-if="instance" class="detail-card">
      <div class="instance-header">
        <div class="instance-info">
          <h2>{{ instance.guideTitle }}</h2>
          <a-tag :color="statusColor">{{ statusText }}</a-tag>
        </div>
        <div class="instance-meta">
          <span>发起时间: {{ instance.createTime }}</span>
        </div>
      </div>

      <div class="progress-section">
        <div class="progress-header">
          <span>办理进度</span>
          <span class="progress-percent">{{ progressPercent }}%</span>
        </div>
        <a-progress :percent="progressPercent" :status="progressStatus" />
      </div>

      <div class="steps-section">
        <div 
          v-for="(step, idx) in steps" 
          :key="idx" 
          class="step-item"
          :class="{ checked: isChecked(idx), disabled: instance.status !== 'processing' }"
          @click="toggleStep(idx)"
        >
          <div class="step-check">
            <CheckCircleFilled v-if="isChecked(idx)" class="check-icon checked" />
            <div v-else class="check-circle"></div>
          </div>
          <div class="step-content">
            <span class="step-number">第{{ idx + 1 }}步</span>
            <span class="step-text">{{ step }}</span>
          </div>
        </div>
      </div>

      <div v-if="instance.status === 'processing'" class="action-bar">
        <a-popconfirm title="确定放弃此次办理？放弃后不可恢复。" @confirm="handleAbandon">
          <a-button danger size="large">放弃办理</a-button>
        </a-popconfirm>
      </div>

      <div v-if="instance.status === 'completed'" class="completed-banner">
        <CheckCircleFilled class="completed-icon" />
        <span>办理已完成</span>
      </div>

      <div v-if="instance.status === 'abandoned'" class="abandoned-banner">
        <CloseCircleFilled class="abandoned-icon" />
        <span>已放弃办理</span>
      </div>
    </div>

    <div v-else class="loading-state">
      <a-spin size="large" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { CheckCircleFilled, CloseCircleFilled } from '@ant-design/icons-vue'
import { getProcessInstance, checkStep, uncheckStep, abandonProcess } from '@/api/processInstance'

const router = useRouter()
const route = useRoute()

const instance = ref(null)
const steps = ref([])

const statusColor = computed(() => {
  const map = { processing: 'blue', completed: 'green', abandoned: 'default' }
  return map[instance.value?.status] || 'default'
})

const statusText = computed(() => {
  const map = { processing: '办理中', completed: '已完成', abandoned: '已放弃' }
  return map[instance.value?.status] || '未知'
})

const checkedSet = computed(() => {
  if (!instance.value || !instance.value.checkedSteps) return new Set()
  return new Set(
    instance.value.checkedSteps.split(',').filter(s => s.trim()).map(Number)
  )
})

const progressPercent = computed(() => {
  if (steps.value.length === 0) return 0
  return Math.round((checkedSet.value.size / steps.value.length) * 100)
})

const progressStatus = computed(() => {
  if (instance.value?.status === 'completed') return 'success'
  if (instance.value?.status === 'abandoned') return 'exception'
  return 'active'
})

const isChecked = (idx) => checkedSet.value.has(idx)

const toggleStep = async (idx) => {
  if (instance.value.status !== 'processing') return
  try {
    let data
    if (isChecked(idx)) {
      data = await uncheckStep(instance.value.id, idx)
    } else {
      data = await checkStep(instance.value.id, idx)
    }
    instance.value = data
    parseSteps()
  } catch (error) {
    message.error('操作失败')
  }
}

const handleAbandon = async () => {
  try {
    await abandonProcess(instance.value.id)
    message.success('已放弃办理')
    fetchInstance()
  } catch (error) {
    message.error('操作失败')
  }
}

const parseSteps = () => {
  if (!instance.value || !instance.value.steps) {
    steps.value = []
    return
  }
  try {
    steps.value = JSON.parse(instance.value.steps)
  } catch (e) {
    steps.value = []
  }
}

const fetchInstance = async () => {
  try {
    const data = await getProcessInstance(route.params.id)
    instance.value = data
    parseSteps()
  } catch (error) {
    message.error('获取办理详情失败')
  }
}

onMounted(() => {
  fetchInstance()
})
</script>

<style lang="scss" scoped>
.process-detail-page {
  .detail-card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }

  .instance-header {
    margin-bottom: $spacing-lg;
    .instance-info {
      display: flex;
      align-items: center;
      gap: $spacing-md;
      h2 {
        font-size: $font-size-xxl;
        font-weight: 700;
        color: $text-color-primary;
        margin: 0;
      }
    }
    .instance-meta {
      margin-top: $spacing-sm;
      font-size: $font-size-sm;
      color: $text-color-secondary;
    }
  }

  .progress-section {
    margin-bottom: $spacing-xl;
    padding: $spacing-lg;
    background: $bg-color-light;
    border-radius: $border-radius-md;

    .progress-header {
      display: flex;
      justify-content: space-between;
      margin-bottom: $spacing-sm;
      font-weight: 600;
      color: $text-color-primary;

      .progress-percent {
        color: $primary-color;
      }
    }
  }

  .steps-section {
    .step-item {
      display: flex;
      align-items: center;
      gap: $spacing-md;
      padding: $spacing-md $spacing-lg;
      margin-bottom: $spacing-sm;
      border-radius: $border-radius-md;
      border: 2px solid $border-color-light;
      cursor: pointer;
      transition: all $transition-fast;

      &:hover:not(.disabled) {
        border-color: $primary-color;
        background: rgba($primary-color, 0.02);
      }

      &.checked {
        border-color: $success-color;
        background: rgba($success-color, 0.04);
      }

      &.disabled {
        cursor: default;
      }

      .step-check {
        flex-shrink: 0;
        .check-icon.checked {
          font-size: 24px;
          color: $success-color;
        }
        .check-circle {
          width: 24px;
          height: 24px;
          border: 2px solid $border-color;
          border-radius: 50%;
        }
      }

      .step-content {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        .step-number {
          font-size: $font-size-xs;
          color: $text-color-placeholder;
          flex-shrink: 0;
        }
        .step-text {
          font-size: $font-size-md;
          color: $text-color-primary;
        }
      }
    }
  }

  .action-bar {
    margin-top: $spacing-xl;
    display: flex;
    justify-content: flex-end;
  }

  .completed-banner {
    margin-top: $spacing-xl;
    padding: $spacing-lg;
    text-align: center;
    background: rgba($success-color, 0.06);
    border-radius: $border-radius-md;
    color: $success-color;
    font-size: $font-size-lg;
    font-weight: 600;

    .completed-icon {
      font-size: 28px;
      margin-right: $spacing-sm;
    }
  }

  .abandoned-banner {
    margin-top: $spacing-xl;
    padding: $spacing-lg;
    text-align: center;
    background: rgba($text-color-placeholder, 0.06);
    border-radius: $border-radius-md;
    color: $text-color-secondary;
    font-size: $font-size-lg;
    font-weight: 600;

    .abandoned-icon {
      font-size: 28px;
      margin-right: $spacing-sm;
    }
  }

  .loading-state {
    display: flex;
    justify-content: center;
    padding: 80px 0;
  }
}
</style>
