import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { AuthProvider } from 'react-oidc-context';
import { Navigation } from './components/Navigation';
import { Home } from './pages/Home';
import { Callback } from './pages/Callback';
import 'bootstrap/dist/css/bootstrap.min.css';
import oidcConfig from "./context/oidcConfig.tsx";


function App() {
  return (
    <Router>
      <AuthProvider {...oidcConfig}>
        <Navigation />
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/callback" element={<Callback />} />
        </Routes>
      </AuthProvider>
    </Router>
  );
}

export default App;
