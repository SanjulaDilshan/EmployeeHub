import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import {
    authApi,
    extractErrorMessage,
    setUnauthorizedHandler,
    storage
} from "./api/employeeApi";
import AuthPage from "./components/AuthPage";
import DashboardView from "./components/DashboardView";
import EmployeesView from "./components/EmployeesView";
import DepartmentsView from "./components/DepartmentsView";
import AttendanceView from "./components/AttendanceView";
import LeavesView from "./components/LeavesView";
import SalariesView from "./components/SalariesView";
import AdminUsersView from "./components/AdminUsersView";
import "./App.css";

function App() {
    const [user, setUser] = useState(() => storage.getUser());
    const [activeTab, setActiveTab] = useState("dashboard");
    const [verifyingSession, setVerifyingSession] = useState(() => Boolean(storage.getToken()));

    const [showPasswordModal, setShowPasswordModal] = useState(false);
    const [passwordForm, setPasswordForm] = useState({
        currentPassword: "",
        newPassword: "",
        confirmPassword: ""
    });

    const handleForceLogout = () => {
        storage.clearSession();
        setUser(null);
        setActiveTab("dashboard");
    };

    useEffect(() => {
        setUnauthorizedHandler(handleForceLogout);
        const token = storage.getToken();
        if (!token) {
            setVerifyingSession(false);
            return;
        }
        authApi
            .me()
            .then((res) => {
                const me = res.data.data;
                const updatedUser = {
                    userId: me.id,
                    employeeId: me.employeeId,
                    email: me.email,
                    fullName: me.fullName,
                    role: me.role
                };
                storage.setSession(token, updatedUser);
                setUser(updatedUser);
            })
            .catch(() => {
                handleForceLogout();
            })
            .finally(() => {
                setVerifyingSession(false);
            });
    }, []);

    const handleLoginSuccess = (loginData) => {
        const userInfo = {
            userId: loginData.userId,
            employeeId: loginData.employeeId,
            email: loginData.email,
            fullName: loginData.fullName,
            role: loginData.role
        };
        storage.setSession(loginData.token, userInfo);
        setUser(userInfo);
        setActiveTab("dashboard");
    };

    const handleLogout = async () => {
        try {
            await authApi.logout();
        } catch {
            // Even if token already expired, proceed with local logout
        } finally {
            handleForceLogout();
            toast.success("Logged out successfully.");
        }
    };

    const handleChangePassword = async (e) => {
        e.preventDefault();
        if (!passwordForm.currentPassword || passwordForm.newPassword.length < 8) {
            toast.error("Enter current password and a new password (min 8 characters).");
            return;
        }
        if (passwordForm.newPassword !== passwordForm.confirmPassword) {
            toast.error("New passwords do not match.");
            return;
        }
        try {
            await authApi.changePassword({
                currentPassword: passwordForm.currentPassword,
                newPassword: passwordForm.newPassword
            });
            toast.success("Password updated successfully!");
            setShowPasswordModal(false);
            setPasswordForm({ currentPassword: "", newPassword: "", confirmPassword: "" });
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to update password."));
        }
    };

    if (verifyingSession) {
        return (
            <div className="auth-wrapper">
                <div className="panel">Verifying session...</div>
            </div>
        );
    }

    if (!user) {
        return <AuthPage onLoginSuccess={handleLoginSuccess} />;
    }

    const navItems = [
        { id: "dashboard", label: "Dashboard & Reports", roles: ["ADMIN", "HR", "EMPLOYEE"] },
        { id: "employees", label: "Employees", roles: ["ADMIN", "HR", "EMPLOYEE"] },
        { id: "departments", label: "Departments", roles: ["ADMIN", "HR", "EMPLOYEE"] },
        { id: "attendance", label: "Attendance", roles: ["ADMIN", "HR", "EMPLOYEE"] },
        { id: "leaves", label: "Leaves", roles: ["ADMIN", "HR", "EMPLOYEE"] },
        { id: "salaries", label: "Salaries & Payroll", roles: ["ADMIN", "HR", "EMPLOYEE"] },
        { id: "admin", label: "User Access (Admin)", roles: ["ADMIN"] }
    ].filter((item) => item.roles.includes(user.role));

    return (
        <div className="shell">
            <aside className="sidebar">
                <div className="sidebar-brand">
                    <div className="brand-badge">EH</div>
                    <div>
                        <h1>EmployeeHub</h1>
                        <span className="muted-text">HR & Workforce Suite</span>
                    </div>
                </div>

                <nav className="sidebar-nav">
                    {navItems.map((item) => (
                        <button
                            key={item.id}
                            className={`nav-item ${activeTab === item.id ? "active" : ""}`}
                            onClick={() => setActiveTab(item.id)}
                        >
                            {item.label}
                        </button>
                    ))}
                </nav>

                <div className="sidebar-footer">
                    <div className="user-card">
                        <strong>{user.fullName}</strong>
                        <span className="muted-text">{user.email}</span>
                        <span className="badge badge-info" style={{ marginTop: 6 }}>
                            {user.role}
                        </span>
                    </div>
                    <div className="sidebar-actions">
                        <button
                            className="btn btn-sm btn-secondary"
                            onClick={() => setShowPasswordModal(true)}
                        >
                            Password
                        </button>
                        <button className="btn btn-sm btn-danger" onClick={handleLogout}>
                            Logout
                        </button>
                    </div>
                </div>
            </aside>

            <main className="main-content">
                {activeTab === "dashboard" && (
                    <DashboardView user={user} onNavigate={setActiveTab} />
                )}
                {activeTab === "employees" && <EmployeesView user={user} />}
                {activeTab === "departments" && <DepartmentsView user={user} />}
                {activeTab === "attendance" && <AttendanceView user={user} />}
                {activeTab === "leaves" && <LeavesView user={user} />}
                {activeTab === "salaries" && <SalariesView user={user} />}
                {activeTab === "admin" && user.role === "ADMIN" && <AdminUsersView />}
            </main>

            {showPasswordModal && (
                <div className="modal-overlay" onClick={() => setShowPasswordModal(false)}>
                    <div className="modal-card" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h3>Change Password</h3>
                            <button
                                className="modal-close"
                                onClick={() => setShowPasswordModal(false)}
                            >
                                ×
                            </button>
                        </div>

                        <form onSubmit={handleChangePassword} className="auth-form">
                            <div className="field-group">
                                <label>Current Password</label>
                                <input
                                    type="password"
                                    value={passwordForm.currentPassword}
                                    onChange={(e) =>
                                        setPasswordForm({ ...passwordForm, currentPassword: e.target.value })
                                    }
                                />
                            </div>
                            <div className="field-group">
                                <label>New Password (min 8 chars)</label>
                                <input
                                    type="password"
                                    value={passwordForm.newPassword}
                                    onChange={(e) =>
                                        setPasswordForm({ ...passwordForm, newPassword: e.target.value })
                                    }
                                />
                            </div>
                            <div className="field-group">
                                <label>Confirm New Password</label>
                                <input
                                    type="password"
                                    value={passwordForm.confirmPassword}
                                    onChange={(e) =>
                                        setPasswordForm({ ...passwordForm, confirmPassword: e.target.value })
                                    }
                                />
                            </div>

                            <div className="form-actions" style={{ marginTop: 12 }}>
                                <button type="submit" className="btn btn-primary">
                                    Update Password
                                </button>
                                <button
                                    type="button"
                                    className="btn btn-secondary"
                                    onClick={() => setShowPasswordModal(false)}
                                >
                                    Cancel
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default App;
