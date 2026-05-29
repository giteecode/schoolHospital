import request from '@/utils/request'

/**
 * 患者AI对话
 */
export function patientChat(data) {
  return request({
    url: '/api/ai-chat/patient',
    method: 'post',
    data,
    timeout: 60000 // AI对话需要更长的超时时间，设置为60秒
  })
}

/**
 * 患者AI对话（流式）
 * 使用EventSource处理SSE
 */
export function patientChatStream(data, onMessage, onError, onComplete) {
  const token = localStorage.getItem('token')
  const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

  // 使用fetch发送POST请求并接收SSE流
  fetch(`${baseURL}/api/ai-chat/patient/stream`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(data)
  }).then(response => {
    const reader = response.body.getReader()
    const decoder = new TextDecoder()

    function read() {
      reader.read().then(({ done, value }) => {
        if (done) {
          onComplete && onComplete()
          return
        }

        const text = decoder.decode(value, { stream: true })
        const lines = text.split('\n')

        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.substring(5).trim()
            if (data === '[DONE]') {
              onComplete && onComplete()
              return
            }
            if (data) {
              onMessage && onMessage(data)
            }
          }
        }

        read()
      }).catch(error => {
        onError && onError(error)
      })
    }

    read()
  }).catch(error => {
    onError && onError(error)
  })
}

/**
 * 医生AI对话
 */
export function doctorChat(data) {
  return request({
    url: '/api/ai-chat/doctor',
    method: 'post',
    data,
    timeout: 60000 // AI对话需要更长的超时时间，设置为60秒
  })
}

/**
 * 医生AI对话（流式）
 */
export function doctorChatStream(data, onMessage, onError, onComplete) {
  const token = localStorage.getItem('token')
  const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

  fetch(`${baseURL}/api/ai-chat/doctor/stream`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(data)
  }).then(response => {
    const reader = response.body.getReader()
    const decoder = new TextDecoder()

    function read() {
      reader.read().then(({ done, value }) => {
        if (done) {
          onComplete && onComplete()
          return
        }

        const text = decoder.decode(value, { stream: true })
        const lines = text.split('\n')

        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.substring(5).trim()
            if (data === '[DONE]') {
              onComplete && onComplete()
              return
            }
            if (data) {
              onMessage && onMessage(data)
            }
          }
        }

        read()
      }).catch(error => {
        onError && onError(error)
      })
    }

    read()
  }).catch(error => {
    onError && onError(error)
  })
}

/**
 * 获取对话会话列表
 */
export function getChatSessions(params) {
  return request({
    url: '/api/ai-chat/sessions',
    method: 'get',
    params
  })
}

/**
 * 获取会话的对话历史
 */
export function getSessionHistory(sessionId, params) {
  return request({
    url: `/api/ai-chat/sessions/${sessionId}/history`,
    method: 'get',
    params
  })
}

/**
 * 删除会话
 */
export function deleteSession(sessionId) {
  return request({
    url: `/api/ai-chat/sessions/${sessionId}`,
    method: 'delete'
  })
}

/**
 * 获取对话历史（兼容旧接口）
 */
export function getChatHistory(params) {
  return request({
    url: '/api/ai-chat/history',
    method: 'get',
    params
  })
}

/**
 * 删除对话历史
 */
export function deleteChatHistory(id) {
  return request({
    url: `/api/ai-chat/history/${id}`,
    method: 'delete'
  })
}

/**
 * 清空对话历史
 */
export function clearChatHistory() {
  return request({
    url: '/api/ai-chat/history/clear',
    method: 'delete'
  })
}
