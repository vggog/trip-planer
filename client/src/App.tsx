import React from 'react'
import { BrowserRouter, Routes, Route, useLocation, Navigate } from 'react-router-dom'
import Home from './pages/Home/Home'
import Login from './pages/Login/Login'
import Register from './pages/Register/Register'
import Header from './components/Header/Header'
import Guides from './pages/Guides/Guides'
import VerifyGuide from './pages/VerifyGuide/VerifyGuide'
import CreateTrip from './pages/CreateTrip/CreateTrip'
import Chats from './pages/Chats/Chats'
import TripDetails from './pages/TripDetail/TripDetail'
import MyTravels from './pages/MyTravels/MyTravels'
import GuideTrips from './pages/GuideTrips/GuideTrips'
import { AuthService } from './services/auth.service'

export default function App() {
  return (
    <BrowserRouter>
      <RoutesLayout />
    </BrowserRouter>
  )
}

function RoutesLayout() {
  const location = useLocation()
  const hideHeader = ['/login', '/register'].includes(location.pathname)

  const ProtectedRoute = ({ children }: { children: React.ReactElement }) => {
    if (!AuthService.isAuthenticated()) {
      return <Navigate to="/login" replace />
    }
    return children
  }

  return (
    <>
      {!hideHeader && <Header />}
      
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path='/admin/guides' element={<ProtectedRoute><Guides /></ProtectedRoute>} />
        <Route path="/verify" element={<ProtectedRoute><VerifyGuide /></ProtectedRoute>} />
        <Route path="/create-trip" element={<ProtectedRoute><CreateTrip /></ProtectedRoute>} />
        <Route path="/chats" element={<ProtectedRoute><Chats /></ProtectedRoute>} />
        <Route path="/trips/:id" element={< TripDetails />} />
        <Route path='/my-travels' element={<ProtectedRoute><MyTravels /></ProtectedRoute>} />
        <Route path="/guides/:guideId/trips" element={<GuideTrips />} />
      </Routes>
    </>
  )
}
