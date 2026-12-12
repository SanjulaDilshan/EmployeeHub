import { useState } from "react";
import toast from "react-hot-toast";
import { authApi, extractErrorMessage } from "../api/employeeApi";

export default function AuthPage({ onLoginSuccess }) {
    const [mode, setMode] = useState("login");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [infoMessage, setInfoMessage] = useState("");

    const [loginForm, setLoginForm] = useState({ email: "", password: "" });
    const [registerForm, setRegisterForm] = useState({
        fullName: "",
        email: "",
        password: "",
        confirmPassword: ""
    });

    const handleLogin = async (e) => {
        e.preventDefault();
        setError("");
        setInfoMessage("");

        if (!loginForm.email.trim() || !loginForm.password) {
            setError("Email and password are required.");
            return;
        }

        try {
            setLoading(true);
            const res = await authApi.login({
                email: loginForm.email.trim(),
                password: loginForm.password
            });
            const data = res.data.data;
            toast.success(`Welcome back, ${data.fullName}!`);
            onLoginSuccess(data);
        } catch (err) {
            const msg = extractErrorMessage(err, "Invalid email or password.");
            setError(msg);
            toast.error(msg);
        } finally {
            setLoading(false);
        }
    };

    const handleRegister = async (e) => {
        e.preventDefault();
        setError("");
        setInfoMessage("");

        if (!registerForm.fullName.trim() || !registerForm.email.trim() || !registerForm.password) {
            setError("All fields are required.");
            return;
        }
        if (registerForm.password.length < 8) {
            setError("Password must be at least 8 characters.");
            return;
        }
        if (registerForm.password !== registerForm.confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        try {
            setLoading(true);
            const res = await authApi.register({
                fullName: registerForm.fullName.trim(),
                email: registerForm.email.trim(),
                password: registerForm.password
            });
            const msg = res.data.message || "Registration submitted. Please wait for admin approval.";
            setInfoMessage(msg);
            toast.success(msg);
            setRegisterForm({ fullName: "", email: "", password: "", confirmPassword: "" });
            setMode("login");
        } catch (err) {
            const msg = extractErrorMessage(err, "Registration failed.");
            setError(msg);
            toast.error(msg);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-wrapper">
            <div className="auth-card">
                <div className="auth-brand">
                    <img
                        className="brand-logo auth-logo"
                        src="/employeehub-logo.png"
                        alt="EmployeeHub"
                    />
                    <p>Workforce, Attendance, Leave & Payroll Platform</p>
                </div>

                <div className="auth-tabs">
                    <button
                        type="button"
                        className={`auth-tab ${mode === "login" ? "active" : ""}`}
                        onClick={() => {
                            setMode("login");
                            setError("");
                        }}
                    >
                        Sign In
                    </button>
                    <button
                        type="button"
                        className={`auth-tab ${mode === "register" ? "active" : ""}`}
                        onClick={() => {
                            setMode("register");
                            setError("");
                            setInfoMessage("");
                        }}
                    >
                        Request Access
                    </button>
                </div>

                {error && <div className="alert alert-error">{error}</div>}
                {infoMessage && <div className="alert alert-success">{infoMessage}</div>}

                {mode === "login" ? (
                    <form onSubmit={handleLogin} className="auth-form">
                        <div className="field-group">
                            <label>Email Address</label>
                            <input
                                type="email"
                                placeholder="name@company.com"
                                value={loginForm.email}
                                onChange={(e) => setLoginForm({ ...loginForm, email: e.target.value })}
                                autoComplete="email"
                            />
                        </div>

                        <div className="field-group">
                            <label>Password</label>
                            <input
                                type="password"
                                placeholder="Enter your password"
                                value={loginForm.password}
                                onChange={(e) => setLoginForm({ ...loginForm, password: e.target.value })}
                                autoComplete="current-password"
                            />
                        </div>

                        <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                            {loading ? "Signing in..." : "Sign In"}
                        </button>
                    </form>
                ) : (
                    <form onSubmit={handleRegister} className="auth-form">
                        <div className="field-group">
                            <label>Full Name</label>
                            <input
                                type="text"
                                placeholder="Jane Doe"
                                value={registerForm.fullName}
                                onChange={(e) => setRegisterForm({ ...registerForm, fullName: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Email Address</label>
                            <input
                                type="email"
                                placeholder="jane.doe@company.com"
                                value={registerForm.email}
                                onChange={(e) => setRegisterForm({ ...registerForm, email: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Password (min 8 characters)</label>
                            <input
                                type="password"
                                placeholder="Create a strong password"
                                value={registerForm.password}
                                onChange={(e) => setRegisterForm({ ...registerForm, password: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Confirm Password</label>
                            <input
                                type="password"
                                placeholder="Re-enter password"
                                value={registerForm.confirmPassword}
                                onChange={(e) => setRegisterForm({ ...registerForm, confirmPassword: e.target.value })}
                            />
                        </div>

                        <p className="muted-note">
                            New registrations remain pending until an administrator approves your account and assigns a role.
                        </p>

                        <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                            {loading ? "Submitting..." : "Submit Registration Request"}
                        </button>
                    </form>
                )}
            </div>
        </div>
    );
}
