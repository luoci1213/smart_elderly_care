<template>
  <view class="page">
    <!-- 顶部导航（项目已封装的 app-header 组件） -->
    <app-header title="工作台" :show-back="false" />

    <!-- 主内容区（可滚动） -->
    <scroll-view class="content" scroll-y>
      <!-- 分类区块 -->
      <view class="section" v-for="(cat, ci) in categories" :key="ci">
        <view class="section-title">{{ cat.title }}</view>
        <view class="grid">
          <view
            class="grid-item"
            v-for="(m, mi) in cat.items"
            :key="mi"
            @click="onNav(m.path)"
          >
            <image class="grid-icon" :src="m.icon" mode="aspectFit" />
            <text class="grid-label">{{ m.title }}</text>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      categories: [
        {
          title: '任务管理',
          items: [
            { title: '任务看板', path: '/pages/daily/daily-list', icon: '/static/icons/task-board.svg' }
          ]
        },
        {
          title: '养老护理',
          items: [
            { title: '外出登记', path: '/pages/outing/outing-list', icon: '/static/icons/outing.svg' },
            { title: '洗衣通知', path: '/pages/laundry/laundry-list', icon: '/static/icons/laundry.svg' },
            { title: '老人日常记录', path: '/pages/daily/daily-record', icon: '/static/icons/daily-record.svg' }
          ]
        },
        {
          title: '医护管理',
          items: [
            { title: '用药计划', path: '/pages/medication/medication-list', icon: '/static/icons/medication.svg' },
            { title: '医生查房', path: '/pages/medical/rounds-list', icon: '/static/icons/doctor-round.svg' },
            { title: '护士测量', path: '/pages/vital/vital-list', icon: '/static/icons/nurse-measure.svg' },
            { title: '护理等级评估', path: '/pages/assessment/assessment-list', icon: '/static/icons/assessment.svg' }
          ]
        },
        {
          title: '市场营销',
          items: [
            { title: '潜在客户', path: '/pages/potential/potential-list', icon: '/static/icons/potential-customer.svg' },
            { title: '行政查房', path: '/pages/admin-inspect/admin-inspect-list', icon: '/static/icons/admin-room.svg' },
            { title: '投诉建议', path: '/pages/complaint/complaint-list', icon: '/static/icons/complaint.svg' }
          ]
        },
        {
          title: '审批管理',
          items: [
            { title: '床位变更审批', path: '/pages/bed-change/bed-change-list', icon: '/static/icons/bed-change.svg' },
            { title: '外出申请审批', path: '/pages/outing/outing-return', icon: '/static/icons/outing-approval.svg' },
            { title: '护理等级变更审批', path: '/pages/care-level-change/care-level-change-list', icon: '/static/icons/care-level.svg' }
          ]
        },
        {
          title: '财务管理',
          items: [
            { title: '催收管理', path: '/pages/collection/collection-list', icon: '/static/icons/collection.svg' }
          ]
        }
      ]
    }
  },
  methods: {
    onNav(path) {
      if (path) uni.navigateTo({ url: path })
    }
  }
}
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 50px);
  background: #F8F8F8;
}

.content {
  flex: 1;
  height: 0;
}

/* 分类标题 */
.section-title {
  padding: 24rpx 30rpx 16rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: #333333;
}

/* 网格 */
.grid {
  display: flex;
  flex-wrap: wrap;
  background: #FFFFFF;
  margin: 0 20rpx;
  border-radius: 12rpx;
  padding: 20rpx 10rpx 10rpx;
}
.grid-item {
  width: 33.33%;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx 0 24rpx;
  box-sizing: border-box;
}
.grid-icon {
  width: 88rpx;
  height: 88rpx;
  margin-bottom: 14rpx;
}
.grid-label {
  font-size: 24rpx;
  color: #555555;
  text-align: center;
}

.bottom-space {
  height: 40rpx;
}
</style>
