//interview/interview.vue
<template>
	<view class="page-container">
		<!-- 使用自定义tabs替代u-tabs组件 -->
		<view class="sticky-header">
			<view class="header">
				<view class="custom-tabs">
					<view class="tab-item" :class="{ 'tab-active': currentTab === 0 }" @click="changeTab(0)">
						<text class="tab-text">模拟面试</text>
						<view class="tab-line" v-if="currentTab === 0"></view>
					</view>
					<view class="tab-item" :class="{ 'tab-active': currentTab === 1 }" @click="changeTab(1)">
						<text class="tab-text">面试报告</text>
						<view class="tab-line" v-if="currentTab === 1"></view>
					</view>
				</view>
			</view>
		</view>

		<view class="content">
			<!-- 模拟面试页面 -->
			<view v-show="currentTab === 0" class="tab-content">
				<view class="section-title">
					<image src="../../static/hot.png" class="title-icon"></image>
					<text class="title-text">热门岗位</text>
				</view>
				<view class="position-grid">
					<view class="position-card" v-for="(position, idx) in positions" :key="position.id"
						:class="{'position-card-active': activeIndex === idx}" @click="handleClickPosition(position.id)"
						@touchstart="activeIndex = idx" @touchend="activeIndex = -1">
						<view class="position-name-wrap">
							<text class="position-name">{{position.name}}</text>
						</view>
						<text class="position-desc">点击开始模拟面试</text>
					</view>
				</view>
			</view>

			<!-- 面试报告页面 -->
			<!-- 面试报告页面 - 修正后的模板部分 -->
			<view v-show="currentTab === 1" class="tab-content">
				<view class="report-list" v-if="reports.length > 0">
					<!-- 将 :key="report.id" 改为 :key="report.reportId" -->
					<!-- 将 @click="viewReportDetail(report.id)" 改为 @click="viewReportDetail(report.reportId)" -->
					<view class="report-card" v-for="report in reports" :key="report.reportId"
						@click="viewReportDetail(report.reportId)">
						<view class="card-header">
							<text class="report-position">{{ report.positionName }}</text>
							<text class="report-score">{{ report.overallScore }}分</text>
						</view>
						<view class="card-body">
							<text class="report-time">面试时间：{{ report.createTime }}</text>
						</view>
						<view class="card-footer">
							<text>查看详情</text>
							<text class="arrow-icon">→</text>
						</view>
					</view>
				</view>
				<view v-else class="empty-state">
					<text class="empty-text">暂无面试报告</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import {
		listAll,
		genQuestion
	} from '@/api/interview/position';
	import {
		listReport
	} from '@/api/interview/report';

	export default {
		data() {
			return {
				currentTab: 0,
				activeIndex: -1,
				positions: [],
				reports: [],
			};
		},
		methods: {
			changeTab(index) {
				this.currentTab = index;
				if (this.currentTab === 1 && this.reports.length === 0) {
					this.getReportList();
				}
			},
			getPositions() {
				listAll().then(res => {
					this.positions = res.data;
				}).catch(err => {
					console.error('获取岗位失败:', err);
					uni.showToast({
						title: '获取岗位失败',
						icon: 'none'
					});
				});
			},
			handleClickPosition(positionId) {
				uni.showLoading({
					title: '准备面试中...'
				});
				genQuestion(positionId).then(res => {
					//【修改】将 key 'interviewRecordId' 改为 'interviewRecord'
					uni.setStorageSync("interviewRecord", res.data);
					uni.hideLoading();
					uni.navigateTo({
						url: '/pages/answer/answer'
					});
				}).catch(err => {
					console.error('生成面试题失败:', err);
					uni.hideLoading();
					uni.showToast({
						title: '准备面试失败',
						icon: 'none'
					});
				});
			},
			getReportList() {
				uni.showLoading({
					title: '加载中...'
				});
				listReport().then(res => {
					this.reports = res.data;
					uni.hideLoading();
				}).catch(err => {
					console.error('获取报告失败:', err);
					uni.hideLoading();
					uni.showToast({
						title: '加载报告失败',
						icon: 'none'
					});
				});
			},
			viewReportDetail(reportId) {
				// 添加参数验证
				if (!reportId) {
					uni.showToast({
						title: '报告ID不存在',
						icon: 'none'
					});
					return;
				}

				console.log('传递的reportId:', reportId); // 调试用
				uni.navigateTo({
					url: `/pages/report/detail?reportId=${reportId}`
				});
			}
		},
		onLoad() {
			this.getPositions();
		},
		onShow() {
			if (this.currentTab === 1) {
				this.getReportList();
			}
		}
	}
</script>

<style lang="scss" scoped>
	.page-container {
		min-height: 100vh;
		background-color: #f7f8fa;
	}

	/* 粘性头部 */
	.sticky-header {
		position: sticky;
		top: 0;
		z-index: 99;
	}

	.header {
		background-color: #ffffff;
		border-bottom: 1rpx solid #f0f0f0;
	}

	/* 自定义tabs样式 */
	.custom-tabs {
		display: flex;
		height: 88rpx;

		.tab-item {
			flex: 1;
			display: flex;
			flex-direction: column;
			justify-content: center;
			align-items: center;
			position: relative;
			cursor: pointer;
			transition: all 0.3s ease;

			.tab-text {
				font-size: 34rpx;
				color: #606266;
				transition: color 0.3s ease;
			}

			.tab-line {
				position: absolute;
				bottom: 0;
				width: 80rpx;
				height: 4rpx;
				background-color: #2979ff;
				border-radius: 2rpx;
				animation: slideIn 0.3s ease;
			}

			&.tab-active .tab-text {
				color: #2979ff;
				font-weight: 500;
			}
		}
	}

	@keyframes slideIn {
		0% {
			width: 0;
		}

		100% {
			width: 80rpx;
		}
	}

	/* 内容区域 */
	.content {
		padding: 30rpx;
	}

	.tab-content {
		animation: fadeIn 0.3s ease;
	}

	@keyframes fadeIn {
		0% {
			opacity: 0;
			transform: translateY(20rpx);
		}

		100% {
			opacity: 1;
			transform: translateY(0);
		}
	}

	/* 标题样式 */
	.section-title {
		display: flex;
		align-items: center;
		margin-bottom: 40rpx;

		.title-icon {
			width: 50rpx;
			height: 50rpx;
			margin-right: 20rpx;
		}

		.title-text {
			font-size: 36rpx;
			font-weight: bold;
			color: #303133;
		}
	}

	/* 岗位网格 */
	.position-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 20rpx;
	}

	.position-card {
		background-color: #ffffff;
		border-radius: 16rpx;
		padding: 40rpx 20rpx;
		display: flex;
		flex-direction: column;
		justify-content: center;
		align-items: center;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
		transition: all 0.2s ease;
		aspect-ratio: 1/1;
		position: relative;
		overflow: hidden;

		&::before {
			content: '';
			position: absolute;
			top: 0;
			left: 0;
			right: 0;
			bottom: 0;
			background: linear-gradient(135deg, rgba(41, 121, 255, 0.05) 0%, rgba(41, 121, 255, 0.1) 100%);
			opacity: 0;
			transition: opacity 0.2s ease;
		}

		&:hover::before,
		&-active::before {
			opacity: 1;
		}

		&-active {
			transform: scale(0.98);
			box-shadow: 0 2rpx 8rpx rgba(41, 121, 255, 0.2);
		}

		.position-name-wrap {
			text-align: center;
			z-index: 1;

			.position-name {
				font-size: 32rpx;
				color: #303133;
				font-weight: 500;
			}
		}

		.position-desc {
			font-size: 24rpx;
			color: #909399;
			margin-top: 10rpx;
			z-index: 1;
		}
	}

	/* 报告列表 */
	.report-list {
		display: flex;
		flex-direction: column;
		gap: 24rpx;
	}

	.report-card {
		background-color: #ffffff;
		border-radius: 16rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
		transition: all 0.2s ease;

		&:hover {
			transform: translateY(-2rpx);
			box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
		}

		.card-header {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 20rpx;

			.report-position {
				font-size: 34rpx;
				font-weight: bold;
				color: #303133;
				flex: 1;
			}

			.report-score {
				font-size: 32rpx;
				font-weight: bold;
				color: #2979ff;
				margin-left: 20rpx;
			}
		}

		.card-body {
			.report-time {
				font-size: 26rpx;
				color: #909399;
			}
		}

		.card-footer {
			margin-top: 30rpx;
			padding-top: 20rpx;
			border-top: 1rpx solid #f0f0f0;
			display: flex;
			justify-content: space-between;
			align-items: center;
			font-size: 28rpx;
			color: #606266;

			.arrow-icon {
				font-size: 32rpx;
				color: #909399;
				transition: all 0.2s ease;
			}
		}

		&:active .card-footer .arrow-icon {
			transform: translateX(4rpx);
			color: #2979ff;
		}
	}

	/* 空状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 120rpx 0;

		.empty-text {
			font-size: 28rpx;
			color: #909399;
			margin-top: 20rpx;
		}
	}

	/* 响应式适配 */
	@media screen and (max-width: 750rpx) {
		.position-grid {
			grid-template-columns: 1fr;
			gap: 16rpx;
		}

		.position-card {
			aspect-ratio: 2/1;
		}
	}
</style>