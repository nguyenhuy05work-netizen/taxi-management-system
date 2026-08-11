import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { register } from "../services/authService";

function RegisterPage() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    username: "",
    password: "",
    phone: ""
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  };

  const handleRegister = async (e) => {
    e.preventDefault();

    if (!form.username.trim() || !form.password) {
      setError("Vui lòng nhập username và mật khẩu.");
      return;
    }

    if (form.password.length < 6) {
      setError("Mật khẩu phải ít nhất 6 ký tự");
      return;
    }

    if (form.phone && !/^[0-9]{9,11}$/.test(form.phone)) {
      setError("Số điện thoại không hợp lệ");
      return;
    }

    setError("");
    setLoading(true);

    try {
      const { data } = await register({
        username: form.username.trim(),
        password: form.password,
        phone: form.phone.trim() || null
      });

      if (data?.username) {
        navigate("/");
        return;
      }

      setError("Đăng ký không thành công.");
    } catch (err) {
      const raw = err.response?.data;
      const msg =
        (typeof raw === "string" ? raw : raw?.message) ||
        err.message ||
        "Không kết nối được server.";
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-box">
        <h2>Register Admin</h2>

        <p className="auth-hint">
          Tài khoản mới có vai trò <strong>khách hàng</strong>. Để dùng bảng quản trị, hãy đăng nhập bằng{" "}
          <strong>admin</strong> / <strong>admin123</strong>.
        </p>

        {error && <p className="auth-error">{error}</p>}

        <form onSubmit={handleRegister}>
          <input
            className="auth-input"
            type="text"
            name="username"
            placeholder="Username"
            autoComplete="username"
            value={form.username}
            onChange={handleChange}
          />

          <input
            className="auth-input"
            type="password"
            name="password"
            placeholder="Password"
            autoComplete="new-password"
            value={form.password}
            onChange={handleChange}
          />

          <input
            className="auth-input"
            type="text"
            name="phone"
            placeholder="Số điện thoại (tuỳ chọn — API chưa lưu)"
            value={form.phone}
            onChange={handleChange}
          />

          <button className="auth-button" type="submit" disabled={loading}>
            {loading ? "Đang gửi…" : "Register"}
          </button>
        </form>

        <p className="auth-link">
          Đã có tài khoản? <Link to="/">Login</Link>
        </p>
      </div>
    </div>
  );
}

export default RegisterPage;
