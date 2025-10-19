//report/detail.vue
<template>
  <view class="page-container" v-if="detail">
    <view class="summary-card">
      <view class="summary-header">
        <text class="position-name">{{ detail.positionName }} 面试报告</text>
        <view class="overall-score">
          <text class="score-value">{{ detail.overallScore }}</text>
          <text class="score-label">综合得分</text>
        </view>
      </view>
      <view class="summary-content">
        <view class="custom-section">
          <view class="section-line"></view>
          <text class="section-title">总体评价</text>
        </view>
        <text class="evaluation-text">{{ detail.overallEvaluation }}</text>
      </view>
    </view>

    <view class="dimension-card">
       <view class="custom-section">
         <view class="section-line"></view>
         <text class="section-title">维度评分</text>
       </view>
       <view class="dimension-list">
         <view class="dimension-item" v-for="item in detail.dimensionScores" :key="item.dimensionId">
           <view class="item-header">
             <text class="dimension-name">{{ item.dimensionName }}</text>
             <text class="dimension-score">{{ item.score }}分</text>
           </view>
           <u-line-progress :percent="item.score" :show-percent="false" active-color="#2979ff"></u-line-progress>
           <text class="item-evaluation">{{ item.evaluation }}</text>
         </view>
       </view>
    </view>

    <view class="analysis-card">
      <view class="custom-section">
        <view class="section-line"></view>
        <text class="section-title">优势分析</text>
      </view>
      <text class="analysis-text">{{ detail.strengths }}</text>

      <u-gap height="40"></u-gap>

      <view class="custom-section">
        <view class="section-line"></view>
        <text class="section-title">不足分析</text>
      </view>
      <text class="analysis-text">{{ detail.weaknesses }}</text>

      <u-gap height="40"></u-gap>

      <view class="custom-section">
        <view class="section-line"></view>
        <text class="section-title">改进建议</text>
      </view>
      <text class="analysis-text">{{ detail.suggestions }}</text>
    </view>
  </view>
  <view v-else>
    <u-loading-page loading-text="正在加载报告..."></u-loading-page>
  </view>
</template>

<script>
  import { getReportDetail } from '@/api/interview/report';

  export default {
    data() {
      return {
        reportId: null,
        detail: null,
        // lineColor: "#2979ff" // 这个数据现在不再需要了
      };
    },
    onLoad(options) {
      if (options.reportId) {
        this.reportId = options.reportId;
        this.fetchReportDetail();
      } else {
        uni.showToast({
          title: '参数错误',
          icon: 'none'
        });
      }
    },
    methods: {
      fetchReportDetail() {
          // 添加参数验证
          if (!this.reportId) {
            uni.showToast({
              title: 'reportId 参数缺失',
              icon: 'none'
            });
            setTimeout(() => {
              uni.navigateBack();
            }, 1500);
            return;
          }
          
          console.log('请求报告详情，reportId:', this.reportId); // 调试用
          
          getReportDetail(this.reportId).then(res => {
            this.detail = res.data;
          }).catch(err => {
            console.error('获取报告详情失败:', err);
            uni.showToast({
              title: '获取报告详情失败',
              icon: 'none'
            });
            setTimeout(() => {
              uni.navigateBack();
            }, 1500);
          });
        }
    }
  }
</script>

<style lang="scss" scoped>
.page-container {
  background-color: #f7f8fa;
  min-height: 100vh;
  padding: 24rpx;
  box-sizing: border-box;
}

.summary-card, .dimension-card, .analysis-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.summary-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1rpx solid #f0f0f0;
  padding-bottom: 30rpx;
  margin-bottom: 30rpx;

  .position-name { /* ... */ }
  .overall-score { /* ... */ }
}

/* ==================== 新增的自定义标题样式 ==================== */
.custom-section {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx; // 控制标题和下方内容的间距
  
  .section-line {
    width: 8rpx;
    height: 32rpx;
    background-color: #2979ff; // 此处使用原来的lineColor
    border-radius: 4rpx;
    margin-right: 16rpx;
  }
  
  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #303133;
  }
}
/* ========================================================== */

.evaluation-text, .analysis-text {
  display: block;
  // 注意：这里我把margin-top移到了 .custom-section 的 margin-bottom
  // 这样结构更清晰
  font-size: 28rpx;
  color: #606266;
  line-height: 1.7;
}

.dimension-list {
  margin-top: 20rpx;
}

.dimension-item {
  margin-bottom: 40rpx;
  &:last-child {
    margin-bottom: 0;
  }
  .item-header { /* ... */ }
  .item-evaluation { /* ... */ }
}

// 省略部分未改变的样式...
.summary-header .position-name {
  font-size: 36rpx;
  font-weight: bold;
  color: #303133;
  flex: 1;
}

.summary-header .overall-score {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #2979ff;
  margin-left: 20rpx;
  
  .score-value {
    font-size: 48rpx;
    font-weight: bold;
    line-height: 1;
  }
  
  .score-label {
    font-size: 24rpx;
    margin-top: 8rpx;
  }
}

.dimension-item .item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10rpx;
  
  .dimension-name {
    font-size: 30rpx;
    font-weight: 500;
    color: #303133;
  }
  
  .dimension-score {
    font-size: 30rpx;
    font-weight: 500;
    color: #2979ff;
  }
}

.dimension-item .item-evaluation {
  display: block;
  margin-top: 16rpx;
  font-size: 26rpx;
  color: #909399;
  line-height: 1.6;
}
</style>