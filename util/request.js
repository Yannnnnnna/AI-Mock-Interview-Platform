// ===========================
// /util/request.js - 最终修正版本
// ===========================
class HttpRequest {
  constructor(baseUrl) {
    this.baseUrl = baseUrl
    this.interceptors = {
      request: null,
      response: null
    }
  }
  
  setRequestInterceptor(interceptor) {
    this.interceptors.request = interceptor
  }
  
  setResponseInterceptor(interceptor) {
    this.interceptors.response = interceptor
  }
  
  request(options) {
    return new Promise((resolve, reject) => {
      console.log('发起请求:', options); // 调试日志
      
      // 请求拦截
      if (this.interceptors.request) {
        options = this.interceptors.request(options) || options
      }
      
      // 处理GET请求的参数
      let requestConfig = {
        url: this.baseUrl + options.url,
        method: options.method || 'GET',
        header: {
          'Content-Type': 'application/json',
          'Authorization': 'Bearer ' + (uni.getStorageSync('token') || ''),
          ...options.header
        }
      }
      
      // GET请求参数处理
      if (options.method === 'GET' && options.params && Object.keys(options.params).length > 0) {
        // 将params转换为查询字符串
        const queryString = Object.keys(options.params)
          .filter(key => options.params[key] !== undefined && options.params[key] !== null)
          .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(options.params[key])}`)
          .join('&')
        
        if (queryString) {
          requestConfig.url += (requestConfig.url.includes('?') ? '&' : '?') + queryString
        }
      } else if (options.data) {
        requestConfig.data = options.data
      }
      
      console.log('最终请求配置:', requestConfig); // 调试日志
      
      uni.request({
        ...requestConfig,
        success: (res) => {
          console.log('请求成功:', res); // 调试日志
          
          // 响应拦截
          if (this.interceptors.response) {
            res = this.interceptors.response(res) || res
          }
          
          if (res.statusCode === 200) {
            resolve(res.data)
          } else {
            console.error('请求失败，状态码:', res.statusCode, res);
            reject(res)
          }
        },
        fail: (err) => {
          console.error('请求出错:', err);
          reject(err)
        }
      })
    })
  }
  
  get(url, params = {}, options = {}) {
    return this.request({
      url,
      method: 'GET',
      params, // 使用params而不是data
      ...options
    })
  }
  
  post(url, data = {}, options = {}) {
    return this.request({
      url,
      method: 'POST',
      data,
      ...options
    })
  }
  
  put(url, data = {}, options = {}) {
    return this.request({
      url,
      method: 'PUT',
      data,
      ...options
    })
  }
  
  delete(url, data = {}, options = {}) {
    return this.request({
      url,
      method: 'DELETE',
      data,
      ...options
    })
  }
}

// 创建实例
const http = new HttpRequest('http://localhost:8080')

// 设置请求拦截器
http.setRequestInterceptor((config) => {
  console.log('请求拦截:', config)
  return config
})

// 设置响应拦截器
http.setResponseInterceptor((response) => {
  console.log('响应拦截:', response)
  
  // 统一处理错误码
  if (response.statusCode !== 200) {
    uni.showToast({
      title: response.data?.message || '请求错误',
      icon: 'none'
    })
    
    if (response.statusCode === 401) {
      uni.navigateTo({
        url: '/pages/login/login'
      })
    }
  }
  return response
})

export default http