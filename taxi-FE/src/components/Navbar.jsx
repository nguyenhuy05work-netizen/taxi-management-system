import { Bell, LogOut, User } from "lucide-react";
import { useLocation, useNavigate } from "react-router-dom";
import { logout } from "../services/authService";

const PAGE_TITLES = {
  "/dashboard": "Dashboard",
  "/drivers": "Drivers",
  "/add-driver": "Add driver",
  "/vehicles": "Vehicles",
  "/add-vehicle": "Add vehicle",
  "/trips": "Trips",
  "/statistics": "Statistics"
};

function Navbar() {
  const { pathname } = useLocation();
  const navigate = useNavigate();
  const title = PAGE_TITLES[pathname] ?? "Fleet";

  const handleLogout = () => {
    logout();
    navigate("/", { replace: true });
  };

  return (
    <header className="navbar">
      <div className="navbar-left">
        <p className="navbar-kicker">Overview</p>
        <h1 className="navbar-title">{title}</h1>
      </div>

      <div className="navbar-right">
        <button type="button" className="nav-icon-btn" aria-label="Notifications">
          <Bell className="nav-icon" size={20} strokeWidth={2} />
        </button>

        <button
          type="button"
          className="nav-icon-btn"
          aria-label="Đăng xuất"
          onClick={handleLogout}
          title="Đăng xuất"
        >
          <LogOut className="nav-icon" size={20} strokeWidth={2} />
        </button>

        <div className="user-chip">
          <span className="user-avatar" aria-hidden>
            <User size={18} strokeWidth={2} />
          </span>
          <span className="user-name">Admin</span>
        </div>
      </div>
    </header>
  );
}

export default Navbar;