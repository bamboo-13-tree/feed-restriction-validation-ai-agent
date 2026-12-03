import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getApiErrorMessage, getBusinesses } from '../api/api.js'

function BusinessSelectPage({ onSelectBusiness }) {
  const navigate = useNavigate()
  const [businesses, setBusinesses] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    const loadBusinesses = async () => {
      setLoading(true)
      setError('')

      try {
        const response = await getBusinesses()
        if (active) setBusinesses(response.data)
      } catch (requestError) {
        if (active) setError(getApiErrorMessage(requestError))
      } finally {
        if (active) setLoading(false)
      }
    }

    loadBusinesses()
    return () => {
      active = false
    }
  }, [])

  const selectBusiness = (business) => {
    onSelectBusiness(business)
    navigate('/app/restrictions')
  }

  return (
    <main className="selection-page">
      <section className="selection-panel">
        <p className="app-eyebrow text-primary mb-2">AY FINAL PROJECT</p>
        <h1 className="display-6 fw-bold mb-3">사업자를 선택해 주세요</h1>
        <p className="text-secondary mb-4">
          선택한 사업자 ID를 기준으로 공급 제한, 재고와 출고 데이터를 구분합니다.
          이 선택은 로그인이나 권한 인증이 아닙니다.
        </p>

        {loading && <div className="alert alert-light">사업자 목록을 조회하고 있습니다.</div>}
        {error && <div className="alert alert-danger">{error}</div>}
        {!loading && !error && businesses.length === 0 && (
          <div className="alert alert-warning">조회된 사업자가 없습니다.</div>
        )}

        <div className="row g-3">
          {businesses.map((business) => (
            <div className="col-md-6 col-xl-4" key={business.business_id}>
              <button
                className="business-card text-start"
                onClick={() => selectBusiness(business)}
              >
                <span className="badge text-bg-light mb-3">{business.status}</span>
                <strong>{business.business_name}</strong>
                <span>사업자 ID {business.business_id}</span>
              </button>
            </div>
          ))}
        </div>
      </section>
    </main>
  )
}

export default BusinessSelectPage
