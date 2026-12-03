import { useEffect, useRef, useState } from 'react'
import {
  createLotRestriction,
  createProductRestriction,
  deleteLotRestriction,
  deleteProductRestriction,
  getApiErrorMessage,
  getLots,
  getProducts,
  updateLotRestriction,
  updateProductRestriction,
} from '../api/api.js'

const formatValue = (value) => value ?? '-'

const localToday = () => {
  const today = new Date()
  const month = String(today.getMonth() + 1).padStart(2, '0')
  const day = String(today.getDate()).padStart(2, '0')
  return `${today.getFullYear()}-${month}-${day}`
}

function RestrictionPage({ business }) {
  const mounted = useRef(true)
  const [products, setProducts] = useState([])
  const [lots, setLots] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [pendingKey, setPendingKey] = useState('')

  useEffect(() => {
    mounted.current = true
    let active = true

    const loadData = async () => {
      setProducts([])
      setLots([])
      setError('')
      setSuccess('')
      setLoading(true)

      try {
        const [productResponse, lotResponse] = await Promise.all([
          getProducts(business.business_id),
          getLots(business.business_id),
        ])
        if (active) {
          setProducts(productResponse.data)
          setLots(lotResponse.data)
        }
      } catch (requestError) {
        if (active) setError(getApiErrorMessage(requestError))
      } finally {
        if (active) setLoading(false)
      }
    }

    loadData()
    return () => {
      active = false
      mounted.current = false
    }
  }, [business.business_id])

  const askReason = (currentReason = '') => {
    const reason = window.prompt('공급 제한 사유를 입력해 주세요.', currentReason)
    if (reason === null) return null
    if (reason.trim() === '') {
      setError('공급 제한 사유는 공백일 수 없습니다.')
      return null
    }
    if (new TextEncoder().encode(reason).length > 255) {
      setError('공급 제한 사유는 255바이트 이내로 입력해 주세요.')
      return null
    }
    return reason
  }

  const runProductAction = async (product, action) => {
    const key = `product-${product.product_id}-${action}`
    let reason = null

    if (action !== 'delete') {
      reason = askReason(action === 'update' ? product.restriction_reason ?? '' : '')
      if (reason === null) return
    } else if (!window.confirm('이 상품의 공급 제한을 해제하시겠습니까?')) {
      return
    }

    setPendingKey(key)
    setError('')
    setSuccess('')

    try {
      let response
      if (action === 'create') {
        response = await createProductRestriction(
          business.business_id,
          product.product_id,
          reason,
        )
      } else if (action === 'update') {
        response = await updateProductRestriction(
          business.business_id,
          product.product_id,
          reason,
        )
      } else {
        response = await deleteProductRestriction(
          business.business_id,
          product.product_id,
        )
      }

      if (mounted.current) {
        setProducts((current) =>
          current.map((item) =>
            item.product_id === response.data.product_id ? response.data : item,
          ),
        )
        setSuccess('상품 공급 제한 정보가 반영되었습니다.')
      }
    } catch (requestError) {
      if (mounted.current) setError(getApiErrorMessage(requestError))
    } finally {
      if (mounted.current) setPendingKey('')
    }
  }

  const runLotAction = async (lot, action) => {
    const key = `lot-${lot.lot_id}-${action}`
    let reason = null

    if (action !== 'delete') {
      reason = askReason(action === 'update' ? lot.restriction_reason ?? '' : '')
      if (reason === null) return
    } else if (!window.confirm('이 Lot의 공급 제한을 해제하시겠습니까?')) {
      return
    }

    setPendingKey(key)
    setError('')
    setSuccess('')

    try {
      let response
      if (action === 'create') {
        response = await createLotRestriction(
          business.business_id,
          lot.lot_id,
          reason,
        )
      } else if (action === 'update') {
        response = await updateLotRestriction(
          business.business_id,
          lot.lot_id,
          reason,
        )
      } else {
        response = await deleteLotRestriction(business.business_id, lot.lot_id)
      }

      if (mounted.current) {
        setLots((current) =>
          current.map((item) =>
            item.lot_id === response.data.lot_id ? response.data : item,
          ),
        )
        setSuccess('Lot 공급 제한 정보가 반영되었습니다.')
      }
    } catch (requestError) {
      if (mounted.current) setError(getApiErrorMessage(requestError))
    } finally {
      if (mounted.current) setPendingKey('')
    }
  }

  return (
    <div>
      <div className="page-heading">
        <div><p className="app-eyebrow">RESTRICTIONS</p><h2>공급 제한 관리</h2></div>
        <p>상품과 Lot의 제한 상태는 서로 독립적으로 관리됩니다.</p>
      </div>
      {loading && <div className="alert alert-light">목록을 조회하고 있습니다.</div>}
      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <section className="content-card mb-4">
        <h3 className="h5 mb-3">상품</h3>
        <div className="table-responsive">
          <table className="table align-middle">
            <thead><tr><th>ID</th><th>상품</th><th>코드</th><th>상태</th><th>제한 사유</th><th>상태 변경</th><th>수정 시각</th><th>작업</th></tr></thead>
            <tbody>
              {!loading && products.length === 0 && <tr><td colSpan="8" className="empty-cell">조회된 상품이 없습니다.</td></tr>}
              {products.map((product) => (
                <tr key={product.product_id}>
                  <td>{product.product_id}</td><td>{product.product_name}</td><td>{product.product_code}</td>
                  <td><span className={`status-badge status-${product.status.toLowerCase()}`}>{product.status}</span></td>
                  <td>{formatValue(product.restriction_reason)}</td><td>{formatValue(product.status_changed_at)}</td><td>{formatValue(product.updated_at)}</td>
                  <td><div className="action-group">
                    {product.status === 'ACTIVE' && <button className="btn btn-sm btn-danger" disabled={pendingKey !== ''} onClick={() => runProductAction(product, 'create')}>제한 등록</button>}
                    {product.status === 'SUPPLY_RESTRICTED' && <><button className="btn btn-sm btn-outline-primary" disabled={pendingKey !== ''} onClick={() => runProductAction(product, 'update')}>사유 수정</button><button className="btn btn-sm btn-outline-success" disabled={pendingKey !== ''} onClick={() => runProductAction(product, 'delete')}>제한 해제</button></>}
                    {product.status === 'INACTIVE' && <span className="text-secondary small">변경 불가</span>}
                  </div></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="content-card">
        <h3 className="h5 mb-3">Lot</h3>
        <div className="table-responsive">
          <table className="table align-middle">
            <thead><tr><th>Lot ID</th><th>상품 ID</th><th>Lot 번호</th><th>제조일</th><th>유통기한</th><th>상태</th><th>제한 사유</th><th>상태 변경</th><th>수정 시각</th><th>작업</th></tr></thead>
            <tbody>
              {!loading && lots.length === 0 && <tr><td colSpan="10" className="empty-cell">조회된 Lot이 없습니다.</td></tr>}
              {lots.map((lot) => {
                const canRelease = lot.status === 'SUPPLY_RESTRICTED' && lot.expiry_date >= localToday()
                return <tr key={lot.lot_id}>
                  <td>{lot.lot_id}</td><td>{lot.product_id}</td><td>{lot.lot_number}</td><td>{formatValue(lot.manufactured_date)}</td><td>{lot.expiry_date}</td>
                  <td><span className={`status-badge status-${lot.status.toLowerCase()}`}>{lot.status}</span></td><td>{formatValue(lot.restriction_reason)}</td><td>{formatValue(lot.status_changed_at)}</td><td>{formatValue(lot.updated_at)}</td>
                  <td><div className="action-group">
                    {lot.status === 'AVAILABLE' && <button className="btn btn-sm btn-danger" disabled={pendingKey !== ''} onClick={() => runLotAction(lot, 'create')}>제한 등록</button>}
                    {lot.status === 'SUPPLY_RESTRICTED' && <><button className="btn btn-sm btn-outline-primary" disabled={pendingKey !== ''} onClick={() => runLotAction(lot, 'update')}>사유 수정</button><button className="btn btn-sm btn-outline-success" disabled={pendingKey !== '' || !canRelease} onClick={() => runLotAction(lot, 'delete')}>제한 해제</button></>}
                    {(lot.status === 'EXPIRED' || lot.status === 'EXHAUSTED') && <span className="text-secondary small">변경 불가</span>}
                  </div></td>
                </tr>
              })}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  )
}

export default RestrictionPage
