import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { login } from "../services/authService";

function LoginPage() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const location = useLocation();
  const [error, setError] = useState(location.state?.error || "");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");

    if (!username.trim() || !password) {
      setError("Vui lòng nhập username và mật khẩu.");
      return;
    }

    setLoading(true);
    try {
      const { data } = await login({
        username: username.trim(),
        password
      });

      if (data?.token) {
        localStorage.setItem("token", data.token);
        if (data?.role) {
          localStorage.setItem("role", data.role);
        }
        if (data?.role && data.role !== "ADMIN") {
          localStorage.removeItem("token");
          localStorage.removeItem("role");
          setError("Tài khoản này không có quyền vào trang quản trị.");
          return;
        }
        navigate("/dashboard");
        return;
      }

      setError(data?.message || "Đăng nhập thất bại.");
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        (typeof err.response?.data === "string"
          ? err.response.data
          : null) ||
        err.message ||
        "Không kết nối được server. Hãy chạy taxi-BE (port 8080).";
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-box">
        <h2>Taxi Admin Login</h2>

        <p className="auth-hint">
          Tài khoản quản trị mặc định: <strong>admin</strong> / <strong>admin123</strong>
          <br />
          (Đăng ký qua trang Register là khách hàng — không vào được bảng quản trị.)
        </p>

        {error && <p className="auth-error">{error}</p>}

        <form onSubmit={handleLogin}>
          <input
            className="auth-input"
            type="text"
            placeholder="Username"
            autoComplete="username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
          />

          <input
            className="auth-input"
            type="password"
            placeholder="Password"
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />

          <button className="auth-button" type="submit" disabled={loading}>
            {loading ? "Đang đăng nhập…" : "Login"}
          </button>
        </form>

        <p className="auth-link">
          Chưa có tài khoản? <Link to="/register">Register</Link>
        </p>
      </div>
    </div>
  );
}

export default LoginPage;
