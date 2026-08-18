<template>
  <div class="root-wrapper">
    <!-- 用原生 div 替代 el-container，彻底绕开 EP 布局组件的宽度限制 -->
    <div class="layout-flex">
      <!-- 侧边栏：保留 el-aside（它本身没问题，问题在 el-container） -->
      <el-aside :width="asideWidth + 'px'" class="layout-aside">
        <div class="logo">
          <el-icon size="28" color="#fff"><FirstAidKit /></el-icon>
          <span>智慧养老</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          :default-openeds="openedMenus"
          class="layout-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
          @select="handleSelect"
        >
          <template v-for="menu in menuList" :key="menu.path">
            <!-- 一级：模块（含下级，必为 sub-menu） -->
            <el-sub-menu v-if="menu.type === 'module'" :index="menu.path">
              <template #title>
                <el-icon><component :is="menu.icon" /></el-icon>
                <span>{{ menu.title }}</span>
              </template>
              <template v-for="sub in menu.children" :key="sub.path">
                <!-- 二级：分组（再含三级叶子），次级菜单不显示图标 -->
                <el-sub-menu v-if="sub.type === 'group'" :index="sub.path">
                  <template #title>
                    <span>{{ sub.title }}</span>
                  </template>
                  <el-menu-item v-for="leaf in sub.children" :key="leaf.path" :index="leaf.path">
                    <span>{{ leaf.title }}</span>
                  </el-menu-item>
                </el-sub-menu>
                <!-- 二级：直接叶子，次级菜单不显示图标 -->
                <el-menu-item v-else :index="sub.path">
                  <span>{{ sub.title }}</span>
                </el-menu-item>
              </template>
            </el-sub-menu>

            <!-- 一级：独立叶子 -->
            <el-menu-item v-else :index="menu.path">
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>

      <!-- 右侧区域：原生 div，不用 el-main -->
      <div class="layout-right">
        <header class="layout-header">
          <div class="header-left">
            <template v-if="pageBreadcrumb">
              <el-icon class="menu-icon"><Fold /></el-icon>
              <template v-for="(item, idx) in pageBreadcrumb" :key="idx">
                <span
                  v-if="item.link"
                  class="crumb-link"
                  @click="$router.push(item.link)"
                >{{ item.title }}</span>
                <span v-else class="crumb-current">{{ item.title }}</span>
                <span v-if="idx < route.meta.breadcrumb.length - 1" class="crumb-sep">/</span>
              </template>
            </template>
            <span v-else style="color: #606266; font-size: 14px">{{ route.meta.title || '首页' }}</span>
          </div>
          <div class="header-right">
            <el-avatar :size="36" :src="userStore.userInfo?.avatar || undefined" class="header-avatar">{{ userStore.userInfo?.realName?.charAt(0) || '用' }}</el-avatar>
            <span class="header-name">{{ userStore.userInfo?.realName || '张三' }}</span>
            <span class="header-greeting">{{ greetingText }}</span>
            <span class="header-role">{{ roleName }}</span>
            <el-icon class="logout-icon" @click="handleLogout"><SwitchButton /></el-icon>
          </div>
        </header>

        <main class="layout-main">
          <router-view :key="refreshKey" />
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'
import { FirstAidKit, Fold, SwitchButton } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const refreshKey = ref(0)

const activeMenu = computed(() => route.path)

const pageBreadcrumb = computed(() => {
  const b = route.meta.breadcrumb
  if (!b) return null
  return typeof b === 'function' ? b(route) : b
})

const openedMenus = computed(() => {
  const cur = route.path
  const res = []
  menuList.value.forEach(m => {
    if (m.type === 'module') {
      let inThis = false
      m.children.forEach(sub => {
        if (sub.type === 'group') {
          if (sub.children.some(l => l.path === cur)) { res.push(sub.path); inThis = true }
        } else if (sub.path === cur) {
          inThis = true
        }
      })
      if (inThis) res.push(m.path)
    }
  })
  return res
})

const handleSelect = (index) => {
  if (index === route.path) {
    refreshKey.value++
  }
}

const roleName = computed(() => {
  const map = { institution: '机构端', operation: '运营端', center: '中心端' }
  return map[userStore.role] || '未知'
})

const greetingText = computed(() => {
  const h = new Date().getHours()
  let period, blessing
  if (h >= 5 && h < 9) {
    period = '早上好'
    const arr = [
      '今天也是元气满满的一天，愿你一整天都顺顺利利、开开心心！',
      '早安，新的一天从好心情开始，祝你今天所有的努力都有好回报！',
      '清晨的第一缕阳光送给你，愿你今天精神饱满、诸事皆顺！',
      '一日之计在于晨，愿你今天心情美美的，工作顺顺的，好运连连！',
      '今天也要好好照顾自己，愿你被温柔以待、被幸福包围！'
    ]
    blessing = arr[Math.floor(Math.random() * arr.length)]
  } else if (h >= 9 && h < 12) {
    period = '上午好'
    const arr = [
      '忙碌的上午也别忘了给自己一个微笑，愿你今天事事顺心、步步生花！',
      '今天辛苦啦，记得喝口水歇一歇，愿你上午充实、下午更轻松！',
      '愿你手头的工作都顺顺利利，难题一个个被轻松化解！',
      '你认真工作的样子真好看，愿你今天被好运眷顾、被快乐围绕！',
      '上午时光正好，愿你效率满满、心情舒畅，今天也是值得期待的一天！'
    ]
    blessing = arr[Math.floor(Math.random() * arr.length)]
  } else if (h >= 12 && h < 14) {
    period = '中午好'
    const arr = [
      '该停下来好好吃顿饭啦，愿你午间小憩片刻、满血复活再出发！',
      '中午记得吃饱一点，身体是革命的本钱，愿你吃好喝好、元气满满！',
      '午安，忙了半天辛苦了，愿你午后阳光正好、胃口也正好！',
      '给自己一点喘息的时间，愿你这个中午放松又惬意，下午精神抖擞！',
      '再忙也要好好吃饭，愿你被美食治愈、被生活温柔相待！'
    ]
    blessing = arr[Math.floor(Math.random() * arr.length)]
  } else if (h >= 14 && h < 18) {
    period = '下午好'
    const arr = [
      '下午的时光慢慢走，愿你稳住节奏、保持状态，今天也是收获满满的一天！',
      '午后阳光正好，愿你工作效率高高的、心情美美的，烦恼都靠边站！',
      '坚持一下今天就要胜利收官啦，愿你事事顺心、笑容常在！',
      '午后的你依然闪闪发光，愿今天的每一点努力都变成明天的糖！',
      '下午继续加油，但也要记得起来走走、喝口水，愿你今天轻松又充实！'
    ]
    blessing = arr[Math.floor(Math.random() * arr.length)]
  } else if (h >= 18 && h < 22) {
    period = '晚上好'
    const arr = [
      '忙了一整天辛苦了，愿你卸下疲惫、好好犒劳自己，今晚睡个好觉！',
      '今天的努力已经足够棒了，愿你放下工作、享受属于自己的温柔时光！',
      '下班快乐，愿你今晚有热乎的饭菜、喜欢的节目，和满满的松弛感！',
      '夜色温柔，愿你卸下所有压力，被轻松和惬意好好包围！',
      '辛苦了一天，记得对自己说声辛苦啦，愿你今晚心安、梦里香甜！'
    ]
    blessing = arr[Math.floor(Math.random() * arr.length)]
  } else {
    period = '夜深了'
    const arr = [
      '这么晚还在忙呀，身体要紧，愿你尽快休息，明天又是崭新的一天！',
      '再重要的事也抵不过你的健康，愿你早点休息、好梦相随！',
      '熬夜伤身哦，再撑一会儿就睡吧，愿你被温柔的晚安轻轻抱住！',
      '这么晚还没歇，辛苦啦，愿你放下手机、闭上眼，一夜好眠到天亮！',
      '夜深人静，记得心疼自己，愿你睡个好觉，明天元气复活！'
    ]
    blessing = arr[Math.floor(Math.random() * arr.length)]
  }
  return `${period}，${blessing}`
})

const roleTagType = computed(() => {
  const map = { institution: 'success', operation: 'primary', center: 'warning' }
  return map[userStore.role] || 'info'
})

const asideWidth = ref(220)

const menuList = computed(() => {
  const role = userStore.role
  const allRoutes = router.getRoutes()
    .filter(r => r.path && r.path !== '/' && r.path !== '/login' && r.meta && r.meta.role === role && !r.meta.hidden)

  const skipPaths = new Set()
  allRoutes.forEach(r => {
    if (r.children && r.children.some(c => c.meta)) {
      const pp = (r.path.startsWith('/') ? r.path : '/' + r.path)
      r.children.filter(c => c.meta).forEach(c => skipPaths.add(pp + '/' + c.path))
    }
  })

  const flat = allRoutes
    .filter(r => { const rp = r.path.startsWith('/') ? r.path : '/' + r.path; return !skipPaths.has(rp) })
    .map(r => ({
      path: r.path.startsWith('/') ? r.path : '/' + r.path,
      title: r.meta.title,
      icon: r.meta.icon,
      module: r.meta.module,
      group: r.meta.group,
      groupIcon: r.meta.groupIcon,
      moduleIcon: r.meta.moduleIcon
    }))

  const order = []
  const moduleIndex = new Map()
  const groupIndex = new Map()

  flat.forEach(m => {
    const top = m.module || m.group
    if (!top) {
      order.push({ type: 'leaf', title: m.title, path: m.path, icon: m.icon })
      return
    }
    let modNode = moduleIndex.get(top)
    if (!modNode) {
      modNode = {
        type: 'module',
        title: top,
        icon: m.moduleIcon || (m.module ? (m.icon || 'Menu') : (m.groupIcon || m.icon || 'Menu')),
        path: 'm_' + top,
        children: []
      }
      moduleIndex.set(top, modNode)
      order.push(modNode)
    }
    if (m.module && m.group) {
      const key = top + '|' + m.group
      let gNode = groupIndex.get(key)
      if (!gNode) {
        gNode = { type: 'group', title: m.group, icon: '', path: 'g_' + key, children: [] }
        groupIndex.set(key, gNode)
        modNode.children.push(gNode)
      }
      gNode.children.push({ type: 'leaf', title: m.title, path: m.path, icon: '' })
    } else {
      modNode.children.push({ type: 'leaf', title: m.title, path: m.path, icon: '' })
    }
  })

  return order
})

const handleLogout = () => {
  ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' }).then(() => {
    userStore.logout()
    router.push('/login')
  })
}
</script>

<style scoped lang="scss">
/* ===== 最外层：强制撑满视口 ===== */
.root-wrapper {
  width: 100vw;
  max-width: none;
  min-width: 0;
  height: 100vh;
  overflow: hidden;
  position: relative;
}

/* ===== flex 容器：替代 el-container ===== */
.layout-flex {
  display: flex;
  flex-direction: row;
  width: 100%;
  height: 100%;
  max-width: none;
  min-width: 0;
  overflow: hidden;
}

/* ===== 侧边栏 ===== */
.layout-aside {
  background-color: #304156;
  flex-shrink: 0 !important;
  overflow-y: auto;
  overflow-x: hidden;
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 18px;
    font-weight: bold;
    border-bottom: 1px solid #1f2d3d;
    span { margin-left: 10px; }
  }
}
.layout-menu {
  border-right: none;
}

/* ===== 右侧区域 ===== */
.layout-right {
  flex: 1 1 0%;
  min-width: 0;
  display: flex;
  flex-direction: column;
  width: calc(100vw - 220px);
  max-width: none;
  overflow: hidden;
}

/* ===== 头部 ===== */
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  z-index: 10;
  flex-shrink: 0;
  height: 56px;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 6px;
  .menu-icon {
    font-size: 18px;
    color: #606266;
    cursor: pointer;
  }
}
.crumb-link {
  color: #409EFF;
  cursor: pointer;
  font-size: 14px;
  &:hover { text-decoration: underline; }
}
.crumb-sep { color: #c0c4cc; font-size: 14px; }
.crumb-current { color: #303133; font-weight: 600; font-size: 14px; }

.header-right {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
  white-space: nowrap;
}
.header-avatar {
  background: #e6a23c;
  color: #fff;
  font-size: 14px;
  flex-shrink: 0;
}
.header-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  display: inline;
}
.header-greeting {
  font-size: 12px;
  color: #67c23a;
  margin-left: 8px;
  display: inline;
}
.header-role {
  font-size: 12px;
  color: #909399;
  background: #f4f4f5;
  padding: 2px 8px;
  border-radius: 10px;
  display: inline-block;
}
.logout-icon {
  font-size: 20px;
  color: #606266;
  cursor: pointer;
  margin-left: 4px;
  &:hover { color: #f56c6c; }
}

/* ===== 主内容区 ===== */
.layout-main {
  flex: 1 1 0%;
  width: 100% !important;
  max-width: none !important;
  min-width: 0 !important;
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
  overflow-x: hidden;
  box-sizing: border-box;
}
</style>

<!-- 全局非scoped：覆盖 Element Plus 可能的全局容器限制 -->
<style>
/* 确保所有 el-container 在本项目里都被干掉后的兜底 */
.el-container.is-vertical,
.el-container {
  width: 100% !important;
  max-width: none !important;
}

/* ===== 侧边栏菜单层级字号递减：一级 > 二级 > 三级 ===== */
/* 一级模块菜单：更大更醒目 */
.layout-menu > .el-sub-menu > .el-sub-menu__title {
  font-size: 15px !important;
  font-weight: 600 !important;
}
/* 模块下的直接叶子（二级）：比一级小 */
.layout-menu > .el-sub-menu > .el-menu-item {
  font-size: 13px !important;
}
/* 二级分组菜单：比一级小 */
.layout-menu .el-sub-menu .el-sub-menu > .el-sub-menu__title {
  font-size: 13px !important;
  font-weight: 400 !important;
}
/* 三级叶子菜单：最小 */
.layout-menu .el-sub-menu .el-sub-menu .el-menu-item {
  font-size: 12px !important;
}
</style>
