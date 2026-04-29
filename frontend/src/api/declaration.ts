import request, type { ResponseData, PageData } from '@/utils/request'

export interface CustomsDeclaration {
  id?: number
  contractId?: number
  contractNo: string
  declarationNo: string
  declarationType: string
  tradeType: string
  tradeMode: string
  customsCode?: string
  customsName?: string
  consignee?: string
  consignor?: string
  declarant?: string
  declarantPhone?: string
  declareDate?: string
  status: string
  declarationStatus: string
  transportMode?: string
  transportName?: string
  voyageNo?: string
  billNo?: string
  loadingPort?: string
  unloadingPort?: string
  destinationPort?: string
  currency: string
  totalAmount: number
  totalTax?: number
  submitTime?: string
  releaseTime?: string
  releaseNo?: string
  inspectionStatus?: string
  inspectionTime?: string
  inspectionRemark?: string
  remark?: string
  createTime?: string
}

export interface DeclarationGoods {
  id?: number
  declarationId?: number
  contractGoodsId?: number
  goodsNo: number
  goodsName: string
  goodsNameEn?: string
  goodsSpec?: string
  hsCode?: string
  hsCodeStatus?: string
  hsCodeRemark?: string
  unit: string
  customsUnit?: string
  quantity: number
  customsQuantity?: number
  unitPrice: number
  totalAmount: number
  currency: string
  originCountry?: string
  destinationCountry?: string
  taxType?: string
  taxRate?: number
  taxAmount?: number
  remark?: string
}

export interface DeclarationAttachment {
  id?: number
  declarationId?: number
  attachmentType: string
  attachmentName: string
  attachmentPath: string
  fileSize?: number
  fileType?: string
  remark?: string
  createTime?: string
}

export interface DeclarationQueryParams {
  current?: number
  size?: number
  declarationNo?: string
  contractNo?: string
  declarationType?: string
  status?: string
}

export function getDeclarationPageApi(params: DeclarationQueryParams) {
  return request.get<ResponseData<PageData<CustomsDeclaration>>>('/declaration/page', { params })
}

export function getDeclarationByIdApi(id: number) {
  return request.get<ResponseData<CustomsDeclaration>>(`/declaration/${id}`)
}

export function getDeclarationGoodsApi(declarationId: number) {
  return request.get<ResponseData<DeclarationGoods[]>>(`/declaration/${declarationId}/goods`)
}

export function getDeclarationAttachmentsApi(declarationId: number) {
  return request.get<ResponseData<DeclarationAttachment[]>>(`/declaration/${declarationId}/attachments`)
}

export function createFromContractApi(contractId: number) {
  return request.post<ResponseData<number>>(`/declaration/from-contract/${contractId}`)
}

export function submitDeclarationApi(id: number) {
  return request.post<ResponseData<boolean>>(`/declaration/${id}/submit`)
}

export function updateDeclarationStatusApi(id: number, status: string, declarationStatus: string, remark?: string) {
  return request.post<ResponseData<boolean>>(`/declaration/${id}/status`, null, {
    params: { status, declarationStatus, remark }
  })
}

export function verifyHsCodeApi(goodsId: number, hsCode: string, valid: boolean, remark?: string) {
  return request.post<ResponseData<boolean>>(`/declaration/goods/${goodsId}/verify-hs`, null, {
    params: { hsCode, valid, remark }
  })
}

export const declarationStatusMap: Record<string, { label: string; type: string }> = {
  DRAFT: { label: '草稿', type: 'info' },
  SUBMITTED: { label: '已提交', type: 'warning' },
  IN_PROGRESS: { label: '申报中', type: 'primary' },
  RELEASED: { label: '已放行', type: 'success' },
  REJECTED: { label: '已退回', type: 'danger' }
}

export const declarationTypeMap: Record<string, string> = {
  IMPORT: '进口报关',
  EXPORT: '出口报关'
}

export const transportModeMap: Record<string, string> = {
  SEA: '海运',
  AIR: '空运',
  LAND: '陆运'
}

export const attachmentTypeMap: Record<string, string> = {
  INVOICE: '发票',
  PACKING_LIST: '装箱单',
  BILL_OF_LADING: '提单',
  CERTIFICATE_OF_ORIGIN: '原产地证',
  OTHER: '其他'
}

export const hsCodeStatusMap: Record<string, { label: string; type: string }> = {
  PENDING_VERIFY: { label: '待校验', type: 'info' },
  VERIFIED: { label: '已校验', type: 'success' },
  INVALID: { label: '无效', type: 'danger' }
}
