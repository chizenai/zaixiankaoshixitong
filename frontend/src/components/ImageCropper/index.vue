<template>
  <el-dialog 
    v-model="visible" 
    title="图片裁剪" 
    width="800px"
    :close-on-click-modal="false"
    destroy-on-close
  >
    <div class="cropper-container">
      <div class="cropper-area">
        <div class="cropper-wrapper" v-if="src">
          <vueCropper
            ref="cropperRef"
            :img="src"
            :outputSize="outputSize"
            :outputType="outputType"
            :info="info"
            :full="full"
            :canScale="canScale"
            :canMove="canMove"
            :canMoveBox="canMoveBox"
            :fixed="fixed"
            :fixedNumber="fixedNumber"
            :original="original"
            :autoCrop="autoCrop"
            :autoCropWidth="autoCropWidth"
            :autoCropHeight="autoCropHeight"
            :centerBox="centerBox"
            :infoTrue="infoTrue"
            :high="high"
          ></vueCropper>
        </div>
        <div v-else class="no-image">
          <el-icon :size="48" style="color: #c0c4cc;"><Picture /></el-icon>
          <p>请选择图片</p>
        </div>
      </div>
      
      <div class="cropper-controls">
        <el-divider content-position="left">裁剪设置</el-divider>
        
        <div class="control-item">
          <span class="control-label">比例锁定：</span>
          <el-radio-group v-model="currentFixedNumber" @change="handleFixedChange">
            <el-radio-button :label="[1, 1]">1:1</el-radio-button>
            <el-radio-button :label="[4, 3]">4:3</el-radio-button>
            <el-radio-button :label="[16, 9]">16:9</el-radio-button>
            <el-radio-button :label="null">自由</el-radio-button>
          </el-radio-group>
        </div>
        
        <div class="control-item">
          <span class="control-label">输出格式：</span>
          <el-select v-model="outputType" style="width: 120px;">
            <el-option label="JPG" value="jpeg" />
            <el-option label="PNG" value="png" />
            <el-option label="WebP" value="webp" />
          </el-select>
        </div>
        
        <div class="control-item">
          <span class="control-label">输出质量：</span>
          <el-slider 
            v-model="outputSize" 
            :min="0.1" 
            :max="1" 
            :step="0.1"
            :show-tooltip="true"
            :format-tooltip="(val) => `${Math.round(val * 100)}%`"
          />
        </div>
        
        <el-divider content-position="left">操作</el-divider>
        
        <div class="control-item">
          <span class="control-label">缩放：</span>
          <el-button-group>
            <el-button @click="changeScale(1)">
              <el-icon><ZoomIn /></el-icon>
            </el-button>
            <el-button @click="changeScale(-1)">
              <el-icon><ZoomOut /></el-icon>
            </el-button>
          </el-button-group>
        </div>
        
        <div class="control-item">
          <span class="control-label">旋转：</span>
          <el-button-group>
            <el-button @click="rotateLeft">
              <el-icon><RefreshLeft /></el-icon>
            </el-button>
            <el-button @click="rotateRight">
              <el-icon><RefreshRight /></el-icon>
            </el-button>
          </el-button-group>
        </div>
        
        <div class="control-item">
          <span class="control-label">移动：</span>
          <el-button-group>
            <el-button @click="clearCrop">重置</el-button>
            <el-button @click="clearImg">清空</el-button>
          </el-button-group>
        </div>
        
        <el-divider content-position="left">选择图片</el-divider>
        
        <div class="control-item">
          <el-upload
            :limit="1"
            :auto-upload="false"
            :on-change="handleFileChange"
            accept="image/*"
            :show-file-list="false"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              选择图片
            </el-button>
          </el-upload>
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">支持 JPG、PNG、GIF 等格式</span>
        </div>
      </div>
    </div>
    
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="cropping" @click="handleCrop">
        完成裁剪
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { VueCropper } from 'vue-cropper/next'
import 'vue-cropper/next/dist/index.css'


const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  imageSrc: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'crop-success'])

const visible = ref(false)
const src = ref('')
const cropping = ref(false)
const cropperRef = ref(null)

const options = reactive({
  outputSize: 1,
  outputType: 'jpeg',
  info: true,
  full: true,
  canScale: true,
  canMove: true,
  canMoveBox: true,
  fixed: true,
  fixedNumber: [1, 1],
  original: false,
  autoCrop: true,
  autoCropWidth: 300,
  autoCropHeight: 300,
  centerBox: true,
  infoTrue: true,
  high: true
})

const currentFixedNumber = ref([1, 1])

const outputSize = ref(1)
const outputType = ref('jpeg')
const fixedNumber = ref([1, 1])
const fixed = ref(true)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val && props.imageSrc) {
    src.value = props.imageSrc
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const handleFileChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    src.value = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

const handleFixedChange = (val) => {
  if (val === null) {
    fixed.value = false
  } else {
    fixed.value = true
    fixedNumber.value = val
  }
}

const changeScale = (num) => {
  cropperRef.value?.changeScale(num)
}

const rotateLeft = () => {
  cropperRef.value?.rotateLeft()
}

const rotateRight = () => {
  cropperRef.value?.rotateRight()
}

const clearCrop = () => {
  cropperRef.value?.clearCrop()
}

const clearImg = () => {
  cropperRef.value?.clearImg()
}

const handleCrop = () => {
  if (!src.value) {
    ElMessage.warning('请先选择图片')
    return
  }
  
  cropping.value = true
  
  cropperRef.value?.getCropData((data) => {
    cropping.value = false
    emit('crop-success', {
      base64: data,
      blob: dataURLtoBlob(data),
      name: `cropped_${Date.now()}.${outputType.value}`
    })
    visible.value = false
  })
}

const dataURLtoBlob = (dataurl) => {
  const arr = dataurl.split(',')
  const mime = arr[0].match(/:(.*?);/)[1]
  const bstr = atob(arr[1])
  let n = bstr.length
  const u8arr = new Uint8Array(n)
  while (n--) {
    u8arr[n] = bstr.charCodeAt(n)
  }
  return new Blob([u8arr], { type: mime })
}
</script>

<style scoped>
.cropper-container {
  display: flex;
  gap: 20px;
  min-height: 400px;
}

.cropper-area {
  flex: 1;
  background: #f5f7fa;
  border-radius: 4px;
  padding: 10px;
}

.cropper-wrapper {
  height: 400px;
}

.no-image {
  height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

.cropper-controls {
  width: 280px;
  padding: 10px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.control-item {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 8px;
}

.control-label {
  width: 80px;
  font-size: 14px;
  color: #606266;
}

:deep(.el-divider__text) {
  background-color: #fff;
  padding: 0 10px;
  font-size: 13px;
  color: #909399;
}
</style>
