//answer/answer.vue
<template>
	<view class="page-container">
		<u-image src="/static/bg.png" width="100%" height="100vh" mode="aspectFill" class="background-image"></u-image>
		<view class="questions">
			<view class="question">
				{{ content }}
			</view>
			<view class="question">
				{{ questionPrompt }}
			</view>
		</view>

		<view class="content">
			<u-button type="primary" size="large" @click="hanldeBeginInterview">{{btnText}}</u-button>
		</view>
	</view>
</template>




<script>
	import {
		getQuestions
	} from '@/api/interview/answer';
	import {
		genReport
	} from '@/api/interview/report';

	export default {
		data() {
			return {
				questions: [],
				// 当前正在作答的题目
				index: 0,
				content: '请点击“开始面试”按钮开始答题',
				questionPrompt: '',
				btnText: '开始面试',
				recordManager: null,
				// 录音文件的地址
				recordFilePath: null,
				recordId: null // 【建议】可以增加一个变量存储recordId
			};
		},
		methods: {
			// 根据面试记录加载面试问题
			async loadQuestions() {
				this.recordId = uni.getStorageSync("interviewRecord"); // 从正确的key获取
				// 发送请求到后端
				const res = await getQuestions(this.recordId) // 使用 this.recordId
				this.questions = res.data
			},
			// 开始面试
			hanldeBeginInterview() {
				// =================录音的逻辑=================
				// 第一次点击
				if (this.index == 0) {
					// 开启下一次的录音
					this.btnText = '下一题'
					this.showQuestion(this.index);
					this.recordManager.start({
						format: 'mp3',
						duration: 300000,
					})
					this.index++;
				} else {
					// 结束上一次的录音 
					this.recordManager.stop()
				}

			},
			showQuestion(index) {
				if (index < this.questions.length) {
					this.content = this.questions[index].content;
					this.questionPrompt = this.questions[index].questionPrompt;
				}
			},
			// 上传录音
			uploadRecord() {
				// 返回一个Promise对象
				return new Promise((resolve, reject) => {
					uni.uploadFile({
						url: 'http://localhost:8080/interview/answer/handleAnswer',
						filePath: this.recordFilePath.file,
						name: 'file',
						formData: {
							questionId: this.recordFilePath.questionId,
						},
						success: (res) => {
							// 建议检查后端返回的状态码，确保真的成功了
							console.log('上传成功', res);
							resolve(res); // 上传成功时，Promise变为resolved状态
						},
						fail: (err) => {
							console.error('上传失败', err);
							reject(err); // 上传失败时，Promise变为rejected状态
						}
					})
				})
			}
		},
		// 在 onLoad 生命周期中添加更多验证
		onLoad() {
		    console.log('页面加载开始');
		    
		    // 先检查是否有 recordId
		    this.recordId = uni.getStorageSync("interviewRecord");
		    if (!this.recordId) {
		        console.error('没有找到面试记录ID');
		        uni.showToast({
		            title: '面试记录不存在',
		            icon: 'none'
		        });
		        setTimeout(() => {
		            uni.navigateBack();
		        }, 1500);
		        return;
		    }
		    
		    console.log('获取到recordId:', this.recordId);
		    
		    this.loadQuestions()
		    this.recordManager = uni.getRecorderManager();

			// 在 onStop 回调中的修复版本
			this.recordManager.onStop(async (res) => {
				console.log('=== 录音停止 ===');
				console.log('当前index:', this.index);
				console.log('题目总数:', this.questions.length);
				console.log('recordId:', this.recordId);

				// 保存录音文件
				this.recordFilePath = {
					file: res.tempFilePath,
					questionId: this.questions[this.index - 1].id
				}

				// 先判断是否为最后一题（在index自增之前判断）
				const isLastQuestion = this.index >= this.questions.length;
				console.log('是否为最后一题:', isLastQuestion);

				// 更新UI
				if (this.index < this.questions.length) {
					this.btnText = this.index === this.questions.length - 1 ? '结束面试' : '下一题';
				}

				// 先自增index用于显示下一题
				if (!isLastQuestion) {
					this.showQuestion(this.index);
				}
				this.index++;

				try {
					// 上传当前录音
					console.log('上传录音文件...');
					uni.showLoading({
						title: '正在上传...',
						mask: true
					});
					await this.uploadRecord();
					uni.hideLoading();
					console.log('录音上传完成');

					if (!isLastQuestion) {
						// 不是最后一题，继续录音
						console.log('开始下一题录音');
						this.recordManager.start({
							duration: 300000,
							format: 'mp3'
						});
					} else {
						// 最后一题，生成报告
						console.log('面试结束，开始生成报告');
						console.log('准备调用genReportAPI，recordId:', this.recordId);

						uni.showLoading({
							title: '面试已结束，正在生成报告...',
							mask: true
						});

						try {
							const reportResult = await genReport(this.recordId);
							console.log('报告生成成功:', reportResult);

							uni.hideLoading();
							uni.showToast({
								title: '报告已生成!',
								icon: 'success'
							});

							setTimeout(() => {
								uni.reLaunch({
									url: '/pages/interview/interview'
								});
							}, 1500);

						} catch (reportError) {
							console.error('生成报告失败:', reportError);
							uni.hideLoading();
							uni.showToast({
								title: '生成报告失败，请重试',
								icon: 'none',
								duration: 3000
							});
						}
					}
				} catch (error) {
					console.error('操作失败:', error);
					uni.hideLoading();
					uni.showToast({
						title: '操作失败，请重试',
						icon: 'none'
					});
				}
			});
		}
	}
</script>
<style lang="scss" scoped>
	.page-container {
		position: relative;
		width: 100%;
		height: 100vh;
	}

	.background-image {
		position: fixed;
		top: 0;
		left: 0;
		z-index: -1;
	}

	.content {
		position: fixed;
		bottom: 150rpx;
		left: 125rpx;
		z-index: 1;
		width: 500rpx;
	}

	.questions {
		position: fixed;
		z-index: 1;
		bottom: 400rpx;
		/* 增加与按钮的距离 */
		left: 50%;
		transform: translateX(-50%);
		width: 90%;
		max-width: 600rpx;
		background-color: rgba(255, 255, 255, 0.85);
		border-radius: 20rpx;
		padding: 30rpx;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
	}

	.question {
		font-size: 32rpx;
		line-height: 1.6;
		color: #333;
		margin-bottom: 20rpx;
		text-align: center;

		&:first-child {
			font-weight: bold;
			font-size: 36rpx;
			margin-bottom: 15rpx;
		}
	}
</style>