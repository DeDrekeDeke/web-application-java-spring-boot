import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Home from "./pages/Home";
import GetPack from "./pages/GetPack";
import Shop from "./pages/Shop";
import Profile from "./pages/Profile";
import Inventory from "./pages/Inventory";
import Login from "./pages/Login";
import SignUp from "./pages/SignUp";
import Confirmation from "./pages/Confirmation";
import NoPage from "./pages/NoPage";
import PackShowcase from "./pages/PackShowcase"; // Import PackShowcase
import Admin from './pages/Admin';
import { CollectionProvider } from './pages/CollectionContext';
import './App.css';
import  {useAuth} from "./contexts/authProvider";
import NavBar from "./components/NavBar";
import  Background  from "./pages/Background.js";
import Bets from "./pages/bets/Bets.js";
import RequestPasswordReset from "./pages/RequestPasswordReset";
import ResetPassword from "./pages/ResetPassword";
import CreateBet from "./pages/bets/create/CreateBet.js";
import { useSock } from "./contexts/sockProvider.js";
import { useEffect } from "react";


function RouteGuard({children, type = "public"}) {
    const { isAuthenticated, user, loading } = useAuth();

    if (loading) {
      return <>Loading</>
    }

    switch (type) {
      case "protected":
        return isAuthenticated ? children : <Navigate to="/login" replace/>
      case "public":
        return children
      case "publicOnly":
        return !isAuthenticated ? children : <Navigate to="/" replace/>
      case "admin":
        if (!isAuthenticated) return <Navigate to="/login" replace />;
        return user?.isAdmin ? children : <Navigate to="/" replace />;
      default:
        break
    }
}

export default function App() {
    const {loading, token, updateBalance } = useAuth();

    const {connect} = useSock()
    useEffect(() => {
      if(!loading) {
        connect(token, updateBalance);
      }
    }, [connect, loading]);

    const routes = [
      { path: "/", element: <Home />, type: "protected" },
      { path: "/packshowcase", element: <PackShowcase />, type: "protected" },
      { path: "/bets", element: <Bets />, type: "public" },
      { path: "/login", element: <Login />, type: "publicOnly" },
      { path: "/signup", element: <SignUp />, type: "publicOnly" },
      { path: "/confirmation", element: <Confirmation />, type: "publicOnly" },
      { path: "/getpack", element: <GetPack />, type: "protected" },
      { path: "/shop", element: <Shop />, type: "protected" },
      { path: "/profile", element: <Profile />, type: "protected" },
      { path: "/inventory", element: <Inventory />, type: "protected" },
      { path: "/bets/create", element: <CreateBet />, type: "protected" },
      { path: "/admin", element: <Admin />, type: "admin" },
      { path: "/request-password-reset", element: <RequestPasswordReset />, type: "publicOnly" },
      { path: "/reset-password", element: <ResetPassword />, type: "publicOnly" },
    ]



    return (
      <>
        <Background/>
        <title>Kartech</title>
        <div className="whole-page">
        <CollectionProvider>
              <BrowserRouter>
                <NavBar />

                  <Routes>
                      {routes.map(({ path, element, type }) => (
                        <Route
                          key={path}
                          path={path}
                          element={<RouteGuard type={type}>{element}</RouteGuard>}
                        />
                      ))}
                      <Route path="*" element={<NoPage />} />
                  </Routes>
              </BrowserRouter>
          </CollectionProvider>
        </div>

      </>
    );
}

// const root = ReactDOM.createRoot(document.getElementById('root'));
// root.render(<App />);
