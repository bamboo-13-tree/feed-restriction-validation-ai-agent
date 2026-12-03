import { useEffect, useState } from 'react'
import {
  getApiErrorMessage,
  getStockBalances,
  getStockMovements,
} from '../api/api.js'

const display = (value) => value ?? '-'

function InventoryPage({ business }) {
  const [balances, setBalances] = useState([])
  const [movements, setMovements] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    const loadInventory = async () => {
      setBalances([])
      setMovements([])
      setError('')
      setLoading(true)
      try {
        const [balanceResponse, movementResponse] = await Promise.all([
          getStockBalances(business.business_id),
          getStockMovements(business.business_id),
        ])
        if (active) {
          setBalances(balanceResponse.data)
          setMovements(movementResponse.data)
        }
      } catch (requestError) {
        if (active) setError(getApiErrorMessage(requestError))
      } finally {
        if (active) setLoading(false)
      }
    }
    loadInventory()
    return () => { active = false }
  }, [business.business_id])

  return <div>
    <div className="page-heading"><div><p className="app-eyebrow">INVENTORY</p><h2>재고 관리</h2></div><p>수량과 상태를 함께 확인하세요. 최종 출고 가능 여부는 출고 검증에서 판단합니다.</p></div>
    {loading && <div className="alert alert-light">재고 정보를 조회하고 있습니다.</div>}
    {error && <div className="alert alert-danger">{error}</div>}
    <section className="content-card mb-4"><h3 className="h5 mb-3">가용 재고</h3><div className="table-responsive"><table className="table align-middle"><thead><tr><th>사업자 ID</th><th>상품 ID</th><th>Lot ID</th><th>가용 수량</th><th>유통기한</th><th>상품 상태</th><th>Lot 상태</th></tr></thead><tbody>
      {!loading && balances.length === 0 && <tr><td colSpan="7" className="empty-cell">조회된 가용 재고가 없습니다.</td></tr>}
      {balances.map((item) => <tr key={`${item.business_id}-${item.product_id}-${item.lot_id}`}><td>{item.business_id}</td><td>{item.product_id}</td><td>{item.lot_id}</td><td className="quantity-cell">{item.available_quantity}</td><td>{item.expiry_date}</td><td>{item.product_status}</td><td>{item.lot_status}</td></tr>)}
    </tbody></table></div></section>
    <section className="content-card"><h3 className="h5 mb-3">재고 이동 이력</h3><div className="table-responsive"><table className="table align-middle"><thead><tr><th>이동 ID</th><th>사업자 ID</th><th>상품 ID</th><th>Lot ID</th><th>출고 항목</th><th>유형</th><th>증감 수량</th><th>멱등성 키</th><th>발생 시각</th></tr></thead><tbody>
      {!loading && movements.length === 0 && <tr><td colSpan="9" className="empty-cell">조회된 이동 이력이 없습니다.</td></tr>}
      {movements.map((item) => <tr key={item.movement_id}><td>{item.movement_id}</td><td>{item.business_id}</td><td>{item.product_id}</td><td>{item.lot_id}</td><td>{display(item.shipment_item_id)}</td><td>{item.movement_type}</td><td className="quantity-cell">{item.quantity_delta}</td><td>{item.idempotency_key}</td><td>{item.occurred_at}</td></tr>)}
    </tbody></table></div></section>
  </div>
}

export default InventoryPage
