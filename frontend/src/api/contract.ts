import request, type { ResponseData, PageData } from '@/utils/request'

export interface Contract {
  id?: number
  contractNo: string
  contractName: string
  contractType: string
  tradeType: string
  tradeMode: string
  partyA: string
  partyAContact: string
  partyAPhone: string
  partyB: string
  partyBContact: string
  partyBPhone: string
  signDate?: string
  effectiveDate?: string
  expiryDate?: string
  currency: string
  totalAmount: number
  deliveryTerm: string
  deliveryPlace: string
  paymentMethod: string
  status: string
  version: number
  remark?: string
  createTime?: string
}

export interface ContractGoods {
  id?: number
  contractId?: number
  goodsNo: number
  goodsName: string
  goodsNameEn?: string
  goodsSpec?: string
  hsCode?: string
  unit: string
  quantity: number
  unitPrice: number
  totalAmount: number
  currency: string
  originCountry?: string
  destinationCountry?: string
  remark?: string
}

export interface ContractQueryParams {
  current?: number
  size?: number
  contractNo?: string
  contractName?: string
  contractType?: string
  tradeType?: string
  status?: string
}

export function getContractPageApi(params: ContractQueryParams) {
  return request.get<ResponseData<PageData<Contract>>>('/contract/page', { params })
}

export function getContractByIdApi(id: number) {
  return request.get<ResponseData<Contract>>(`/contract/${id}`)
}

export function getContractGoodsApi(contractId: number) {
  return request.get<ResponseData<ContractGoods[]>>(`/contract/${contractId}/goods`)
}

export function createContractApi(data: { contract: Partial<Contract>; goodsList?: ContractGoods[] }) {
  return request.post<ResponseData<number>>('/contract', data)
}

export function updateContractApi(data: { contract: Partial<Contract>; goodsList?: ContractGoods[] }) {
  return request.put<ResponseData<boolean>>('/contract', data)
}

export function submitContractApi(id: number) {
  return request.post<ResponseData<boolean>>(`/contract/${id}/submit`)
}

export function approveContractApi(id: number, approved: boolean, remark?: string) {
  return request.post<ResponseData<boolean>>(`/contract/${id}/approve`, null, {
    params: { approved, remark }
  })
}

export function archiveContractApi(id: number) {
  return request.post<ResponseData<boolean>>(`/contract/${id}/archive`)
}

export const contractStatusMap: Record<string, { label: string; type: string }> = {
  DRAFT: { label: '草稿', type: 'info' },
  PENDING_APPROVAL: { label: '待审批', type: 'warning' },
  APPROVED: { label: '已审批', type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' },
  ARCHIVED: { label: '已归档', type: '' },
  CHANGE_PENDING: { label: '变更中', type: 'warning' }
}

export const contractTypeMap: Record<string, string> = {
  IMPORT: '进口合同',
  EXPORT: '出口合同'
}

export const tradeTypeMap: Record<string, string> = {
  GENERAL: '一般贸易',
  PROCESSING: '加工贸易',
  BONDED: '保税贸易',
  OTHER: '其他贸易'
}

export const tradeModeMap: Record<string, string> = {
  FOB: 'FOB (船上交货)',
  CIF: 'CIF (成本加保险费加运费)',
  CFR: 'CFR (成本加运费)',
  EXW: 'EXW (工厂交货)',
  FCA: 'FCA (货交承运人)',
  CPT: 'CPT (运费付至)',
  CIP: 'CIP (运费和保险费付至)',
  DAP: 'DAP (目的地交货)',
  DDP: 'DDP (完税后交货)'
}

export const currencyMap: Record<string, string> = {
  CNY: '人民币 (CNY)',
  USD: '美元 (USD)',
  EUR: '欧元 (EUR)',
  GBP: '英镑 (GBP)',
  JPY: '日元 (JPY)',
  HKD: '港币 (HKD)'
}
