import request, type { ResponseData } from '@/utils/request'

export interface LoginForm {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  userId: number
  username: string
  nickname: string
  avatar: string
}

export interface UserInfo {
  userId: number
  username: string
  nickname: string
  avatar: string
  phone?: string
  email?: string
}

export function loginApi(data: LoginForm) {
  return request.post<ResponseData<LoginResult>>('/auth/login', null, {
    params: data
  })
}

export function getUserInfoApi() {
  return request.get<ResponseData<UserInfo>>('/auth/info')
}

export function updatePasswordApi(oldPassword: string, newPassword: string) {
  return request.post<ResponseData<boolean>>('/auth/password', null, {
    params: { oldPassword, newPassword }
  })
}
