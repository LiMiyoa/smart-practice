import request from './index'

export const uploadWord = (file, subject) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('subject', subject)
  return request.post('/upload/word', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const getDocuments = () => {
  return request.get('/upload/documents')
}

export const getSubjects = () => {
  return request.get('/upload/subjects')
}

export const deleteBySubject = (subject) => {
  return request.delete('/upload/subject', { params: { subject } })
}

export const deleteDocument = (docId) => {
  return request.delete(`/upload/document/${docId}`)
}

export const deleteAll = () => {
  return request.delete('/upload/all')
}