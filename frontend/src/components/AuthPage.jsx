import { useState } from "react";
import toast from "react-hot-toast";
import { authApi, extractErrorMessage } from "../api/employeeApi";

export default function AuthPage({ onLoginSuccess }) {
    const [mode, setMode] = useState("login"); // "login" | "register" | "forgot"
    const [forgotStep, setForgotStep] = useState("email"); // "email" | "otp" | "reset"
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
    const [forgotForm, setForgotForm] = useState({
        email: "",
        otp: "",
        resetToken: "",
        newPassword: "",
        confirmPassword: ""
    });

    const resetForgotFlow = (prefillEmail = "") => {
        setForgotStep("email");
        setForgotForm({
            email: prefillEmail,
            otp: "",
            resetToken: "",
            newPassword: "",
            confirmPassword: ""
        });
        setError("");
        setInfoMessage("");
    };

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

    const handleSendOtp = async (e) => {
        if (e) e.preventDefault();
        setError("");
        setInfoMessage("");

        const email = forgotForm.email.trim();
        if (!email) {
            setError("Email address is required.");
            return;
        }

        try {
            setLoading(true);
            const res = await authApi.forgotPassword({ email });
            const msg = res.data.message || "Password reset OTP has been sent to your email.";
            setInfoMessage(msg);
            toast.success(msg);
            setForgotForm((prev) => ({ ...prev, otp: "", resetToken: "" }));
            setForgotStep("otp");
        } catch (err) {
            const msg = extractErrorMessage(err, "Failed to send OTP.");
            setError(msg);
            toast.error(msg);
        } finally {
            setLoading(false);
        }
    };

    const handleVerifyOtp = async (e) => {
        e.preventDefault();
        setError("");
        setInfoMessage("");

        const otp = forgotForm.otp.trim();
        if (!/^\d{6}$/.test(otp)) {
            setError("Please enter the 6-digit OTP sent to your email.");
            return;
        }

        try {
            setLoading(true);
            const res = await authApi.verifyResetOtp({
                email: forgotForm.email.trim(),
                otp
            });
            const resetToken = res.data.data;
            const msg = res.data.message || "OTP verified successfully. You can now reset your password.";
            setForgotForm((prev) => ({ ...prev, resetToken }));
            setInfoMessage(msg);
            toast.success("OTP verified!");
            setForgotStep("reset");
        } catch (err) {
            const msg = extractErrorMessage(err, "Invalid or expired OTP.");
            setError(msg);
            toast.error(msg);
        } finally {
            setLoading(false);
        }
    };

    const handleResetPassword = async (e) => {
        e.preventDefault();
        setError("");
        setInfoMessage("");

        if (!forgotForm.newPassword || forgotForm.newPassword.length < 8) {
            setError("New password must be at least 8 characters.");
            return;
        }
        if (forgotForm.newPassword !== forgotForm.confirmPassword) {
            setError("Passwords do not match.");
            return;
        }
        if (!forgotForm.resetToken) {
            setError("Reset token missing. Please verify your OTP again.");
            setForgotStep("otp");
            return;
        }

        try {
            setLoading(true);
            const email = forgotForm.email.trim();
            const res = await authApi.resetPassword({
                resetToken: forgotForm.resetToken,
                newPassword: forgotForm.newPassword
            });
            const msg = res.data.message || "Password reset successfully. Please log in with your new password.";
            toast.success(msg);
            setLoginForm({ email, password: "" });
            resetForgotFlow("");
            setInfoMessage(msg);
            setMode("login");
        } catch (err) {
            const msg = extractErrorMessage(err, "Failed to reset password.");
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

                {mode !== "forgot" && (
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
                )}

                {error && <div className="alert alert-error">{error}</div>}
                {infoMessage && <div className="alert alert-success">{infoMessage}</div>}

                {mode === "login" && (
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

                        <div className="auth-link-row">
                            <button
                                type="button"
                                className="auth-link-btn"
                                onClick={() => {
                                    resetForgotFlow(loginForm.email.trim());
                                    setMode("forgot");
                                }}
                            >
                                Forgot Password?
                            </button>
                        </div>

                        <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                            {loading ? "Signing in..." : "Sign In"}
                        </button>
                    </form>
                )}

                {mode === "register" && (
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

                {mode === "forgot" && (
                    <div className="forgot-flow">
                        <div className="forgot-header">
                            <h3>Reset Password</h3>
                            <span className="step-indicator">
                                Step {forgotStep === "email" ? "1" : forgotStep === "otp" ? "2" : "3"} of 3
                            </span>
                        </div>

                        {forgotStep === "email" && (
                            <form onSubmit={handleSendOtp} className="auth-form">
                                <p className="muted-note">
                                    Enter your registered email address and we will send you a 6-digit OTP code.
                                </p>
                                <div className="field-group">
                                    <label>Email Address</label>
                                    <input
                                        type="email"
                                        placeholder="name@company.com"
                                        value={forgotForm.email}
                                        onChange={(e) =>
                                            setForgotForm({ ...forgotForm, email: e.target.value })
                                        }
                                        autoComplete="email"
                                    />
                                </div>
                                <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                                    {loading ? "Sending OTP..." : "Send OTP"}
                                </button>
                            </form>
                        )}

                        {forgotStep === "otp" && (
                            <form onSubmit={handleVerifyOtp} className="auth-form">
                                <p className="muted-note">
                                    Enter the 6-digit OTP sent to <strong>{forgotForm.email}</strong>.
                                </p>
                                <div className="field-group">
                                    <label>6-Digit OTP</label>
                                    <input
                                        type="text"
                                        inputMode="numeric"
                                        maxLength={6}
                                        className="otp-input"
                                        placeholder="123456"
                                        value={forgotForm.otp}
                                        onChange={(e) =>
                                            setForgotForm({
                                                ...forgotForm,
                                                otp: e.target.value.replace(/\D/g, "").slice(0, 6)
                                            })
                                        }
                                    />
                                </div>
                                <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                                    {loading ? "Verifying..." : "Verify OTP"}
                                </button>
                                <div className="forgot-actions">
                                    <button
                                        type="button"
                                        className="auth-link-btn"
                                        disabled={loading}
                                        onClick={() => handleSendOtp()}
                                    >
                                        Resend OTP
                                    </button>
                                    <button
                                        type="button"
                                        className="auth-link-btn"
                                        disabled={loading}
                                        onClick={() => {
                                            setForgotStep("email");
                                            setError("");
                                            setInfoMessage("");
                                        }}
                                    >
                                        Change Email
                                    </button>
                                </div>
                            </form>
                        )}

                        {forgotStep === "reset" && (
                            <form onSubmit={handleResetPassword} className="auth-form">
                                <p className="muted-note">
                                    Create a new password for <strong>{forgotForm.email}</strong>.
                                </p>
                                <div className="field-group">
                                    <label>New Password (min 8 characters)</label>
                                    <input
                                        type="password"
                                        placeholder="Enter new password"
                                        value={forgotForm.newPassword}
                                        onChange={(e) =>
                                            setForgotForm({ ...forgotForm, newPassword: e.target.value })
                                        }
                                        autoComplete="new-password"
                                    />
                                </div>
                                <div className="field-group">
                                    <label>Confirm New Password</label>
                                    <input
                                        type="password"
                                        placeholder="Re-enter new password"
                                        value={forgotForm.confirmPassword}
                                        onChange={(e) =>
                                            setForgotForm({ ...forgotForm, confirmPassword: e.target.value })
                                        }
                                        autoComplete="new-password"
                                    />
                                </div>
                                <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                                    {loading ? "Resetting..." : "Reset Password"}
                                </button>
                            </form>
                        )}

                        <div className="forgot-footer">
                            <button
                                type="button"
                                className="auth-link-btn"
                                onClick={() => {
                                    resetForgotFlow("");
                                    setMode("login");
                                }}
                            >
                                ← Back to Sign In
                            </button>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}
