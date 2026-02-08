import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { AuthProvider } from 'react-oidc-context';
import { Navigation } from './components/Navigation';
import { Items } from './pages/Items.tsx';
import { Callback } from './pages/Callback';
import { ItemForm } from './pages/ItemForm';
import 'bootstrap/dist/css/bootstrap.min.css';
import oidcConfig from "./context/oidcConfig.tsx";


function App() {
  return (
    <Router>
      <AuthProvider {...oidcConfig}>
        <Navigation />
        <Routes>
          <Route path="/" element={<Items />} />
          <Route path="/callback" element={<Callback />} />
          <Route path="/item/new" element={<ItemForm />} />
          <Route path="/item/:id" element={<ItemForm />} />
        </Routes>
      </AuthProvider>
    </Router>
  );
}

export default App;
