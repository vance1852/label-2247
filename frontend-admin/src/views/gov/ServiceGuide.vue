<template>
  <div class="guide-page">
    <div class="page-header">
      <h1 class="page-title">办事指南</h1>
      <p class="page-desc">查看各类事项办理流程和指南</p>
    </div>

    <a-row :gutter="[16, 16]" v-if="!selectedCategory">
      <a-col v-for="guide in guideList" :key="guide.id" :xs="24" :sm="12" :lg="8">
        <div class="guide-card" @click="selectCategory(guide)">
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

    <div v-else class="guide-detail-page">
      <a-card class="back-card">
        <a-button type="link" @click="selectedCategory = null">
          <template #icon><ArrowLeftOutlined /></template>
          返回分类列表
        </a-button>
        <span class="category-title">{{ selectedCategory }}</span>
      </a-card>

      <a-row :gutter="[16, 16]">
        <a-col v-for="guide in guideItemList" :key="guide.id" :xs="24" :sm="12" :lg="8">
          <a-card class="guide-item-card" hoverable>
            <template #cover>
              <div class="card-cover">
                <h3 class="card-title">{{ guide.title }}</h3>
              </div>
            </template>
            <a-card-meta>
              <template #description>
                <div class="card-desc">
                  <p><strong>办理部门：</strong>{{ guide.department }}</p>
                  <p><strong>办理时限：</strong>{{ guide.timeLimit }}</p>
                  <p><strong>联系电话：</strong>{{ guide.contact }}</p>
                </div>
              </template>
            </a-card-meta>
            <div class="card-actions">
              <a-button type="primary" @click="viewGuideDetail(guide)">
                查看详情
              </a-button>
            </div>
          </a-card>
        </a-col>
      </a-row>
    </div>

    <a-modal
      v-model:open="detailModalVisible"
      :title="currentGuide?.title"
      width="700px"
      :footer="null"
      destroy-on-close
    >
      <div v-if="currentGuide" class="guide-detail-modal">
        <a-descriptions :column="1" bordered size="small">
          <a-descriptions-item label="办理部门">
            {{ currentGuide.department }}
          </a-descriptions-item>
          <a-descriptions-item label="办理时限">
            {{ currentGuide.timeLimit }}
          </a-descriptions-item>
          <a-descriptions-item label="联系电话">
            {{ currentGuide.contact }}
          </a-descriptions-item>
          <a-descriptions-item label="所需材料">
            {{ currentGuide.materials }}
          </a-descriptions-item>
          <a-descriptions-item label="办理流程">
            <div class="process-list">
              <div v-for="(step, index) in parseProcess(currentGuide.process)" :key="index" class="process-item">
                <span class="step-number">{{ index + 1 }}</span>
                <span class="step-text">{{ step }}</span>
              </div>
            </div>
          </a-descriptions-item>
        </a-descriptions>

        <div class="modal-footer">
          <a-button type="default" @click="detailModalVisible = false">
            关闭
          </a-button>
          <a-button type="primary" @click="handleStartProcess" :loading="startingProcess">
            <template #icon><PlayCircleOutlined /></template>
            发起办理
          </a-button>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { 
  UserOutlined, 
  TeamOutlined, 
  SafetyOutlined, 
  FileProtectOutlined,
  CarOutlined,
  HomeOutlined,
  ArrowLeftOutlined,
  PlayCircleOutlined
} from '@ant-design/icons-vue'
import { getGuideCategories, getGuideList } from '@/api/guide'
import { startProcess } from '@/api/process'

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
const guideItemList = ref([])
const selectedCategory = ref(null)
const currentGuide = ref(null)
const detailModalVisible = ref(false)
const startingProcess = ref(false)

const fetchData = async () => {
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

const selectCategory = async (guide) => {
  selectedCategory.value = guide.title
  try {
    guideItemList.value = await getGuideList(guide.title)
  } catch (error) {
    console.error('获取指南列表失败:', error)
  }
}

const viewGuideDetail = (guide) => {
  currentGuide.value = guide
  detailModalVisible.value = true
}

const parseProcess = (processText) => {
  if (!processText) return []
  return processText.split(/\s+/).filter(s => s.trim())
}

const handleStartProcess = async () => {
  if (!currentGuide.value) return
  
  startingProcess.value = true
  try {
    const process = await startProcess(currentGuide.value.id)
    message.success('发起办理成功')
    detailModalVisible.value = false
    router.push(`/gov/process/${process.id}`)
  } catch (error) {
    console.error('发起办理失败:', error)
  } finally {
    startingProcess.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.guide-page {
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
}

.guide-detail-page {
  .back-card {
    margin-bottom: $spacing-md;
    display: flex;
    align-items: center;
    gap: $spacing-md;

    .category-title {
      font-size: $font-size-lg;
      font-weight: 600;
      color: $text-color-primary;
    }
  }

  .guide-item-card {
    :deep(.ant-card-cover) {
      padding: $spacing-lg;
      background: linear-gradient(135deg, $primary-color, #8b5cf6);

      .card-cover {
        .card-title {
          color: #fff;
          font-size: $font-size-lg;
          font-weight: 600;
          margin: 0;
        }
      }
    }

    .card-desc {
      p {
        margin: $spacing-xs 0;
        font-size: $font-size-sm;
        color: $text-color-secondary;
      }
    }

    .card-actions {
      margin-top: $spacing-md;
      text-align: center;
    }
  }
}

.guide-detail-modal {
  .process-list {
    .process-item {
      display: flex;
      align-items: flex-start;
      gap: $spacing-sm;
      margin-bottom: $spacing-sm;

      .step-number {
        width: 24px;
        height: 24px;
        border-radius: 50%;
        background: $primary-color;
        color: #fff;
        font-size: $font-size-xs;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .step-text {
        flex: 1;
        line-height: 24px;
      }
    }
  }

  .modal-footer {
    margin-top: $spacing-lg;
    text-align: right;
    display: flex;
    gap: $spacing-sm;
    justify-content: flex-end;
  }
}
</style>
