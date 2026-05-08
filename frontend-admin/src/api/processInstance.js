import request from "./request";

export function startProcess(guideId) {
  return request.post("/gov/process-instance/start", { guideId });
}

export function checkStep(id, stepIndex) {
  return request.post(`/gov/process-instance/${id}/check`, { stepIndex });
}

export function uncheckStep(id, stepIndex) {
  return request.post(`/gov/process-instance/${id}/uncheck`, { stepIndex });
}

export function abandonProcess(id) {
  return request.post(`/gov/process-instance/${id}/abandon`);
}

export function getProcessInstance(id) {
  return request.get(`/gov/process-instance/${id}`);
}

export function getMyInstances(params) {
  return request.get("/gov/process-instance/my", { params });
}

export function getAllInstances(params) {
  return request.get("/gov/process-instance/all", { params });
}
