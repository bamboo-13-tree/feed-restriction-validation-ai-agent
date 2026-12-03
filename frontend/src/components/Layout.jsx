import { NavLink, Outlet, useNavigate } from 'react-router-dom'

function Layout({ business, onChangeBusiness }) {
  const navigate = useNavigate()

  const changeBusiness = () => {
    onChangeBusiness()
    navigate('/', { replace: true })
  }

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="container-xl py-3 d-flex flex-wrap align-items-center gap-3">
          <div className="me-auto">
            <p className="app-eyebrow mb-1">AI 수요 예측 기반</p>
            <h1 className="h4 mb-0">배합사료 스마트 유통·재고관리</h1>
          </div>
          <div className="business-chip">
            <span>선택 사업자</span>
            <strong>{business.business_name}</strong>
            <small>ID {business.business_id}</small>
          </div>
          <button className="btn btn-outline-light btn-sm" onClick={changeBusiness}>
            사업자 변경
          </button>
        </div>
        <nav className="app-nav" aria-label="업무 메뉴">
          <div className="container-xl d-flex flex-wrap gap-2">
            <NavLink to="/app/restrictions" className="app-nav-link">
              공급 제한 관리
            </NavLink>
            <NavLink to="/app/inventory" className="app-nav-link">
              재고 관리
            </NavLink>
            <NavLink to="/app/shipments" className="app-nav-link">
              출고 관리
            </NavLink>
            <NavLink to="/app/ai" className="app-nav-link">
              AI 업무 지원
            </NavLink>
          </div>
        </nav>
      </header>
      <main className="container-xl py-4">
        <Outlet />
      </main>
    </div>
  )
}

export default Layout
