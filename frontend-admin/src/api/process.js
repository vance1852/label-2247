import request from './request'

export function startProcess(guideId) {
  return request.post(`/gov/process/start/${guideId}`)
}

export function getMyProcessList(params) {
  return request.get('/gov/process/list', { params })
}

export function getProcessDetail(processId) {
  return request.get(`/gov/process/${processId}`)
}

export function toggleStep(stepId) {
  return request.post(`/gov/process/step/${stepId}/toggle`)
}

export function abandonProcess(processId) {
  return request.post(`/gov/process/${processId}/abandon`)
}

export function getAllProcessList(params) {
  return request.get('/admin/process/list', { params })
}
