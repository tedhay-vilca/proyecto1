import {Routes, Route, Navigate} from 'react-router-dom'
import Storefront from './pages/Storefront'
import Login from './pages/Login'
import Admin from './pages/Admin'
import Guard from './components/Guard'

function App() {
    return (
        <Routes>
            <Route path="/" element={<Storefront/>}/>
            <Route path="/login" element={<Login/>}/>

            <Route
                path="/admin"
                element={
                    <Guard rolPermitido="ADMINISTRADOR">
                        <Admin/>
                    </Guard>
                }
            />

            <Route path="*" element={<Navigate to="/" replace/>}/>
        </Routes>
    )
}

export default App