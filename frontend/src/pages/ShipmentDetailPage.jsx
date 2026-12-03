import { useEffect, useRef, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import {
  confirmShipment,
  getApiErrorMessage,
  getShipment,
  getShipmentItems,
  validateShipment,
} from '../api/api.js'

const display = (value) => value ?? '-'

function ShipmentDetailPage({ business }) {
  const { shipmentId } = useParams()
  const navigate = useNavigate()
  const mounted = useRef(true)
  const [shipment, setShipment] = useState(null)
  const [items, setItems] = useState([])
  const [validation, setValidation] = useState(null)
  const [loading, setLoading] = useState(true)
  const [pendingAction, setPendingAction] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    mounted.current = true
    let active = true

    const loadDetail = async () => {
      setShipment(null)
      setItems([])
      setValidation(null)
      setError('')
      setSuccess('')
      setLoading(true)
      try {
        const [shipmentResponse, itemResponse] = await Promise.all([
          getShipment(business.business_id, shipmentId),
          getShipmentItems(business.business_id, shipmentId),
        ])
        if (active) {
          setShipment(shipmentResponse.data)
          setItems(itemResponse.data)
        }
      } catch (requestError) {
        if (active) setError(getApiErrorMessage(requestError))
      } finally {
        if (active) setLoading(false)
      }
    }

    loadDetail()
    return () => {
      active = false
      mounted.current = false
    }
  }, [business.business_id, shipmentId])

  const handleValidate = async () => {
    setPendingAction('validate')
    setError('')
    setSuccess('')
    try {
      const response = await validateShipment(business.business_id, shipmentId)
      if (!mounted.current) return
      setValidation(response.data)
      setSuccess(response.data.message)
    } catch (requestError) {
      if (mounted.current) setError(getApiErrorMessage(requestError))
    } finally {
      if (mounted.current) setPendingAction('')
    }
  }

  const handleConfirm = async () => {
    if (!window.confirm('이 출고를 확정하시겠습니까? 확정 후 재고가 반영됩니다.')) return

    setPendingAction('confirm')
    setError('')
    setSuccess('')
    try {
      const response = await confirmShipment(business.business_id, shipmentId)
      if (!mounted.current) return
      setShipment(response.data)
      setValidation(null)
      setSuccess('출고가 확정되었습니다.')

      try {
        const itemResponse = await getShipmentItems(business.business_id, shipmentId)
        if (mounted.current) setItems(itemResponse.data)
      } catch (refreshError) {
        if (mounted.current) {
          setError(`출고는 확정되었지만 항목을 다시 조회하지 못했습니다. ${getApiErrorMessage(refreshError)}`)
        }
      }
    } catch (requestError) {
      if (mounted.current) setError(getApiErrorMessage(requestError))
    } finally {
      if (mounted.current) setPendingAction('')
    }
  }

  const ready = shipment?.status === 'READY'

  return (
    <div>
      <div className="page-heading">
        <div>
          <p className="app-eyebrow">SHIPMENT DETAIL</p>
          <h2>출고 상세</h2>
        </div>
        <button className="btn btn-outline-secondary" onClick={() => navigate('/app/shipments')}>
          목록으로
        </button>
      </div>

      {loading && <div className="alert alert-light">출고 상세를 조회하고 있습니다.</div>}
      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      {!loading && shipment && (
        <>
          <section className="content-card mb-4">
            <div className="detail-grid">
              <div><span>출고 ID</span><strong>{shipment.shipment_id}</strong></div>
              <div><span>사업자 ID</span><strong>{shipment.business_id}</strong></div>
              <div><span>주문 ID</span><strong>{shipment.order_id}</strong></div>
              <div><span>상태</span><strong className={`status-badge status-${shipment.status.toLowerCase()}`}>{shipment.status}</strong></div>
              <div><span>생성 시각</span><strong>{shipment.created_at}</strong></div>
              <div><span>확정 시각</span><strong>{display(shipment.confirmed_at)}</strong></div>
            </div>
            {ready && (
              <div className="action-panel">
                <p>검증은 현재 재고를 확인할 뿐 재고를 예약하지 않습니다. 확정 시점에 다시 검증됩니다.</p>
                <div className="d-flex flex-wrap gap-2">
                  <button className="btn btn-outline-primary" disabled={pendingAction !== ''} onClick={handleValidate}>
                    {pendingAction === 'validate' ? '검증 중...' : '출고 가능 검증'}
                  </button>
                  <button className="btn btn-primary" disabled={pendingAction !== ''} onClick={handleConfirm}>
                    {pendingAction === 'confirm' ? '확정 중...' : '출고 확정'}
                  </button>
                </div>
              </div>
            )}
            {validation && (
              <div className={`validation-result ${validation.valid ? 'valid' : 'invalid'}`}>
                검증 결과: {validation.valid ? '출고 가능' : '출고 불가'} · 항목 {validation.item_count}건
              </div>
            )}
          </section>

          <section className="content-card">
            <h3 className="h5 mb-3">출고 항목</h3>
            <div className="table-responsive">
              <table className="table align-middle">
                <thead><tr><th>항목 ID</th><th>출고 ID</th><th>주문 항목</th><th>상품 ID</th><th>Lot ID</th><th>수량</th></tr></thead>
                <tbody>
                  {items.length === 0 && <tr><td colSpan="6" className="empty-cell">조회된 출고 항목이 없습니다.</td></tr>}
                  {items.map((item) => (
                    <tr key={item.shipment_item_id}>
                      <td>{item.shipment_item_id}</td><td>{item.shipment_id}</td><td>{item.order_item_id}</td><td>{item.product_id}</td><td>{item.lot_id}</td><td className="quantity-cell">{item.quantity}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        </>
      )}
    </div>
  )
}

export default ShipmentDetailPage
