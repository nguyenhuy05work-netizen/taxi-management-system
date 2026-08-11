import { useState } from "react";
import Sidebar from "./Sidebar";
import Navbar from "./Navbar";

function Layout({ children }) {
  const [collapsed, setCollapsed] = useState(false);

  return (
    <div className="app-shell">
      <Sidebar collapsed={collapsed} setCollapsed={setCollapsed} />

      <div
        className={`main-content${collapsed ? " main-content--collapsed" : ""}`}
      >
        <Navbar />
        <div className="page-content">{children}</div>
      </div>
    </div>
  );
}

export default Layout;