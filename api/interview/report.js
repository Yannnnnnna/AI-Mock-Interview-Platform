// api/interview/report.js - 统一使用 .get() 方式
import http from "@/util/request.js";

// 获取报告详情
export function getReportDetail(reportId) {
  // 确保参数不为空
  if (!reportId) {
    return Promise.reject(new Error('reportId 不能为空'));
  }
  
  return http.get('/interview/report/reportDetail', { reportId })
}

// 获取报告列表
export function listReport() {
  return http.get('/interview/report/listReport')
}

// 生成面试报告的函数
export function genReport(recordId) {
  console.log('调用genReport API, recordId:', recordId);
  return http.get('/interview/report/genReport', { recordId })
}