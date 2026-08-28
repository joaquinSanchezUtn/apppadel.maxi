import { Route, BrowserRouter as Router, Routes } from 'react-router-dom'
import { ComplejoGrilla } from './pages/ComplejoGrilla'
import { Hola } from './pages/Hola'
import { Proximamente } from './pages/Proximamente'
import './App.css'

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Hola />} />
        <Route path="/c/:slug" element={<ComplejoGrilla />} />
        <Route path="/proximamente" element={<Proximamente />} />
      </Routes>
    </Router>
  )
}

export default App
