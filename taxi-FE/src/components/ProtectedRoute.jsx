import { Navigate, useLocation } from "react-router-dom";

function ProtectedRoute({ children }) {
  const token = localStorage.getItem("token");
  const role = localStorage.getItem("role");
  const location = useLocation();

  if (!token) {
    return <Navigate to="/" replace state={{ from: location }} />;
  }

  if (role && role !== "ADMIN") {
    return (
      <Navigate
        to="/"
        replace
        state={{ from: location, error: "Tài khoản này không có quyền quản trị." }}
      />
    );
  }

  return children;
}

export default ProtectedRoute;
