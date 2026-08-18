<template>
  <div class="form-builder">
    <!-- 左侧题型选择 -->
    <div class="type-sidebar">
      <div v-for="group in typeGroups" :key="group.name" class="type-group">
        <div class="group-title">{{ group.name }}</div>
        <div
          v-for="item in group.items"
          :key="item.type"
          class="type-item"
          :class="{ active: currentQuestion?.questionType === item.type }"
          @click="switchType(item)"
        >{{ item.label }}</div>
      </div>
    </div>

    <!-- 右侧画布（单页纵向布局） -->
    <div class="canvas-area">
      <!-- 表单名称 -->
      <div class="form-name-row">
        <el-input v-model="formName" placeholder="请输入表单名称" size="large" />
      </div>

      <!-- 当前题目卡片（始终显示一道） -->
      <div class="question-card" v-if="currentQuestion">
        <div class="q-header">
          <span class="q-index">1、</span>
          <span class="q-title">{{ currentQuestion.title || '未命名题目' }}</span>
          <div class="q-actions">
            <el-icon title="删除" @click="removeCurrentQuestion"><Delete /></el-icon>
            <el-icon title="上移" @click="moveCurrent(-1)" :class="{ disabled: isFirstQuestion }"><Top /></el-icon>
            <el-icon title="下移" @click="moveCurrent(1)" :class="{ disabled: isLastQuestion }"><Bottom /></el-icon>
            <el-icon title="复制" @click="copyCurrent"><CopyDocument /></el-icon>
          </div>
        </div>
        <div class="q-preview">
          <!-- 单选 -->
          <div v-if="previewQType === 'radio'" class="preview-single">
            <el-radio-group v-model="previewRadioValue">
              <el-radio v-for="(o,i) in previewOptions" :key="i" :value="o.optionText">{{ o.optionText }}</el-radio>
            </el-radio-group>
          </div>
          <!-- 多选 -->
          <div v-else-if="previewQType === 'checkbox'" class="preview-multi">
            <el-checkbox-group v-model="previewCheckValues">
              <el-checkbox v-for="(o,i) in previewOptions" :key="i" :value="o.optionText">{{ o.optionText }}</el-checkbox>
            </el-checkbox-group>
          </div>
          <!-- 下拉框 -->
          <div v-else-if="previewQType === 'select'" class="preview-select-wrap">
            <el-select placeholder="请选择" style="width:220px" clearable>
              <el-option v-for="(o,i) in previewOptions" :key="i" :label="o.optionText" :value="o.optionValue || o.optionText"/>
            </el-select>
          </div>
          <!-- 文件上传 -->
          <div v-else-if="previewQType === 'upload'" class="preview-upload">
            <el-upload drag :auto-upload="false" :show-file-list="false">
              <el-icon><UploadFilled/></el-icon>
              <div>选择文件（不超过{{ uploadMaxSize }}MB）</div>
            </el-upload>
          </div>
          <!-- 单项填空 -->
          <el-input v-else-if="previewQType === 'single_fill'" placeholder="" disabled style="max-width:300px"/>
          <!-- 多项填空 -->
          <div v-else-if="previewQType === 'multi_fill'" class="preview-multi-fill">
            <div v-for="f in previewFields" :key="f.label" class="pmf-row">
              <span class="pmf-lbl">{{ f.label }}：</span>
              <el-input :placeholder="''" disabled style="width:150px"/>
            </div>
          </div>
          <!-- 量表题 -->
          <div v-else-if="previewQType === 'scale'" class="preview-scale">
            <div v-for="o in previewScaleRows" :key="o._id || o.optionText" class="ps-row">
              <span class="ps-lbl">{{ o.optionText }}</span>
              <span class="ps-stars">☆☆☆☆☆</span>
              <span class="ps-lbl" style="color:#999;margin-left:auto">很满意</span>
            </div>
          </div>
          <!-- 评分单选 -->
          <div v-else-if="previewQType === 'rating_radio'" class="preview-rr">
            <el-radio-group v-model="previewRadioValue">
              <el-radio v-for="(o,i) in previewOptions" :key="i" :value="o.optionText">{{ o.optionText }}（分值：{{ o.score || (i+1) }}）</el-radio>
            </el-radio-group>
          </div>
          <!-- 评分多选 -->
          <div v-else-if="previewQType === 'rating_checkbox'" class="preview-rcb">
            <el-checkbox-group v-model="previewCheckValues">
              <el-checkbox v-for="(o,i) in previewOptions" :key="i" :value="o.optionText">{{ o.optionText }}（分值：{{ o.score || (i+1) }}）</el-checkbox>
            </el-checkbox-group>
          </div>
          <!-- 矩阵量表 -->
          <div v-else-if="previewQType === 'matrix'" class="preview-matrix">
            <table class="mtx-tbl">
              <thead><tr><th></th><th v-for="o in previewMatrixHeader" :key="o._id">{{ o.optionText || '?' }}</th></tr></thead>
              <tbody>
                <tr v-for="r in previewMatrixRows" :key="r._id">
                  <td class="rl-cell">{{ (r.labels || []).join(' / ') }}</td>
                  <td v-for="o in previewMatrixHeader" :key="o._id + '-' + r._id" class="rd-cell"><span class="rad-dot"></span></td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div class="empty-canvas" v-else>
        <p>请从左侧选择题型添加题目</p>
      </div>

      <!-- *标题 -->
      <div class="edit-section" v-if="currentQuestion">
        <div class="edit-label"><span class="required">*</span>标题</div>
        <el-input v-model="currentQuestion.title" placeholder="请填写题目内容" />
      </div>

      <!-- 描述 -->
      <div class="edit-section" v-if="currentQuestion && hasDescription(currentQuestion.questionType)">
        <div class="edit-label">描述</div>
        <div class="rich-editor-wrap">
          <div class="re-toolbar">
            <span class="tb-btn" title="粗体"><b>B</b></span>
            <span class="tb-btn" title="斜体"><i>I</i></span>
            <span class="tb-btn" title="下划线"><u>U</u></span>
            <span class="tb-sep"></span>
            <span class="tb-btn" title="无序列表">&#8226;</span>
            <span class="tb-btn" title="有序列表">1.</span>
            <span class="tb-sep"></span>
            <span class="tb-btn" title="链接">&#128279;</span>
            <span class="tb-btn" title="表格">&#9782;</span>
            <span class="tb-sep"></span>
            <span class="tb-btn" title="图片">&#128247;</span>
            <span class="tb-btn" title="视频">&#127916;</span>
            <span class="tb-sep"></span>
            <span class="tb-btn" title="清除格式">&#10006;</span>
          </div>
          <el-input v-model="currentQuestion.description" type="textarea" :rows="4" placeholder="" />
          <div class="re-hint">支持插入换行保留的内容格式</div>
        </div>
        <div class="desc-error" v-if="!currentQuestion.description?.trim()">请输入标题内容！</div>
      </div>

      <!-- 完成编辑 / 取消 -->
      <div class="edit-footer-btns" v-if="currentQuestion">
        <el-button @click="goBack">取消</el-button>
        <el-button type="primary" @click="saveInlineEdit(currentQuestion)">完成编辑</el-button>
      </div>

      <!-- ===== 选择题选项区域 ===== -->
      <template v-if="currentQuestion && ['radio','checkbox','select'].includes(currentQuestion.questionType)">
        <div class="edit-section">
          <div class="edit-label">选项</div>
          <div class="option-hint">单{{ currentQuestion.questionType==='radio'?'选':'多选' }}题/下拉框的选项范围从2到20</div>
          <el-table :data="currentQuestion.options" border size="small" max-height="280">
            <el-table-column label="选项文字" min-width="140">
              <template #default="{ row, $index }">
                <el-input v-model="row.optionText" size="small" :placeholder="$index === currentQuestion.options.length - 1 ? '其他' : `选项${$index+1}`" />
              </template>
            </el-table-column>
            <el-table-column label="选项内容" min-width="100" v-if="currentQuestion.questionType !== 'select'">
              <template #default>编辑</template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ $index }">
                <el-icon class="op-icon" title="删除" @click="removeOption(currentQuestion, $index)"><Close /></el-icon>
                <el-icon class="op-icon" title="上移" @click="moveOption(currentQuestion, $index, -1)" :class="{disabled:$index===0}"><Top /></el-icon>
                <el-icon class="op-icon" title="下移" @click="moveOption(currentQuestion, $index, 1)" :class="{disabled:$index===currentQuestion.options.length-1}"><Bottom /></el-icon>
                <el-icon class="op-icon" title="复制" v-if="currentQuestion.questionType !== 'select'"><CopyDocument /></el-icon>
              </template>
            </el-table-column>
          </el-table>
          <div class="opt-btns">
            <el-button size="small" @click="addOption(currentQuestion)">新增选项</el-button>
            <el-button size="small" @click="openBatchAdd(currentQuestion)">批量增加</el-button>
            <el-button size="small" @click="addOtherOption(currentQuestion)" v-if="!hasOtherOption(currentQuestion) && ['radio','checkbox'].includes(currentQuestion.questionType)">添加【其他】项</el-button>
          </div>
          <div class="desc-error" v-if="optionError">请输入选项内容！</div>
        </div>
      </template>

      <!-- ===== 文件上传配置 ===== -->
      <template v-if="currentQuestion && currentQuestion.questionType === 'upload'">
        <div class="edit-section">
          <div class="edit-label">文件限制</div>
          <div style="display:flex;gap:12px;align-items:center;flex-wrap:wrap">
            <el-select v-model="currentQuestion.config.fileLimit" placeholder="限制上传文件类型" style="width:180px">
              <el-option label="限制上传文件类型" value="limit" />
              <el-option label="不限制" value="all" />
            </el-select>
            <span>大小</span>
            <el-input-number v-model="currentQuestion.config.maxSize" :min="1" :max="100" />
            <span>MB</span>
            <span>数量</span>
            <el-input-number v-model="currentQuestion.config.maxCount" :min="1" :max="20" />
            <span>最多总计上传1GB的文件</span>
          </div>
        </div>
        <div class="edit-section file-types">
          <div class="ft-row"><span class="ft-cat">图片文件</span><el-checkbox-group v-model="currentQuestion.config.imageTypes"><el-checkbox label="全部" /><el-checkbox label="gif" /><el-checkbox label="png" /><el-checkbox label="jpg" /><el-checkbox label="jpeg" /><el-checkbox label="bmp" /></el-checkbox-group></div>
          <div class="ft-row"><span class="ft-cat">文档文件</span><el-checkbox-group v-model="currentQuestion.config.docTypes"><el-checkbox label="全部" /><el-checkbox label="doc" /><el-checkbox label="docx" /><el-checkbox label="pdf" /><el-checkbox label="xls" /><el-checkbox label="xlsx" /><el-checkbox label="ppt" /><el-checkbox label="pptx" /><el-checkbox label="txt" /></el-checkbox-group></div>
          <div class="ft-row"><span class="ft-cat">压缩文件</span><el-checkbox-group v-model="currentQuestion.config.zipTypes"><el-checkbox label="全部" /><el-checkbox label="rar" /><el-checkbox label="zip" /><el-checkbox label="gz" /></el-checkbox-group></div>
          <div class="ft-row"><span class="ft-cat">视频文件</span><el-checkbox-group v-model="currentQuestion.config.videoTypes"><el-checkbox label="全部" /><el-checkbox label="mp4" /><el-checkbox label="m3u8" /><el-checkbox label="flv" /><el-checkbox label="f4v" /><el-checkbox label="webm" /><el-checkbox label="mov" /><el-checkbox label="m4v" /><el-checkbox label="3gp" /><el-checkbox label="avi" /><el-checkbox label="wmv" /></el-checkbox-group></div>
          <div class="ft-row"><span class="ft-cat">音频文件</span><el-checkbox-group v-model="currentQuestion.config.audioTypes"><el-checkbox label="全部" /><el-checkbox label="mp3" /><el-checkbox label="wma" /><el-checkbox label="wav" /><el-checkbox label="amr" /><el-checkbox label="m4a" /></el-checkbox-group></div>
        </div>
      </template>

      <!-- ===== 单项填空配置 ===== -->
      <template v-if="currentQuestion && currentQuestion.questionType === 'single_fill'">
        <div class="edit-section">
          <div class="edit-label">填空属性</div>
          <div class="fill-type-list">
            <div v-for="ft in fillTypes" :key="ft.value" class="fill-type-item" :class="{active: currentQuestion.config.fillType === ft.value}" @click="currentQuestion.config.fillType = ft.value">
              <el-radio :value="ft.value" :model-value="currentQuestion.config.fillType">{{ ft.label }}</el-radio>
              <div v-if="currentQuestion.config.fillType === ft.value && ft.hasRange" class="range-inputs">
                <span>{{ ft.minLabel || '最小字数' }}</span><el-input v-model="currentQuestion.config.minLength" size="small" style="width:70px" />
                <span>{{ ft.maxLabel || '最大字数' }}</span><el-input v-model="currentQuestion.config.maxLength" size="small" style="width:70px" />
              </div>
            </div>
          </div>
        </div>
      </template>

      <!-- ===== 多项填空配置 ===== -->
      <template v-if="currentQuestion && currentQuestion.questionType === 'multi_fill'">
        <div class="edit-section">
          <div class="edit-label">填空符设置</div>
          <el-button size="small" @click="addField(currentQuestion)">插入填空符</el-button>
          <el-button size="small">填空属性设置</el-button>
          <div class="field-hint">填空符用连续3个下划线表示，填空长度取下划线的个数确定。点击按钮可在光标处插入填空符。</div>
        </div>
        <div class="edit-section">
          <div class="multi-fill-fields">
            <div v-for="(f, fi) in (currentQuestion.fields || [])" :key="fi" class="mf-field">
              <span class="mf-label">{{ f.label }}：</span>
              <el-input v-model="f.placeholder" style="width:200px" />
            </div>
          </div>
        </div>
      </template>

      <!-- ===== 量表题配置 ===== -->
      <template v-if="currentQuestion && currentQuestion.questionType === 'scale'">
        <div class="edit-section">
          <div class="edit-label">*选项</div>
          <div style="display:flex;gap:16px;align-items:center;margin-bottom:12px;flex-wrap:wrap">
            <span>量表类型</span>
            <el-select v-model="currentQuestion.config.scaleType" style="width:120px">
              <el-option label="4级量表" value="4" /><el-option label="5级量表" value="5" /><el-option label="7级量表" value="7" /><el-option label="10级量表" value="10" />
            </el-select>
            <span>样式</span>
            <el-radio-group v-model="currentQuestion.config.scaleStyle">
              <el-radio value="number">123</el-radio>
              <el-radio value="star_empty">☆</el-radio>
              <el-radio value="star_full">★</el-radio>
              <el-radio value="thumb">👍</el-radio>
              <el-radio value="circle">○</el-radio>
            </el-radio-group>
            <span>分数</span>
            <el-input-number v-model="currentQuestion.config.maxScore" :min="1" :max="10" size="small" />
          </div>
          <el-table :data="currentQuestion.options" border size="small" max-height="240">
            <el-table-column label="选项文字" min-width="130">
              <template #default="{ row, $index }">
                <el-input v-model="row.optionText" size="small" :placeholder="$index===0?'非常不满意':($index===currentQuestion.options.length-1?'非常满意':`选项${$index+1}`)" />
              </template>
            </el-table-column>
            <el-table-column label="选项内容" width="80"><template #default>编辑</template></el-table-column>
            <el-table-column label="分数" width="85">
              <template #default="{ row }">
                <el-input-number v-model="row.score" :min="0" size="small" controls-position="right" />
              </template>
            </el-table-column>
            <el-table-column label="不记分" width="65" align="center">
              <template #default="{ row }"><el-checkbox v-model="row.noScore" /></template>
            </el-table-column>
            <el-table-column label="操作" width="110" align="center">
              <template #default="{ $index }">
                <el-icon class="op-icon" @click="removeOption(currentQuestion, $index)"><Close /></el-icon>
                <el-icon class="op-icon" @click="moveOption(currentQuestion, $index, -1)" :class="{disabled:$index===0}"><Top /></el-icon>
                <el-icon class="op-icon" @click="moveOption(currentQuestion, $index, 1)" :class="{disabled:$index===currentQuestion.options.length-1}"><Bottom /></el-icon>
              </template>
            </el-table-column>
          </el-table>
          <div class="opt-btns">
            <el-button size="small" @click="addOption(currentQuestion)">新增选项</el-button>
            <el-button size="small" @click="openBatchAdd(currentQuestion)">批量增加</el-button>
          </div>
        </div>
      </template>

      <!-- ===== 评分单选/评分多选 配置 ===== -->
      <template v-if="currentQuestion && ['rating_radio','rating_checkbox'].includes(currentQuestion.questionType)">
        <div class="edit-section">
          <div class="edit-label">*选项</div>
          <el-table :data="currentQuestion.options" border size="small" max-height="260">
            <el-table-column label="选项文字" min-width="130">
              <template #default="{ row, $index }">
                <el-input v-model="row.optionText" size="small" :placeholder="`选项${$index+1}`" />
              </template>
            </el-table-column>
            <el-table-column label="选项内容" width="80"><template #default>编辑</template></el-table-column>
            <el-table-column label="分数" width="85">
              <template #default="{ row, $index }">
                <el-input-number v-model="row.score" :min="0" size="small" controls-position="right" :model-value="$index+1" @change="(val)=>row.score=val" />
              </template>
            </el-table-column>
            <el-table-column label="不记分" width="65" align="center">
              <template #default="{ row }"><el-checkbox v-model="row.noScore" /></template>
            </el-table-column>
            <el-table-column label="操作" width="110" align="center">
              <template #default="{ $index }">
                <el-icon class="op-icon" @click="removeOption(currentQuestion, $index)"><Close /></el-icon>
                <el-icon class="op-icon" @click="moveOption(currentQuestion, $index, -1)" :class="{disabled:$index===0}"><Top /></el-icon>
                <el-icon class="op-icon" @click="moveOption(currentQuestion, $index, 1)" :class="{disabled:$index===currentQuestion.options.length-1}"><Bottom /></el-icon>
              </template>
            </el-table-column>
          </el-table>
          <div class="opt-btns">
            <el-button size="small" @click="addOption(currentQuestion)">新增选项</el-button>
            <el-button size="small" @click="openBatchAdd(currentQuestion)">批量增加</el-button>
          </div>
        </div>
      </template>

      <!-- ===== 矩阵量表配置 ===== -->
      <template v-if="currentQuestion && currentQuestion.questionType === 'matrix'">
        <div class="edit-section">
          <div class="edit-label">*选项</div>
          <div style="display:flex;gap:12px;align-items:center;margin-bottom:10px;flex-wrap:wrap">
            <span>量表类型</span>
            <el-select v-model="currentQuestion.config.scaleType" style="width:110px">
              <el-option label="4级量表" value="4" /><el-option label="5级量表" value="5" />
            </el-select>
            <span>样式</span>
            <el-radio-group v-model="currentQuestion.config.scaleStyle">
              <el-radio value="number">123</el-radio><el-radio value="star_empty">☆</el-radio><el-radio value="star_full">★</el-radio><el-radio value="thumb">👍</el-radio><el-radio value="circle">○</el-radio>
            </el-radio-group>
          </div>
          <table class="matrix-preview-table" v-if="(currentQuestion.matrixRows||[]).length && (currentQuestion.options||[]).length">
            <thead><tr><th></th><th v-for="o in nonOtherOptions(currentQuestion)" :key="o._id">{{ o.optionText || '?' }}</th></tr></thead>
            <tbody>
              <tr v-for="mr in (currentQuestion.matrixRows||[])" :key="mr._id">
                <td class="row-label-cell">{{ mr.labels.join(' / ') }}</td>
                <td v-for="o in nonOtherOptions(currentQuestion)" :key="o._id" class="cell-radio"><span class="radio-dot"></span></td>
              </tr>
            </tbody>
          </table>
          <div class="matrix-rows-edit">
            <div class="cfg-label" style="margin-bottom:6px">行标题</div>
            <div v-for="(mr, mi) in (currentQuestion.matrixRows||[])" :key="mi" class="matrix-row-item">
              <div class="mri-labels">
                <span v-for="l in mr.labels" :key="l" class="mri-label-tag">{{ l }}</span>
              </div>
              <div class="mri-options">
                <div v-for="(oi, oiIdx) in nonOtherOptions(currentQuestion)" :key="oi._id" class="mri-opt-row">
                  <el-input v-model="oi.optionText" size="small" style="width:110px" :placeholder="oiIdx===0?'非常不满意':'选项'+(oiIdx+1)" />
                  <span class="mri-opt-content">编辑</span>
                  <el-input-number v-model="oi.score" :min="0" size="small" controls-position="right" style="width:75px" :model-value="oiIdx+1" @change="(val)=>oi.score=val" />
                  <el-checkbox v-model="oi.noScore">不记分</el-checkbox>
                  <div class="mri-op-actions">
                    <el-icon class="op-icon-sm" @click="removeMatrixOption(currentQuestion, mi, oiIdx)"><Close /></el-icon>
                    <el-icon class="op-icon-sm" @click="moveMatrixOption(currentQuestion, mi, oiIdx, -1)"><Top /></el-icon>
                    <el-icon class="op-icon-sm" @click="moveMatrixOption(currentQuestion, mi, oiIdx, 1)"><Bottom /></el-icon>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="opt-btns">
            <el-button size="small" @click="addMatrixRow(currentQuestion)">新增选项</el-button>
            <el-button size="small" @click="openBatchAdd(currentQuestion)">批量增加</el-button>
          </div>
        </div>
      </template>

      <!-- 底部确定/取消 -->
      <div class="footer-btns" v-if="currentQuestion">
        <el-button @click="goBack">取消</el-button>
        <el-button type="primary" @click="handleFinish">确定</el-button>
      </div>
    </div>

    <!-- 批量增加选项弹窗 -->
    <el-dialog v-model="batchAddVisible" title="批量增加选项" width="420px" append-to-body destroy-on-close>
      <p style="color:#666;font-size:13px;margin-bottom:12px">每行代表一个选项，可以添加多个选项</p>
      <el-input v-model="batchAddText" type="textarea" :rows="8" placeholder="选项1&#10;选项2&#10;选项3&#10;选项4" />
      <template #footer>
        <el-button @click="batchAddVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchAdd">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Delete, Top, Bottom, CopyDocument, Close, UploadFilled } from '@element-plus/icons-vue'
import {
  saveForm, updateForm, listQuestions, saveQuestion, updateQuestion,
  deleteQuestion, saveOptionsBatch, listOptions
} from '@/api/institution'

const route = useRoute()
const router = useRouter()

// ---- 表单数据 ----
const formId = ref(Number(route.query.formId) || 0)
const formName = ref(route.query.formName || '')
const mode = ref(route.query.mode || 'add')
const questions = ref([])
let idCounter = 1000

// ---- 当前操作的题目索引（始终指向当前这一道） ----
const activeIndex = ref(0)

// ---- 当前正在编辑的题目（始终只有一道在界面上） ----
const currentQuestion = computed(() => questions.value[activeIndex.value] || null)
const isFirstQuestion = computed(() => activeIndex.value <= 0)
const isLastQuestion = computed(() => activeIndex.value >= questions.value.length - 1)

// ---- 预览区计算属性（编译期模板渲染，确保 el-radio/el-checkbox/el-select 等真实组件） ----
const previewQType = computed(() => currentQuestion.value?.questionType || '')
const uploadMaxSize = computed(() => (currentQuestion.value?.config && currentQuestion.value.config.maxSize) || 4)
const previewOptions = computed(() => {
  const opts = (currentQuestion.value?.options || []).filter(o => o && !o.isOther && o.optionText && o.optionText.trim())
  return opts.length ? opts.slice(0, 4) : [
    { optionText: '选项1' }, { optionText: '选项2' }, { optionText: '选项3' }, { optionText: '选项4' }
  ]
})
const previewFields = computed(() => currentQuestion.value?.fields || [{ label: '姓名' }, { label: '年龄' }, { label: '电话' }])
const previewScaleRows = computed(() => {
  const opts = currentQuestion.value?.options || []
  return opts.length ? [opts[0], opts[opts.length - 1]] : []
})
const previewMatrixHeader = computed(() => (currentQuestion.value?.options || []).filter(o => !o.isOther))
const previewMatrixRows = computed(() => currentQuestion.value?.matrixRows || [])

// 预览区交互状态（让单选/多选在预览时可真正点选，不影响最终保存）
const previewRadioValue = ref('')
const previewCheckValues = ref([])

// 选项为空时的错误提示
const optionError = ref(false)

// ---- 题型定义 ----
const typeGroups = [
  {
    name: '选择题',
    items: [
      { type: 'radio', label: '单选' },
      { type: 'checkbox', label: '多选' },
      { type: 'select', label: '下拉框' },
      { type: 'upload', label: '文件上传' }
    ]
  },
  {
    name: '填空题',
    items: [
      { type: 'single_fill', label: '单项填空' },
      { type: 'multi_fill', label: '多项填空' }
    ]
  },
  {
    name: '评分题',
    items: [
      { type: 'scale', label: '量表题' },
      { type: 'rating_radio', label: '评分单选' },
      { type: 'rating_checkbox', label: '评分多选' },
      { type: 'matrix', label: '矩阵量表' }
    ]
  }
]

// ---- 填空属性类型 ----
const fillTypes = [
  { value: 'text', label: '文本', hasRange: true, minLabel: '最小字数', maxLabel: '最大字数' },
  { value: 'integer', label: '整数', hasRange: true, minLabel: '最小值', maxLabel: '最大值' },
  { value: 'date', label: '日期', hasRange: false },
  { value: 'phone', label: '手机', hasRange: false },
  { value: 'email', label: '邮箱', hasRange: false },
  { value: 'region', label: '省市区', hasRange: false },
  { value: 'idcard', label: '身份证号', hasRange: false }
]

// ---- 批量增加 ----
const batchAddVisible = ref(false)
const batchAddText = ref('')
let batchTargetQuestion = null

// ---- 工具方法 ----
const hasDescription = (type) => {
  return ['radio','checkbox','select','upload','single_fill','multi_fill','scale','rating_radio','rating_checkbox','matrix'].includes(type)
}

const hasOtherOption = (q) => {
  return (q.options || []).some(o => o.isOther)
}

const nonOtherOptions = (q) => {
  return (q.options || []).filter(o => !o.isOther)
}

/**
 * 切换题型：替换当前题目的类型配置（不新增题目）
 * - 如果还没有题目，自动创建一道
 * - 如果已有题目，只替换类型相关的 config/options/fields，保留标题和描述
 */
const switchType = (typeItem) => {
  const defaultConfig = getDefaultConfig(typeItem.type)

  if (questions.value.length === 0) {
    questions.value.push({
      _localId: ++idCounter,
      questionId: null,
      questionType: typeItem.type,
      title: typeItem.label,
      description: '',
      required: false,
      sortOrder: 0,
      config: defaultConfig.config,
      options: defaultConfig.options,
      fields: defaultConfig.fields || [],
      matrixRows: defaultConfig.matrixRows || []
    })
    activeIndex.value = 0
  } else {
    const q = questions.value[activeIndex.value]
    q.questionType = typeItem.type
    q.config = defaultConfig.config
    q.options = defaultConfig.options
    q.fields = defaultConfig.fields || []
    q.matrixRows = defaultConfig.matrixRows || []
    if (!q.title || q.title.startsWith('单选') || q.title.startsWith('多选') || q.title.startsWith('下拉框') ||
        q.title.startsWith('文件上传') || q.title.startsWith('单项填空') || q.title.startsWith('多项填空') ||
        q.title.startsWith('量表') || q.title.startsWith('评分') || q.title.startsWith('矩阵')) {
      q.title = typeItem.label
    }
  }
  optionError.value = false
}

const getDefaultConfig = (type) => {
  switch (type) {
    case 'radio':
    case 'checkbox':
      return {
        config: {},
        options: [
          { optionText: '选项1', optionValue: '', score: 0, noScore: false, isOther: false },
          { optionText: '选项2', optionValue: '', score: 0, noScore: false, isOther: false },
          { optionText: '选项3', optionValue: '', score: 0, noScore: false, isOther: false },
          { optionText: '选项4', optionValue: '', score: 0, noScore: false, isOther: false }
        ]
      }
    case 'select':
      return {
        config: {},
        options: [
          { optionText: '选项1', optionValue: '' },
          { optionText: '选项2', optionValue: '' },
          { optionText: '选项3', optionValue: '' },
          { optionText: '选项4', optionValue: '' }
        ]
      }
    case 'upload':
      return {
        config: { fileLimit: 'limit', maxSize: 4, maxCount: 1, imageTypes: [], docTypes: [], zipTypes: [], videoTypes: [], audioTypes: [] },
        options: []
      }
    case 'single_fill':
      return { config: { fillType: 'text', minLength: '', maxLength: '' }, options: [] }
    case 'multi_fill':
      return { config: {}, options: [], fields: [{ label: '姓名', placeholder: '' }, { label: '年龄', placeholder: '' }, { label: '电话', placeholder: '' }] }
    case 'scale':
      return {
        config: { scaleType: '4', scaleStyle: 'number', maxScore: 5 },
        options: [
          { optionText: '非常不满意', score: 1, noScore: false },
          { optionText: '2', score: 2, noScore: false },
          { optionText: '3', score: 3, noScore: false },
          { optionText: '非常满意', score: 4, noScore: false }
        ]
      }
    case 'rating_radio':
    case 'rating_checkbox':
      return {
        config: {},
        options: [
          { optionText: '选项1', score: 1, noScore: false },
          { optionText: '选项2', score: 2, noScore: false },
          { optionText: '选项3', score: 3, noScore: false },
          { optionText: '选项4', score: 4, noScore: false }
        ]
      }
    case 'matrix':
      return {
        config: { scaleType: '4', scaleStyle: 'number', maxScore: 5 },
        options: [
          { optionText: '非常不满意', score: 1, noScore: false },
          { optionText: '2', score: 2, noScore: false },
          { optionText: '3', score: 3, noScore: false },
          { optionText: '非常满意', score: 4, noScore: false }
        ],
        matrixRows: [{ _id: Date.now(), labels: ['外观', '功能'] }]
      }
    default:
      return { config: {}, options: [] }
  }
}

// ---- 删除/移动/复制当前题目 ----
const removeCurrentQuestion = () => {
  if (!currentQuestion.value) return
  questions.value.splice(activeIndex.value, 1)
  if (activeIndex.value >= questions.value.length) {
    activeIndex.value = Math.max(0, questions.value.length - 1)
  }
  optionError.value = false
}

const moveCurrent = (dir) => {
  const ni = activeIndex.value + dir
  if (ni < 0 || ni >= questions.value.length) return
  const tmp = questions.value[activeIndex.value]
  questions.value[activeIndex.value] = questions.value[ni]
  questions.value[ni] = tmp
  activeIndex.value = ni
}

const copyCurrent = () => {
  if (!currentQuestion.value) return
  const copy = JSON.parse(JSON.stringify(currentQuestion.value))
  copy._localId = ++idCounter
  copy.questionId = null
  copy.title = copy.title + ' (副本)'
  questions.value.splice(activeIndex.value + 1, 0, copy)
  activeIndex.value = activeIndex.value + 1
}

// ---- 选项操作 ----
const addOption = (q) => {
  const idx = (q.options || []).length + 1
  if (!q.options) q.options = []
  q.options.push({ optionText: `选项${idx}`, optionValue: '', score: idx, noScore: false, isOther: false })
  optionError.value = false
}
const addOtherOption = (q) => {
  if (!q.options) q.options = []
  q.options.push({ optionText: '其他', optionValue: '', score: 0, noScore: false, isOther: true })
}
const removeOption = (q, idx) => {
  q.options.splice(idx, 1)
  checkOptionError(q)
}
const moveOption = (q, idx, dir) => {
  const ni = idx + dir
  if (ni < 0 || ni >= q.options.length) return
  const tmp = q.options[idx]; q.options[idx] = q.options[ni]; q.options[ni] = tmp
}

// 批量增加
const openBatchAdd = (q) => {
  batchTargetQuestion = q
  batchAddText.value = ''
  batchAddVisible.value = true
}
const confirmBatchAdd = () => {
  if (!batchTargetQuestion) return
  const lines = batchAddText.value.split('\n').map(l => l.trim()).filter(Boolean)
  for (const l of lines) {
    batchTargetQuestion.options.push({ optionText: l, optionValue: '', score: 0, noScore: false, isOther: false })
  }
  batchAddVisible.value = false
  batchAddText.value = ''
  batchTargetQuestion = null
  optionError.value = false
}

// ---- 多项填空 ----
const addField = (q) => {
  if (!q.fields) q.fields = []
  q.fields.push({ label: '字段' + (q.fields.length + 1), placeholder: '' })
}

// ---- 矩阵量表 ----
const addMatrixRow = (q) => {
  if (!q.matrixRows) q.matrixRows = []
  q.matrixRows.push({ _id: Date.now() + Math.random(), labels: ['新行标题'] })
}
const removeMatrixOption = (q, rowIdx, optIdx) => {}
const moveMatrixOption = (q, rowIdx, optIdx, dir) => {}

// 选项校验：选择题类存在空选项时提示
const checkOptionError = (q) => {
  if (['radio','checkbox','select','scale','rating_radio','rating_checkbox','matrix'].includes(q.questionType)) {
    optionError.value = (q.options || []).some(o => !o.optionText?.trim())
  } else {
    optionError.value = false
  }
}

// ---- 完成编辑（校验当前题） ----
const saveInlineEdit = (q) => {
  if (!q.title?.trim()) { ElMessage.warning('请输入标题'); return }
  if (['radio','checkbox','select','scale','rating_radio','rating_checkbox','matrix'].includes(q.questionType)) {
    if ((q.options || []).length < 2) { ElMessage.warning('至少需要2个选项'); return }
    const emptyOpt = q.options.find(o => !o.optionText?.trim())
    if (emptyOpt) { optionError.value = true; ElMessage.warning('请输入选项内容！'); return }
  }
  optionError.value = false
  ElMessage.success('题目编辑完成')
}

// ---- 保存整个表单到后端 ----
const handleFinish = async () => {
  if (!formName.value.trim()) { ElMessage.warning('请输入表单名称'); return }
  if (!questions.value.length) { ElMessage.warning('请先添加题目'); return }

  for (const q of questions.value) {
    if (!q.title?.trim()) { ElMessage.warning('存在未填写标题的题目'); return }
    if (['radio','checkbox','select','scale','rating_radio','rating_checkbox','matrix'].includes(q.questionType)) {
      if ((q.options || []).length < 2) { ElMessage.warning('每道题至少需要2个选项'); return }
      if (q.options.some(o => !o.optionText?.trim())) { ElMessage.warning('存在未填写内容的选项'); return }
    }
  }

  try {
    let fid = formId.value
    if (mode.value === 'add' || !fid) {
      const res = await saveForm({ formName: formName.value, relatedObjects: [], creatorName: '管理员' })
      fid = res.data?.formId
      formId.value = fid
      mode.value = 'edit'
    } else {
      await updateForm(fid, { formName: formName.value, relatedObjects: [] })
    }

    for (let i = 0; i < questions.value.length; i++) {
      const q = questions.value[i]
      const qData = {
        formId: fid,
        questionType: q.questionType,
        title: q.title,
        description: q.description || '',
        required: q.required ? 1 : 0,
        sortOrder: i,
        config: q.config || {}
      }

      let qid = q.questionId
      if (qid) {
        await updateQuestion(qid, qData)
      } else {
        const res = await saveQuestion(qData)
        qid = res.data?.questionId
        q.questionId = qid
      }

      if (q.options && q.options.length && ['radio','checkbox','select','scale','rating_radio','rating_checkbox','matrix'].includes(q.questionType)) {
        await saveOptionsBatch({ questionId: qid, options: q.options.map((o, oi) => ({
          optionText: o.optionText || '',
          optionValue: o.optionValue || '',
          score: o.score || 0,
          noScore: o.noScore ? 1 : 0,
          isOther: o.isOther ? 1 : 0,
          rowLabel: o.rowLabel || '',
          sortOrder: oi
        }))})
      }
    }

    ElMessage.success('表单保存成功')
    router.back()
  } catch (e) {
    console.error(e)
    ElMessage.error('保存失败: ' + (e.message || ''))
  }
}

const goBack = () => router.back()

// ---- 加载已有表单数据 ----
const loadFormData = async () => {
  if (!formId.value) return
  try {
    const res = await listQuestions({ formId: formId.value })
    const records = res.data?.records || []
    questions.value = records.map(r => {
      let parsedConfig = {}
      if (r.config) {
        try { parsedConfig = typeof r.config === 'string' ? JSON.parse(r.config) : r.config } catch { parsedConfig = {} }
      }
      return {
        _localId: ++idCounter,
        questionId: r.question_id,
        questionType: r.question_type,
        title: r.title,
        description: r.description || '',
        required: !!r.required,
        sortOrder: r.sort_order,
        config: parsedConfig,
        options: [],
        fields: [],
        matrixRows: []
      }
    })

    for (const q of questions.value) {
      if (['radio','checkbox','select','scale','rating_radio','rating_checkbox','matrix'].includes(q.questionType) && q.questionId) {
        try {
          const optRes = await listOptions({ questionId: q.questionId })
          q.options = (optRes.data?.records || []).map(o => ({
            optionText: o.option_text,
            optionValue: o.option_value,
            score: o.score || 0,
            noScore: !!o.no_score,
            isOther: !!o.is_other,
            rowLabel: o.row_label || ''
          }))
        } catch (e2) { /* ignore */ }
      }
    }
    activeIndex.value = 0
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  if (mode.value === 'edit' && formId.value) {
    loadFormData()
  } else {
    // 新建模式：自动创建一道默认单选题
    switchType({ type: 'radio', label: '单选' })
  }
})
</script>

<style scoped>
.form-builder { display: flex; height: calc(100vh - 84px); background: #f5f5f5; }

/* 左侧题型 */
.type-sidebar {
  width: 140px; background: #fff; border-right: 1px solid #e8e8e8;
  padding: 16px 0; overflow-y: auto; flex-shrink: 0;
}
.type-group { margin-bottom: 20px; }
.group-title {
  font-size: 13px; color: #999; padding: 0 16px; margin-bottom: 8px;
  font-weight: 600;
}
.type-item {
  padding: 8px 24px; font-size: 14px; cursor: pointer;
  transition: background 0.15s; color: #333;
}
.type-item:hover { background: #ecf5ff; color: #409eff; }
.type-item.active { background: #409eff; color: #fff; font-weight: 600; }

/* 右侧画布 */
.canvas-area {
  flex: 1; overflow-y: auto; padding: 24px 32px;
}
.form-name-row { margin-bottom: 24px; }

/* 题目卡片 */
.question-card {
  background: #fff; border-radius: 6px; padding: 16px 20px;
  border: 1px solid #ebeef5; box-shadow: 0 1px 4px rgba(0,0,0,0.04);
  margin-bottom: 20px;
}
.q-header { display: flex; align-items: center; gap: 8px; }
.q-index { font-weight: 600; color: #333; font-size: 15px; }
.q-title { font-size: 15px; color: #333; flex: 1; }
.q-actions { display: flex; gap: 8px; color: #999; font-size: 16px; }
.q-actions .el-icon { cursor: pointer; }
.q-actions .el-icon:hover { color: #409eff; }
.q-actions .disabled { color: #ccc; cursor: not-allowed; }

/* 预览 */
.q-preview { padding-left: 28px; color: #666; font-size: 14px; margin-top: 12px; }
.preview-single, .preview-multi, .preview-rr, .preview-rcb { display: flex; flex-direction: column; gap: 8px; }
.preview-upload { display: flex; justify-content: flex-start; }
.preview-select-wrap { padding: 8px 0; }
.preview-multi-fill .pmf-row { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.pmf-lbl { color: #666; white-space: nowrap; }
.preview-scale .ps-row { display: flex; align-items: center; gap: 12px; padding: 4px 0; }
.ps-stars { letter-spacing: 2px; }

/* 矩阵预览 */
.preview-matrix { overflow-x: auto; }
.mtx-tbl { border-collapse: collapse; width: 100%; font-size: 13px; }
.mtx-tbl th, .mtx-tbl td { border: 1px solid #eee; padding: 6px 10px; text-align: center; }
.rl-cell { text-align: left !important; font-weight: 500; background: #fafafa; }
.rd-cell { width: 50px; }
.rad-dot { display: inline-block; width: 14px; height: 14px; border-radius: 50%; border: 1px solid #dcdfe6; }

/* 编辑区 */
.edit-section { margin-bottom: 20px; background: #fff; border-radius: 6px; padding: 16px 20px; border: 1px solid #ebeef5; }
.edit-label { font-size: 14px; font-weight: 500; margin-bottom: 10px; color: #333; }
.edit-label .required { color: #f56c6c; margin-right: 2px; }
.option-hint { font-size: 12px; color: #999; margin-bottom: 8px; }
.opt-btns { display: flex; gap: 8px; margin-top: 10px; }
.op-icon { cursor: pointer; color: #999; font-size: 14px; margin-right: 6px; }
.op-icon:hover { color: #f56c6c; }
.op-icon.disabled { color: #ccc; cursor: not-allowed; }
.op-icon-sm { cursor: pointer; color: #999; font-size: 12px; margin-left: 4px; }

/* 富文本编辑器占位 */
.rich-editor-wrap { border: 1px solid #dcdfe6; border-radius: 4px; overflow: hidden; }
.re-toolbar {
  display: flex; align-items: center; gap: 4px; padding: 6px 10px;
  border-bottom: 1px solid #dcdfe6; background: #fafafa; flex-wrap: wrap;
}
.tb-btn {
  padding: 2px 6px; cursor: pointer; font-size: 13px; color: #666;
  border-radius: 3px; line-height: 20px;
}
.tb-btn:hover { background: #e8e8e8; color: #333; }
.tb-sep { width: 1px; height: 16px; background: #ddd; margin: 0 4px; }
.re-toolbar :deep(.el-textarea__inner) { border: none; box-shadow: none; padding: 10px; }
.re-hint { font-size: 12px; color: #bbb; padding: 4px 10px; background: #fafafa; border-top: 1px solid #eee; }
.desc-error { color: #f56c6c; font-size: 12px; margin-top: 4px; }

/* 完成编辑按钮区 */
.edit-footer-btns {
  display: flex; justify-content: flex-end; gap: 10px;
  margin: -4px 0 20px;
}

/* 文件类型 */
.file-types .ft-row { display: flex; align-items: center; margin-bottom: 8px; gap: 12px; }
.ft-cat { width: 64px; font-size: 13px; color: #666; flex-shrink: 0; }

/* 填空属性 */
.fill-type-list { display: flex; flex-direction: column; gap: 6px; }
.fill-type-item { display: flex; align-items: center; gap: 8px; padding: 6px 10px; border-radius: 4px; cursor: pointer; }
.fill-type-item.active { background: #ecf5ff; }
.range-inputs { display: flex; gap: 6px; align-items: center; margin-left: 16px; font-size: 13px; color: #666; }

/* 多项填空 */
.multi-fill-fields { display: flex; flex-direction: column; gap: 8px; }
.mf-field { display: flex; align-items: center; gap: 8px; }
.mf-label { font-size: 14px; color: #333; min-width: 40px; }
.field-hint { font-size: 12px; color: #999; margin-top: 8px; line-height: 1.6; padding: 8px 12px; background: #fafafa; border-radius: 4px; }

/* 矩阵量表 */
.matrix-preview-table { width: 100%; border-collapse: collapse; margin-bottom: 16px; font-size: 13px; }
.matrix-preview-table th, .matrix-preview-table td { border: 1px solid #ddd; padding: 6px 10px; text-align: center; }
.matrix-preview-table .row-label-cell { text-align: left; background: #fafafa; font-weight: 500; }
.matrix-preview-table .cell-radio { width: 44px; }
.matrix-preview-table .radio-dot { display: inline-block; width: 14px; height: 14px; border-radius: 50%; border: 1px solid #ccc; }
.matrix-rows-edit { margin-top: 12px; }
.matrix-row-item { margin-bottom: 16px; }
.mri-labels { display: flex; gap: 6px; margin-bottom: 8px; }
.mri-label-tag { background: #f0f0f0; padding: 2px 10px; border-radius: 3px; font-size: 13px; }
.mri-opt-row { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.mri-opt-content { font-size: 12px; color: #999; min-width: 36px; }
.mri-op-actions { display: flex; gap: 2px; }

.empty-canvas {
  display: flex; align-items: center; justify-content: center;
  height: 200px; color: #999; font-size: 15px; background: #fff;
  border-radius: 6px; border: 1px dashed #dcdfe6; margin-bottom: 20px;
}
.footer-btns {
  display: flex; justify-content: flex-end; gap: 10px;
  margin-top: 10px; padding-top: 20px; border-top: 1px solid #eee;
}
</style>
