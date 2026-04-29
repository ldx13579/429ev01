import request, type { ResponseData, PageData } from '@/utils/request'

export interface LogisticsShipment {
  id?: number
  contractId?: number
  contractNo?: string
  declarationId?: number
  declarationNo?: string
  shipmentNo: string
  transportMode: string
  transportCompany?: string
  transportContact?: string
  transportPhone?: string
  bookingNo?: string
  containerNo?: string
  sealNo?: string
  vesselName?: string
  voyageNo?: string
  flightNo?: string
  waybillNo?: string
  loadingPort?: string
  unloadingPort?: string
  destination?: string
  estimatedDepartureDate?: string
  actualDepartureDate?: string
  estimatedArrivalDate?: string
  actualArrivalDate?: string
  status: string
  currentLocation?: string
  delayDays?: number
  delayReason?: string
  hasAlert?: boolean
  alertType?: string
  remark?: string
  createTime?: string
}

export interface LogisticsNode {
  id?: number
  shipmentId?: number
  shipmentNo?: string
  nodeType: string
  nodeName: string
  nodeCode?: string
  planTime?: string
  actualTime?: string
  location?: string
  operator?: string
  operatorPhone?: string
  status: string
  remark?: string
  sort?: number
}

export interface LogisticsAlert {
  id?: number
  shipmentId?: number
  shipmentNo?: string
  alertType: string
  alertLevel: string
  alertTitle: string
  alertContent: string
  alertTime?: string
  status: string
  handlerId?: number
  handlerName?: string
  handleTime?: string
  handleRemark?: string
}

export interface ShipmentQueryParams {
  current?: number
  size?: number
  shipmentNo?: string
  contractNo?: string
  transportMode?: string
  status?: string
}

export interface AlertQueryParams {
  current?: number
  size?: number
  status?: string
  alertLevel?: string
}

export function getShipmentPageApi(params: ShipmentQueryParams) {
  return request.get<ResponseData<PageData<LogisticsShipment>>>('/logistics/shipment/page', { params })
}

export function getShipmentByIdApi(id: number) {
  return request.get<ResponseData<LogisticsShipment>>(`/logistics/shipment/${id}`)
}

export function getShipmentNodesApi(shipmentId: number) {
  return request.get<ResponseData<LogisticsNode[]>>(`/logistics/shipment/${shipmentId}/nodes`)
}

export function getShipmentAlertsApi(shipmentId: number) {
  return request.get<ResponseData<LogisticsAlert[]>>(`/logistics/shipment/${shipmentId}/alerts`)
}

export function createShipmentApi(data: Partial<LogisticsShipment>) {
  return request.post<ResponseData<number>>('/logistics/shipment', data)
}

export function updateShipmentApi(data: Partial<LogisticsShipment>) {
  return request.put<ResponseData<boolean>>('/logistics/shipment', data)
}

export function addNodeApi(data: Partial<LogisticsNode>) {
  return request.post<ResponseData<number>>('/logistics/node', data)
}

export function updateNodeStatusApi(nodeId: number, status: string, actualTime?: string, operator?: string, remark?: string) {
  return request.post<ResponseData<boolean>>(`/logistics/node/${nodeId}/status`, null, {
    params: { status, actualTime, operator, remark }
  })
}

export function getAlertPageApi(params: AlertQueryParams) {
  return request.get<ResponseData<PageData<LogisticsAlert>>>('/logistics/alert/page', { params })
}

export function handleAlertApi(alertId: number, handlerName: string, handleRemark: string) {
  return request.post<ResponseData<boolean>>(`/logistics/alert/${alertId}/handle`, null, {
    params: { handlerName, handleRemark }
  })
}

export const shipmentStatusMap: Record<string, { label: string; type: string }> = {
  PENDING: { label: '待处理', type: 'info' },
  BOOKED: { label: '已订舱', type: 'primary' },
  IN_TRANSIT: { label: '运输中', type: 'warning' },
  ARRIVED: { label: '已到达', type: 'success' },
  DELIVERED: { label: '已送达', type: 'success' },
  COMPLETED: { label: '已完成', type: 'success' }
}

export const transportModeMap: Record<string, string> = {
  SEA: '海运',
  AIR: '空运',
  LAND: '陆运'
}

export const nodeTypeMap: Record<string, string> = {
  BOOKING: '订舱',
  PICKUP: '提箱',
  LOADING: '装船',
  DEPARTURE: '离港',
  ARRIVAL: '到港',
  UNLOADING: '卸船',
  DELIVERY: '提货',
  DELIVERED: '送达'
}

export const nodeStatusMap: Record<string, { label: string; type: string }> = {
  PENDING: { label: '待处理', type: 'info' },
  IN_PROGRESS: { label: '进行中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' }
}

export const alertTypeMap: Record<string, string> = {
  DELAY: '延误',
  ARRIVAL_SOON: '即将到达',
  TEMPERATURE: '温度异常',
  DAMAGE: '货损',
  OTHER: '其他'
}

export const alertLevelMap: Record<string, { label: string; type: string }> = {
  LOW: { label: '低', type: 'info' },
  MEDIUM: { label: '中', type: 'warning' },
  HIGH: { label: '高', type: 'danger' }
}

export const alertStatusMap: Record<string, { label: string; type: string }> = {
  PENDING: { label: '待处理', type: 'warning' },
  HANDLED: { label: '已处理', type: 'success' }
}
