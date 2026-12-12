import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import { adminApi, extractErrorMessage } from "../api/employeeApi";

const INITIAL_USER_FORM = {
    fullName: "",
    email: "",
    password: "",
    role: "EMPLOYEE"
};

export default function AdminUsersView() {
    const [pendingUsers, setPendingUsers] = useState([]);
    const [allUsers, setAllUsers] = useState([]);
    const [approvalRoles, setApprovalRoles] = useState({});
    const [statusFilter, setStatusFilter] = useState("");
    const [loading, setLoading] = useState(false);

    const [showCreateForm, setShowCreateForm] = useState(false);
    const [createForm, setCreateForm] = useState(INITIAL_USER_FORM);

    const loadAdminData = async () => {
        try {
            setLoading(true);
            const [pendingRes, usersRes] = await Promise.all([
                adminApi.getPendingRegistrations(),
                adminApi.getUsers(statusFilter || null)
            ]);
            const pending = pendingRes.data.data || [];
            setPendingUsers(pending);
            setAllUsers(usersRes.data.data || []);

            const roleDefaults = {};
            pending.forEach((u) => {
                roleDefaults[u.id] = "EMPLOYEE";
            });
            setApprovalRoles((prev) => ({ ...roleDefaults, ...prev }));
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to load admin user data."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadAdminData();
    }, [statusFilter]);

    const handleApprove = async (userId) => {
        const role = approvalRoles[userId] || "EMPLOYEE";
        try {
            await adminApi.approveRegistration(userId, role);
            toast.success(`User approved with role ${role}.`);
            await loadAdminData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to approve registration."));
        }
    };

    const handleReject = async (userId) => {
        if (!window.confirm("Reject this registration request?")) return;
        try {
            await adminApi.rejectRegistration(userId);
            toast.success("Registration rejected.");
            await loadAdminData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to reject registration."));
        }
    };

    const handleCreateUser = async (e) => {
        e.preventDefault();
        if (!createForm.fullName.trim() || !createForm.email.trim() || createForm.password.length < 8) {
            toast.error("Name, valid email, and password (8+ chars) are required.");
            return;
        }
        try {
            await adminApi.createUser({
                fullName: createForm.fullName.trim(),
                email: createForm.email.trim(),
                password: createForm.password,
                role: createForm.role
            });
            toast.success("User created and approved!");
            setCreateForm(INITIAL_USER_FORM);
            setShowCreateForm(false);
            await loadAdminData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to create user."));
        }
    };

    const handleRoleChange = async (userId, role) => {
        try {
            await adminApi.updateUserRole(userId, role);
            toast.success("User role updated.");
            await loadAdminData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to update role."));
        }
    };

    const handleStatusToggle = async (u) => {
        const nextStatus = u.status === "APPROVED" ? "REJECTED" : "APPROVED";
        try {
            await adminApi.updateUserStatus(u.id, nextStatus);
            toast.success(`User status set to ${nextStatus}.`);
            await loadAdminData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to update user status."));
        }
    };

    return (
        <div className="view-stack">
            <div className="section-header">
                <div>
                    <h2>User Access & Registration Control</h2>
                    <p className="muted-text">
                        Admin-controlled user registration approvals, role assignment, and account activation.
                    </p>
                </div>
                <div className="header-actions">
                    <button
                        className={`btn ${showCreateForm ? "btn-danger" : "btn-primary"}`}
                        onClick={() => setShowCreateForm(!showCreateForm)}
                    >
                        {showCreateForm ? "Close Form" : "+ Create User"}
                    </button>
                    <button className="btn btn-secondary" onClick={loadAdminData}>
                        Refresh
                    </button>
                </div>
            </div>

            {showCreateForm && (
                <div className="panel">
                    <h3>Create Approved User Account</h3>
                    <form onSubmit={handleCreateUser} className="form-grid">
                        <div className="field-group">
                            <label>Full Name *</label>
                            <input
                                type="text"
                                value={createForm.fullName}
                                onChange={(e) => setCreateForm({ ...createForm, fullName: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Email *</label>
                            <input
                                type="email"
                                value={createForm.email}
                                onChange={(e) => setCreateForm({ ...createForm, email: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Temporary Password (min 8 chars) *</label>
                            <input
                                type="password"
                                value={createForm.password}
                                onChange={(e) => setCreateForm({ ...createForm, password: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Role *</label>
                            <select
                                value={createForm.role}
                                onChange={(e) => setCreateForm({ ...createForm, role: e.target.value })}
                            >
                                <option value="EMPLOYEE">EMPLOYEE</option>
                                <option value="HR">HR</option>
                                <option value="ADMIN">ADMIN</option>
                            </select>
                        </div>

                        <div className="form-actions full-span">
                            <button type="submit" className="btn btn-primary">
                                Create User
                            </button>
                            <button
                                type="button"
                                className="btn btn-secondary"
                                onClick={() => setShowCreateForm(false)}
                            >
                                Cancel
                            </button>
                        </div>
                    </form>
                </div>
            )}

            {/* Pending Approvals */}
            <div className="panel">
                <h3>Pending Registration Requests ({pendingUsers.length})</h3>
                {pendingUsers.length === 0 ? (
                    <p className="muted-text">No pending registration requests.</p>
                ) : (
                    <div className="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Full Name</th>
                                    <th>Email</th>
                                    <th>Requested At</th>
                                    <th>Assign Role</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {pendingUsers.map((u) => (
                                    <tr key={u.id}>
                                        <td>
                                            <strong>{u.fullName}</strong>
                                        </td>
                                        <td>{u.email}</td>
                                        <td>{u.createdAt ? new Date(u.createdAt).toLocaleString() : "-"}</td>
                                        <td>
                                            <select
                                                value={approvalRoles[u.id] || "EMPLOYEE"}
                                                onChange={(e) =>
                                                    setApprovalRoles({
                                                        ...approvalRoles,
                                                        [u.id]: e.target.value
                                                    })
                                                }
                                            >
                                                <option value="EMPLOYEE">EMPLOYEE</option>
                                                <option value="HR">HR</option>
                                            </select>
                                        </td>
                                        <td>
                                            <div className="row-actions">
                                                <button
                                                    className="btn btn-sm btn-success"
                                                    onClick={() => handleApprove(u.id)}
                                                >
                                                    Approve
                                                </button>
                                                <button
                                                    className="btn btn-sm btn-danger"
                                                    onClick={() => handleReject(u.id)}
                                                >
                                                    Reject
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>

            {/* All Users */}
            <div className="panel">
                <div className="panel-header">
                    <h3>All System Users ({allUsers.length})</h3>
                    <select
                        value={statusFilter}
                        onChange={(e) => setStatusFilter(e.target.value)}
                        className="compact-select"
                    >
                        <option value="">All Statuses</option>
                        <option value="APPROVED">APPROVED</option>
                        <option value="PENDING">PENDING</option>
                        <option value="REJECTED">REJECTED</option>
                    </select>
                </div>

                {loading ? (
                    <p>Loading users...</p>
                ) : (
                    <div className="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                    <th>Linked Employee</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {allUsers.map((u) => (
                                    <tr key={u.id}>
                                        <td>{u.fullName}</td>
                                        <td>{u.email}</td>
                                        <td>
                                            <select
                                                value={u.role}
                                                onChange={(e) => handleRoleChange(u.id, e.target.value)}
                                            >
                                                <option value="EMPLOYEE">EMPLOYEE</option>
                                                <option value="HR">HR</option>
                                                <option value="ADMIN">ADMIN</option>
                                            </select>
                                        </td>
                                        <td>
                                            <span
                                                className={`badge ${
                                                    u.status === "APPROVED"
                                                        ? "badge-success"
                                                        : u.status === "PENDING"
                                                        ? "badge-warning"
                                                        : "badge-danger"
                                                }`}
                                            >
                                                {u.status}
                                            </span>
                                        </td>
                                        <td>{u.employeeId ? `EMP #${u.employeeId}` : "Not linked"}</td>
                                        <td>
                                            {u.status !== "PENDING" && (
                                                <button
                                                    className={`btn btn-sm ${
                                                        u.status === "APPROVED" ? "btn-warning" : "btn-success"
                                                    }`}
                                                    onClick={() => handleStatusToggle(u)}
                                                >
                                                    {u.status === "APPROVED" ? "Disable" : "Enable"}
                                                </button>
                                            )}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>
        </div>
    );
}
