# 用 glob 通配符定位文件（绕开 MSYS/Windows-native 精确名视图差异）
import glob, os, sys

def find(pat):
    r = glob.glob(pat)
    if not r:
        print("!! 找不到:", pat)
        sys.exit(1)
    return r[0]

vue_path = find('ElderlyArchiveView*.vue')
api_path = find('../../api/institution*.js')
print("vue_path =", repr(vue_path))
print("api_path =", repr(api_path))

vue = open(vue_path, encoding="utf-8").read()

def do_replace(content, old, new, label):
    if old not in content:
        print("!! 未匹配:", label)
        return content
    cnt = content.count(old)
    content = content.replace(old, new)
    print("OK 替换(%d处):" % cnt, label)
    return content

vue = do_replace(
    vue,
    "import { uploadFile } from '@/api/operation'",
    "import { listElderArchive, uploadElderArchive } from '@/api/institution'",
    "import 档案接口"
)

old_local = """// ===== localStorage 持久化（前端缓存，后续替换为后端接口）=====
const ARCHIVE_STORAGE_PREFIX = 'elderly_archive_'

const getStorageKey = () => {
  const id = elderlyInfo.value.elderlyId || route.query.elderlyId
  return id ? `${ARCHIVE_STORAGE_PREFIX}${id}` : null
}

// 从 localStorage 恢复已上传的文件列表
const restoreDocsFromStorage = () => {
  const key = getStorageKey()
  if (!key) return
  try {
    const saved = JSON.parse(localStorage.getItem(key) || '{}')
    if (saved && typeof saved === 'object') {
      docList.value.forEach(d => {
        if (saved[d.docKey]?.length) {
          d.files = saved[d.docKey]
        }
      })
      console.log('[ElderlyArchive] 从本地恢复文档:', Object.keys(saved))
    }
  } catch (e) {
    console.warn('[ElderlyArchive] 恢复本地文档失败:', e)
  }
}

// 保存当前文档列表到 localStorage
const saveDocsToStorage = () => {
  const key = getStorageKey()
  if (!key) return
  try {
    const data = {}
    docList.value.forEach(d => {
      if (d.files?.length) data[d.docKey] = d.files
    })
    localStorage.setItem(key, JSON.stringify(data))
  } catch (e) {
    console.warn('[ElderlyArchive] 保存本地文档失败:', e)
  }
}"""
new_local = """// 从后端加载该老人已上传的全部档案文件，按 docKey 归类填充
const loadArchiveFiles = async (elderlyId) => {
  if (!elderlyId) return
  try {
    const res = await listElderArchive(elderlyId)
    const list = res.data || []
    const map = {}
    list.forEach(f => {
      ;(map[f.docKey] = map[f.docKey] || []).push({
        id: f.id,
        name: f.fileName,
        url: f.fileUrl
      })
    })
    docList.value.forEach(d => {
      d.files = map[d.docKey] || []
    })
    console.log('[ElderlyArchive] 已从后端加载档案文件:', list.length)
  } catch (e) {
    console.error('[ElderlyArchive] 加载档案文件失败:', e)
  }
}"""
vue = do_replace(vue, old_local, new_local, "localStorage -> 后端加载")

old_fetch = """    // 尝试从后端加载完整老人详情（覆盖 query 中的基础数据）
    if (id) {
      const res = await request.get(`/web/institution/elderly/${id}`)
      if (res.data) Object.assign(elderlyInfo.value, res.data)
    }

    // TODO: 加载已上传的文档列表（根据后端接口调整）
    // const docRes = await request.get('/web/institution/elder-archive/list', { params: { elderlyId: id } })
    // if (docRes.data) { ... }"""
new_fetch = """    // 尝试从后端加载完整老人详情（覆盖 query 中的基础数据）
    if (id) {
      try {
        const res = await request.get(`/web/institution/elderly/${id}`)
        if (res.data) Object.assign(elderlyInfo.value, res.data)
      } catch (e) {
        console.warn('[ElderlyArchive] 老人详情接口失败，使用路由参数:', e)
      }
      // 加载该老人已上传的档案文件（来自 res_elder_file 表）
      await loadArchiveFiles(id)
    }"""
vue = do_replace(vue, old_fetch, new_fetch, "fetchData 接后端列表")

old_up = """    const newFiles = []
    // 逐个文件调后端上传接口
    for (const f of uploadFileList.value) {
      if (!f.raw) continue
      const res = await uploadFile(f.raw)
      // 后端返回的 URL（通常是完整路径或相对路径）
      const fileUrl = res.data || res.url || ''
      newFiles.push({ name: f.name, url: fileUrl })
      console.log('[ElderArchive] 文件上传成功:', f.name, '→', fileUrl)
    }"""
new_up = """    const newFiles = []
    // 逐个文件调后端上传接口（携带 elderlyId + docKey，落库到 res_elder_file 表）
    for (const f of uploadFileList.value) {
      if (!f.raw) continue
      const res = await uploadElderArchive(f.raw, elderlyId, currentDoc.value.docKey)
      const rec = res.data || {}
      newFiles.push({ id: rec.id, name: rec.fileName || f.name, url: rec.fileUrl })
      console.log('[ElderlyArchive] 文件上传成功:', rec.fileName, '->', rec.fileUrl)
    }"""
vue = do_replace(vue, old_up, new_up, "confirmUpload 接后端上传")

old_dl = """// ---- 下载（绑定老人ID）----
const handleDownload = async (row) => {
  if (!row.files?.length) {
    ElMessage.warning('暂无文件可下载')
    return
  }
  const elderlyId = elderlyInfo.value.elderlyId
  // TODO: 调用后端下载接口，传入 elderlyId + docKey
  console.log('[ElderlyArchive] 下载文件:', { elderlyId, docKey: row.docKey })
  ElMessage.info('下载功能开发中')
}"""
new_dl = """// ---- 整行下载（单个文件直接下载，多个文件提示逐个点开）----
const handleDownload = (row) => {
  if (!row.files?.length) {
    ElMessage.warning('暂无文件可下载')
    return
  }
  if (row.files.length === 1) {
    doDownload(row.files[0])
  } else {
    ElMessage.info('该档案含多个文件，请点击具体文件预览后下载')
  }
}"""
vue = do_replace(vue, old_dl, new_dl, "handleDownload 改进")

open(vue_path, "w", encoding="utf-8").write(vue)
print("=== ElderArchiveView.vue 修改完成 ===")

api = open(api_path, encoding="utf-8").read()
if "listElderArchive" not in api:
    chunk = """

// ===== 老人档案文件（res_elder_file 表）=====
export const listElderArchive = (elderlyId) =>
  request.get('/web/institution/elder-archive/list', { params: { elderlyId } })

export const uploadElderArchive = (file, elderlyId, docKey) => {
  const fd = new FormData()
  fd.append('file', file)
  fd.append('elderlyId', elderlyId)
  fd.append('docKey', docKey)
  return request.post('/web/institution/elder-archive/upload', fd)
}
"""
    if not api.endswith("\n"):
        api += "\n"
    api += chunk
    open(api_path, "w", encoding="utf-8").write(api)
    print("OK 追加档案接口到 api/institution.js")
else:
    print("!! api/institution.js 已存在档案接口，跳过")
