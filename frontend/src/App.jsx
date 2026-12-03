import { useState } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import AiPage from './pages/AiPage.jsx'
import BusinessSelectPage from './pages/BusinessSelectPage.jsx'
import InventoryPage from './pages/InventoryPage.jsx'
import RestrictionPage from './pages/RestrictionPage.jsx'
import ShipmentDetailPage from './pages/ShipmentDetailPage.jsx'
import ShipmentListPage from './pages/ShipmentListPage.jsx'

function App() {
  const [selectedBusiness, setSelectedBusiness] = useState(null)

  const protectedLayout = selectedBusiness ? (
    <Layout
      business={selectedBusiness}
      onChangeBusiness={() => setSelectedBusiness(null)}
    />
  ) : (
    <Navigate to="/" replace />
  )

  return (
    <Routes>
      <Route
        path="/"
        element={
          <BusinessSelectPage onSelectBusiness={setSelectedBusiness} />
        }
      />
      <Route path="/app" element={protectedLayout}>
        <Route index element={<Navigate to="restrictions" replace />} />
        <Route
          path="restrictions"
          element={<RestrictionPage business={selectedBusiness} />}
        />
        <Route
          path="inventory"
          element={<InventoryPage business={selectedBusiness} />}
        />
        <Route
          path="shipments"
          element={<ShipmentListPage business={selectedBusiness} />}
        />
        <Route
          path="shipments/:shipmentId"
          element={<ShipmentDetailPage business={selectedBusiness} />}
        />
        <Route path="ai" element={<AiPage business={selectedBusiness} />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default App
