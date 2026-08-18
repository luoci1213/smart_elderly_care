s = open('ElderlyArchiveView.vue', encoding='utf-8').read()

# ---- fetchData：把 TODO 注释块替换为后端加载调用 ----
old1 = """   // TODO: 加载已上传的文档列表（根据后端接口调整）
    // const docRes = await request.get('/web/institution/elder-archive/list', { params: { elderlyId: id } })
    // if (docRes.data) { ... }"""
new1 = """    // 加载该老人已上传的档案文件（来自 res_elder_file 表）
    await loadArchiveFiles(id)"""
assert old1 in s, "fetchData old not found!\n实际片段:\n" + s[s.find('TODO'):s.find('TODO')+200]
s = s.replace(old1, new1)

# ---- confirmUpload：替换上传逻辑为新的档案上传接口 ----
old2 = """      const res = await uploadFile(f.raw)
      // 后端返回的 URL（通常是完整路径或相对路径）
      const fileUrl = res.data || res.url || ''
      newFiles.push({ name: f.name, url: fileUrl })
      console.log('[ElderArchive] 文件上传成功:', f.name, '→', fileUrl)"""
new2 = """      const res = await uploadElderArchive(f.raw, elderlyId, currentDoc.value.docKey)
      const rec = res.data || {}
      newFiles.push({ id: rec.id, name: rec.fileName || f.name, url: rec.fileUrl })
      console.log('[ElderArchive] 文件上传成功:', rec.fileName, '->', rec.fileUrl)"""
assert old2 in s, "confirmUpload old not found!\n实际片段:\n" + s[s.find('uploadFile(f.raw)'):s.find('uploadFile(f.raw)')+200]
s = s.replace(old2, new2)

# 确认不再残留 uploadFile 引用
assert 'uploadFile(' not in s, "仍有 uploadFile 残留!"
assert 'loadArchiveFiles(id)' in s, "loadArchiveFiles 未注入!"
assert 'uploadElderArchive(' in s, "uploadElderArchive 未注入!"

open('ElderlyArchiveView.vue', 'w', encoding='utf-8').write(s)
print("OK 精准补丁完成：fetchData + confirmUpload 已对接后端")
