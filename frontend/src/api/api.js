import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json',
  },
})

const aiApi = axios.create({
  baseURL: 'http://localhost:8000',
  headers: {
    'Content-Type': 'application/json',
  },
})

const businessPath = (businessId) =>
    `/businesses/${encodeURIComponent(businessId)}`

export const getBusinesses = () => api.get('/businesses')

export const getProducts = (businessId) =>
    api.get(`${businessPath(businessId)}/products`)

export const createProductRestriction = (businessId, productId, reason) =>
    api.post(
        `${businessPath(businessId)}/products/${encodeURIComponent(productId)}/restriction`,
        { restriction_reason: reason },
    )

export const updateProductRestriction = (businessId, productId, reason) =>
    api.patch(
        `${businessPath(businessId)}/products/${encodeURIComponent(productId)}/restriction`,
        { restriction_reason: reason },
    )

export const deleteProductRestriction = (businessId, productId) =>
    api.delete(
        `${businessPath(businessId)}/products/${encodeURIComponent(productId)}/restriction`,
    )

export const getLots = (businessId) =>
    api.get(`${businessPath(businessId)}/lots`)

export const createLotRestriction = (businessId, lotId, reason) =>
    api.post(
        `${businessPath(businessId)}/lots/${encodeURIComponent(lotId)}/restriction`,
        { restriction_reason: reason },
    )

export const updateLotRestriction = (businessId, lotId, reason) =>
    api.patch(
        `${businessPath(businessId)}/lots/${encodeURIComponent(lotId)}/restriction`,
        { restriction_reason: reason },
    )

export const deleteLotRestriction = (businessId, lotId) =>
    api.delete(
        `${businessPath(businessId)}/lots/${encodeURIComponent(lotId)}/restriction`,
    )

export const getStockBalances = (businessId) =>
    api.get(`${businessPath(businessId)}/stock-balances`)

export const getStockMovements = (businessId) =>
    api.get(`${businessPath(businessId)}/stock-movements`)

export const getShipments = (businessId) =>
    api.get(`${businessPath(businessId)}/shipments`)

export const getShipment = (businessId, shipmentId) =>
    api.get(
        `${businessPath(businessId)}/shipments/${encodeURIComponent(shipmentId)}`,
    )

export const getShipmentItems = (businessId, shipmentId) =>
    api.get(
        `${businessPath(businessId)}/shipments/${encodeURIComponent(shipmentId)}/items`,
    )

export const validateShipment = (businessId, shipmentId) =>
    api.post(
        `${businessPath(businessId)}/shipments/${encodeURIComponent(shipmentId)}/validate`,
    )

export const confirmShipment = (businessId, shipmentId) =>
    api.post(
        `${businessPath(businessId)}/shipments/${encodeURIComponent(shipmentId)}/confirm`,
    )

export const chatWithAi = (businessId, question) =>
    aiApi.post('/chat', {
      business_id: businessId,
      question,
    })

export const getApiErrorMessage = (error) => {
  const message = error?.response?.data?.message
  const detail = error?.response?.data?.detail

  if (typeof message === 'string' && message.trim() !== '') {
    return message
  }

  if (typeof detail === 'string' && detail.trim() !== '') {
    return detail
  }

  if (error?.response) {
    return `요청 처리에 실패했습니다. (HTTP ${error.response.status})`
  }

  if (error?.config?.baseURL === aiApi.defaults.baseURL) {
    return 'Python AI Agent 서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.'
  }

  return '백엔드 서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.'
}
