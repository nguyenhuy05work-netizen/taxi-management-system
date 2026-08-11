import { Link, useLocation } from "react-router-dom";
import {
  LayoutDashboard,
  Users,
  Car,
  Map,
  Menu,
  BarChart3,
  CarTaxiFront
} from "lucide-react";

function Sidebar({ collapsed, setCollapsed }) {
  const location = useLocation();

  const menu = [
    { name: "Dashboard", path: "/dashboard", icon: LayoutDashboard },
    { name: "Drivers", path: "/drivers", icon: Users },
    { name: "Vehicles", path: "/vehicles", icon: Car },
    { name: "Trips", path: "/trips", icon: Map },
    { name: "Statistics", path: "/statistics", icon: BarChart3 }
  ];

  return (
    <aside className={collapsed ? "sidebar collapsed" : "sidebar"}>
      <div
        className="toggle-btn"
        onClick={() => setCollapsed(!collapsed)}
        role="button"
        tabIndex={0}
        onKeyDown={(e) => {
          if (e.key === "Enter" || e.key === " ") {
            e.preventDefault();
            setCollapsed(!collapsed);
          }
        }}
        aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
      >
        <Menu size={22} strokeWidth={2} />
      </div>

      <div className="sidebar-brand">
        <div className="sidebar-brand-icon">
          <CarTaxiFront size={26} strokeWidth={2} />
        </div>
        {!collapsed && (
          <div className="sidebar-brand-text">
            <span className="sidebar-brand-title">Fleet</span>
            <span className="sidebar-brand-sub">Operations</span>
          </div>
        )}
      </div>

      <nav className="menu" aria-label="Main">
        <ul className="menu-list">
          {menu.map((item, index) => {
            const Icon = item.icon;
            const active = location.pathname === item.path;
            return (
              <li
                key={index}
                className={active ? "menu-item active" : "menu-item"}
              >
                <Link to={item.path}>
                  <Icon className="menu-icon" size={20} strokeWidth={2} />
                  {!collapsed && <span>{item.name}</span>}
                </Link>
              </li>
            );
          })}
        </ul>
      </nav>
    </aside>
  );
}

export default Sidebar;