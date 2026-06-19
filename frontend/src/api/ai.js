import api from './index'

/**
 * AI续写 - 调用后端代理接口
 * @param {Object} params
 * @param {string} params.context - 当前上下文（已有章节内容）
 * @param {number} params.temperature - 创意度 0.1-2.0
 * @param {number} params.maxTokens - 最大续写字数对应的token数
 * @param {string} params.apiKey - 用户的大模型API密钥
 * @param {string} params.endpoint - 自定义API端点
 * @param {string} params.model - 模型名称
 * @returns {Promise<{data: {generatedText: string}}>}
 */
export const aiContinue = (params) => api.post('/novel/ai/continue', params)

/**
 * AI连通性验证 - 测试API密钥和端点是否可用
 * @param {Object} params
 * @param {string} params.apiKey
 * @param {string} params.endpoint
 * @param {string} params.model
 * @returns {Promise<{data: {success: boolean, message: string}}>}
 */
export const aiTestConnection = (params) => api.post('/novel/ai/test-connection', params)
