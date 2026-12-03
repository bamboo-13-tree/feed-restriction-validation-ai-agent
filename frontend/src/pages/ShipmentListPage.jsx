import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getApiErrorMessage, getShipments } from '../api/api.js'

function ShipmentListPage({ business }) {
  const navigate = useNavigate()
  const [shipments, setShipments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    const loadShipments = async () => {
      setShipments([])
      setError('')
      setLoading(true)
      try {
        const response = await getShipments(business.business_id)
        if (active) setShipments(response.data)
      } catch (requestError) {
        if (active) setError(getApiErrorMessage(requestError))
      } finally {
        if (active) setLoading(false)
      }
    }
    loadShipments()
    return () => { active = false }
  }, [business.business_id])

  return <div>
    <div className="page-heading"><div><p className="app-eyebrow">SHIPMENTS</p><h2>출고 관리</h2></div><p>READY, CONFIRMED, CANCELLED 상태를 모두 조회합니다.</p></div>
    {loading && <div className="alert alert-light">출고 목록을 조회하고 있습니다.</div>}
    {error && <div className="alert alert-danger">{error}</div>}
    <section className="content-card"><div className="table-responsive"><table className="table align-middle"><thead><tr><th>출고 ID</th><th>사업자 ID</th><th>주문 ID</th><th>상태</th><th>생성 시각</th><th>확정 시각</th><th></th></tr></thead><tbody>
      {!loading && shipments.length === 0 && <tr><td colSpan="7" className="empty-cell">조회된 출고가 없습니다.</td></tr>}
      {shipments.map((shipment) => <tr key={shipment.shipment_id}><td>{shipment.shipment_id}</td><td>{shipment.business_id}</td><td>{shipment.order_id}</td><td><span className={`status-badge status-${shipment.status.toLowerCase()}`}>{shipment.status}</span></td><td>{shipment.created_at}</td><td>{shipment.confirmed_at ?? '-'}</td><td><button className="btn btn-sm btn-primary" onClick={() => navigate(`/app/shipments/${shipment.shipment_id}`)}>상세 보기</button></td></tr>)}
    </tbody></table></div></section>
  </div>
}

export default ShipmentListPage
