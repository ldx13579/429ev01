import request, type { ResponseData } from '@/utils/request'

export function uploadFileApi(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<ResponseData<string>>('/file/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function deleteFileApi(filePath: string) {
  return request.delete<ResponseData<boolean>>('/file/delete', {
    params: { filePath }
  })
}
