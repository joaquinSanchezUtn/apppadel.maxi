import { Route, BrowserRouter as Router, Routes } from 'react-router-dom'
import { Hola } from './pages/Hola'
import './App.css'

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Hola />} />
      </Routes>
    </Router>
  )
}

export default App
