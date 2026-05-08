<template>
  <div class="guide-page">
    <div class="page-header">
      <h1 class="page-title">办事指南</h1>
      <p class="page-desc">查看各类事项办理流程和指南</p>
    </div>

    <!-- 分类列表视图 -->
    <template v-if="!selectedCategory">
      <a-row :gutter="[16, 16]">
        <a-col v-for="guide in guideList" :key="guide.id" :xs="24" :sm="12" :lg="8">
          <div class="guide-card" @click="selectCategory(guide.title)">
            <div class="guide-icon" :style="{ background: guide.bgColor }">
              <component :is="guide.icon" />
            </div>
            <div class="guide-info">
              <h3 class="guide-title">{{ guide.title }}</h3>
              <p class="guide-desc">{{ guide.description }}</p>
              <div class="guide-meta">
                <span>{{ guide.itemCount }}个事项</span>
              </div>
            </div>
          </div>
        </a-col>
      </a-row>
    </template>

    <!-- 分类下的指南列表 -->
    <template v-else-if="!selectedGuide">
      <div class="back-bar">
        <a-button type="link" @click="selectedCategory = null">
          <LeftOutlined /> 返回分类
        </a-button>
        <span class="category-title">{{ selectedCategory }}</span>
      </div>
      <a-row :gutter="[16, 16]">
        <a-col v-for="guide in categoryGuides" :key="guide.id" :xs="24" :sm="12" :lg="8">
          <div class="guide-item-card" @click="viewGuide(guide)">
            <h3>{{ guide.title }}</h3>
            <p>{{ guide.description }}</p>
            <div class="guide-meta-row">
              <span><ClockCircleOutlined /> {{ guide.timeLimit }}</span>
              <span><BankOutlined /> {{ guide.department }}</span>
            </div>
          </div>
        </a-col>
      </a-row>
    </template>

    <!-- 指南详情 -->
    <template v-else>
      <div class="back-bar">
        <a-button type="link" @click="selectedGuide = null">
          <LeftOutlined /> 返回列表
        </a-button>
      </div>
      <div class="guide-detail">
        <div class="detail-card">
          <h2 class="detail-title">{{ selectedGuide.title }}</h2>
          <p class="detail-desc">{{ selectedGuide.description }}</p>
          
          <a-descriptions :column="2" bordered size="small">
            <a-descriptions-item label="办理部门">{{ selectedGuide.department }}</a-descriptions-item>
            <a-descriptions-item label="办理时限">{{ selectedGuide.timeLimit }}</a-descriptions-item>
            <a-descriptions-item label="联系电话">{{ selectedGuide.contact }}</a-descriptions-item>
            <a-descriptions-item label="所需材料">{{ selectedGuide.materials }}</a-descriptions-item>
          </a-descriptions>

          <div class="process-section">
            <h3>办理流程</h3>
            <a-steps :current="-1" class="process-steps">
              <a-step v-for="(step, idx) in parsedSteps" :key="idx" :title="step" />
            </a-steps>
          </div>

          <div class="detail-actions">
            <a-button type="primary" size="large" @click="handleStartProcess" :loading="startLoading">
              <PlayCircleOutlined /> 发起办理
            </a-button>
            <a-button size="large" @click="goMyProcesses">
              <UnorderedListOutlined /> 我的办理
            </a-button>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { 
  UserOutlined, 
  TeamOutlined, 
  SafetyOutlined, 
  FileProtectOutlined,
  CarOutlined,
  HomeOutlined,
  LeftOutlined,
  ClockCircleOutlined,
  BankOutlined,
  PlayCircleOutlined,
  UnorderedListOutlined
} from '@ant-design/icons-vue'
import { getGuideCategories, getGuideList, getGuideDetail } from '@/api/guide'
import { startProcess } from '@/api/processInstance'

const router = useRouter()

const iconMap = {
  '个人事项': UserOutlined,
  '企业服务': TeamOutlined,
  '社会保障': SafetyOutlined,
  '证照办理': FileProtectOutlined,
  '交通出行': CarOutlined,
  '住房服务': HomeOutlined
}

const colorMap = {
  '个人事项': 'rgba(24, 144, 255, 0.1)',
  '企业服务': 'rgba(82, 196, 26, 0.1)',
  '社会保障': 'rgba(250, 173, 20, 0.1)',
  '证照办理': 'rgba(114, 46, 209, 0.1)',
  '交通出行': 'rgba(255, 77, 79, 0.1)',
  '住房服务': 'rgba(19, 194, 194, 0.1)'
}

const guideList = ref([])
const selectedCategory = ref(null)
const categoryGuides = ref([])
const selectedGuide = ref(null)
const startLoading = ref(false)

const parsedSteps = computed(() => {
  if (!selectedGuide.value || !selectedGuide.value.process) return []
  return parseProcess(selectedGuide.value.process)
})

const parseProcess = (process) => {
  if (!process) return []
  const pattern = /^\s*\(?\s*(\d+)\s*[.、）)\]]\s*(.+)$/
  const parts = process.split(/\s+/)
  const steps = []
  for (const part of parts) {
    const match = part.trim().match(pattern)
    if (match) {
      steps.push(match[2].trim())
    } else if (part.trim()) {
      steps.push(part.trim())
    }
  }
  return steps.length > 0 ? steps : [process]
}

const getCategoryDesc = (category) => {
  const descMap = {
    '个人事项': '身份证、户口、社保等',
    '企业服务': '注册、变更、注销等',
    '社会保障': '医保、养老、失业等',
    '证照办理': '各类证件、执照办理',
    '交通出行': '驾照、车辆、违章等',
    '住房服务': '公积金、房产、物业等'
  }
  return descMap[category] || ''
}

const fetchCategories = async () => {
  try {
    const data = await getGuideCategories()
    guideList.value = Object.entries(data || {}).map(([category, count], index) => ({
      id: index + 1,
      title: category,
      description: getCategoryDesc(category),
      itemCount: count,
      icon: iconMap[category] || FileProtectOutlined,
      bgColor: colorMap[category] || 'rgba(24, 144, 255, 0.1)'
    }))
  } catch (error) {
    console.error('获取办事指南分类失败:', error)
  }
}

const selectCategory = async (category) => {
  try {
    const data = await getGuideList(category)
    categoryGuides.value = data || []
    selectedCategory.value = category
  } catch (error) {
    console.error('获取指南列表失败:', error)
  }
}

const viewGuide = async (guide) => {
  try {
    const data = await getGuideDetail(guide.id)
    selectedGuide.value = data
  } catch (error) {
    console.error('获取指南详情失败:', error)
  }
}

const handleStartProcess = async () => {
  startLoading.value = true
  try {
    const data = await startProcess(selectedGuide.value.id)
    message.success('发起办理成功')
    router.push(`/gov/process-detail/${data.id}`)
  } catch (error) {
  } finally {
    startLoading.value = false
  }
}

const goMyProcesses = () => {
  router.push('/gov/my-process')
}

onMounted(() => {
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.guide-page {
  .guide-card {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    padding: $spacing-lg;
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    cursor: pointer;
    transition: transform $transition-fast, box-shadow $transition-fast;

    &:hover {
      transform: translateY(-2px);
      box-shadow: $box-shadow-lg;
    }

    .guide-icon {
      width: 56px;
      height: 56px;
      border-radius: $border-radius-md;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;
      color: $primary-color;
      flex-shrink: 0;
    }

    .guide-info {
      flex: 1;
      min-width: 0;

      .guide-title {
        font-size: $font-size-lg;
        font-weight: 600;
        color: $text-color-primary;
        margin: 0 0 $spacing-xs;
      }

      .guide-desc {
        font-size: $font-size-sm;
        color: $text-color-secondary;
        margin: 0 0 $spacing-xs;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .guide-meta {
        font-size: $font-size-xs;
        color: $text-color-placeholder;
      }
    }
  }

  .back-bar {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-lg;
    .category-title {
      font-size: $font-size-xl;
      font-weight: 600;
      color: $text-color-primary;
    }
  }

  .guide-item-card {
    padding: $spacing-lg;
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    cursor: pointer;
    transition: transform $transition-fast, box-shadow $transition-fast;

    &:hover {
      transform: translateY(-2px);
      box-shadow: $box-shadow-lg;
    }

    h3 {
      font-size: $font-size-lg;
      font-weight: 600;
      color: $text-color-primary;
      margin: 0 0 $spacing-sm;
    }

    p {
      font-size: $font-size-sm;
      color: $text-color-secondary;
      margin: 0 0 $spacing-sm;
    }

    .guide-meta-row {
      display: flex;
      gap: $spacing-lg;
      font-size: $font-size-xs;
      color: $text-color-placeholder;
    }
  }

  .guide-detail {
    .detail-card {
      background: $bg-color-white;
      border-radius: $border-radius-md;
      box-shadow: $box-shadow-md;
      padding: $spacing-lg;
    }

    .detail-title {
      font-size: 24px;
      font-weight: 700;
      color: $text-color-primary;
      margin: 0 0 $spacing-sm;
    }

    .detail-desc {
      font-size: $font-size-md;
      color: $text-color-secondary;
      margin: 0 0 $spacing-lg;
    }

    .process-section {
      margin-top: $spacing-lg;

      h3 {
        font-size: $font-size-xl;
        font-weight: 600;
        color: $text-color-primary;
        margin: 0 0 $spacing-md;
      }

      .process-steps {
        padding: $spacing-md 0;
      }
    }

    .detail-actions {
      margin-top: $spacing-lg;
      display: flex;
      gap: $spacing-md;
    }
  }
}
</style>
