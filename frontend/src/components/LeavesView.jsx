import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import { employeeApi, extractErrorMessage, leaveApi } from "../api/employeeApi";

const INITIAL_LEAVE = {
    employeeId: "",
    leaveType: "ANNUAL",
    startDate: new Date().toISOString().slice(0, 10),
    endDate: new Date().toISOString().slice(0, 10),
    reason: ""
};

export default function LeavesView({ user }) {
    const canManage = user?.role === "ADMIN" || user?.role === "HR";

    const [requests, setRequests] = useState([]);
    const [balances, setBalances] = useState([]);
    const [employees, setEmployees] = useState([]);
    const [loading, setLoading] = useState(false);

    const [showForm, setShowForm] = useState(false);
    const [leaveForm, setLeaveForm] = useState(INITIAL_LEAVE);

    const [filters, setFilters] = useState({
        employeeId: "",
        status: "",
        leaveType: ""
    });
    const [balanceEmployeeId, setBalanceEmployeeId] = useState(
        user?.employeeId ? String(user.employeeId) : ""
    );

    const [reviewModal, setReviewModal] = useState(null);
    const [reviewComment, setReviewComment] = useState("");

    const loadLeaves = async () => {
        try {
            setLoading(true);
            const reqParams = {};
            if (filters.employeeId) reqParams.employeeId = filters.employeeId;
            if (filters.status) reqParams.status = filters.status;
            if (filters.leaveType) reqParams.leaveType = filters.leaveType;

            const balParams = {};
            if (canManage && balanceEmployeeId) {
                balParams.employeeId = balanceEmployeeId;
            }

            const calls = [
                leaveApi.getHistory(reqParams),
                leaveApi.getBalances(balParams)
            ];
            if (canManage) {
                calls.push(employeeApi.getAll({ status: "ACTIVE" }));
            }

            const results = await Promise.all(calls);
            setRequests(results[0].data.data || []);
            setBalances(results[1].data.data || []);
            if (canManage && results[2]) {
                setEmployees(results[2].data.data || []);
            }
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to load leave records."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadLeaves();
    }, [filters.employeeId, filters.status, filters.leaveType, balanceEmployeeId]);

    const computeDays = () => {
        if (!leaveForm.startDate || !leaveForm.endDate) return 0;
        const start = new Date(leaveForm.startDate);
        const end = new Date(leaveForm.endDate);
        const diff = Math.round((end - start) / (1000 * 60 * 60 * 24)) + 1;
        return diff > 0 ? diff : 0;
    };

    const handleSubmitLeave = async (e) => {
        e.preventDefault();
        if (!leaveForm.startDate || !leaveForm.endDate || !leaveForm.reason.trim()) {
            toast.error("Please provide start date, end date, and reason.");
            return;
        }
        if (computeDays() <= 0) {
            toast.error("End date must be on or after start date.");
            return;
        }

        try {
            await leaveApi.submit({
                employeeId: canManage && leaveForm.employeeId ? Number(leaveForm.employeeId) : null,
                leaveType: leaveForm.leaveType,
                startDate: leaveForm.startDate,
                endDate: leaveForm.endDate,
                reason: leaveForm.reason.trim()
            });
            toast.success("Leave request submitted!");
            setShowForm(false);
            setLeaveForm(INITIAL_LEAVE);
            await loadLeaves();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to submit leave request."));
        }
    };

    const handleReviewSubmit = async (e) => {
        e.preventDefault();
        if (!reviewModal) return;
        try {
            if (reviewModal.action === "approve") {
                await leaveApi.approve(reviewModal.request.id, reviewComment.trim() || null);
                toast.success("Leave request approved!");
            } else {
                await leaveApi.reject(reviewModal.request.id, reviewComment.trim() || null);
                toast.success("Leave request rejected.");
            }
            setReviewModal(null);
            setReviewComment("");
            await loadLeaves();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to review leave request."));
        }
    };

    const handleCancelLeave = async (id) => {
        if (!window.confirm("Cancel this pending leave request?")) return;
        try {
            await leaveApi.cancel(id);
            toast.success("Leave request cancelled.");
            await loadLeaves();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to cancel leave request."));
        }
    };

    const statusBadge = (status) => {
        switch (status) {
            case "APPROVED":
                return "badge-success";
            case "REJECTED":
                return "badge-danger";
            case "CANCELLED":
                return "badge-muted";
            default:
                return "badge-warning";
        }
    };

    const displayedBalances =
        canManage && !balanceEmployeeId ? balances.slice(0, 12) : balances;

    return (
        <div className="view-stack">
            <div className="section-header">
                <div>
                    <h2>Leave Management</h2>
                    <p className="muted-text">
                        Submit leave requests, track remaining leave balances, and manage HR approvals.
                    </p>
                </div>
                <div className="header-actions">
                    {(user?.employeeId || canManage) && (
                        <button
                            className={`btn ${showForm ? "btn-danger" : "btn-primary"}`}
                            onClick={() => setShowForm(!showForm)}
                        >
                            {showForm ? "Close Form" : "+ Submit Leave Request"}
                        </button>
                    )}
                    <button className="btn btn-secondary" onClick={loadLeaves}>
                        Refresh
                    </button>
                </div>
            </div>

            {/* Leave Balances */}
            <div className="panel">
                <div className="panel-header">
                    <h3>Remaining Leave Balances ({new Date().getFullYear()})</h3>
                    {canManage && (
                        <select
                            value={balanceEmployeeId}
                            onChange={(e) => setBalanceEmployeeId(e.target.value)}
                            className="compact-select"
                        >
                            <option value="">All Employees (Summary)</option>
                            {employees.map((emp) => (
                                <option key={emp.id} value={emp.id}>
                                    {emp.fullName} ({emp.employeeCode})
                                </option>
                            ))}
                        </select>
                    )}
                </div>

                {displayedBalances.length === 0 ? (
                    <p className="muted-text">
                        {user?.employeeId || canManage
                            ? "No leave balance records found."
                            : "No employee profile linked to your account yet."}
                    </p>
                ) : (
                    <div className="kpi-grid compact">
                        {displayedBalances.map((b) => (
                            <div key={b.id} className="mini-stat balance-card">
                                <span>
                                    {canManage && !balanceEmployeeId ? `${b.employeeName} — ` : ""}
                                    {b.leaveType}
                                </span>
                                <strong className="text-green">
                                    {b.remainingDays} days left
                                </strong>
                                <small className="muted-text">
                                    Used {b.usedDays} of {b.totalAllocated} allocated
                                </small>
                            </div>
                        ))}
                    </div>
                )}
            </div>

            {/* Submit Leave Form */}
            {showForm && (
                <div className="panel">
                    <h3>Submit Leave Request</h3>
                    <form onSubmit={handleSubmitLeave} className="form-grid">
                        {canManage && (
                            <div className="field-group">
                                <label>Employee (leave blank for yourself)</label>
                                <select
                                    value={leaveForm.employeeId}
                                    onChange={(e) =>
                                        setLeaveForm({ ...leaveForm, employeeId: e.target.value })
                                    }
                                >
                                    <option value="">-- My Profile --</option>
                                    {employees.map((emp) => (
                                        <option key={emp.id} value={emp.id}>
                                            {emp.fullName} ({emp.employeeCode})
                                        </option>
                                    ))}
                                </select>
                            </div>
                        )}

                        <div className="field-group">
                            <label>Leave Type *</label>
                            <select
                                value={leaveForm.leaveType}
                                onChange={(e) => setLeaveForm({ ...leaveForm, leaveType: e.target.value })}
                            >
                                <option value="ANNUAL">ANNUAL</option>
                                <option value="SICK">SICK</option>
                                <option value="CASUAL">CASUAL</option>
                                <option value="UNPAID">UNPAID</option>
                            </select>
                        </div>

                        <div className="field-group">
                            <label>Start Date *</label>
                            <input
                                type="date"
                                value={leaveForm.startDate}
                                onChange={(e) => setLeaveForm({ ...leaveForm, startDate: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>End Date * ({computeDays()} day(s))</label>
                            <input
                                type="date"
                                value={leaveForm.endDate}
                                onChange={(e) => setLeaveForm({ ...leaveForm, endDate: e.target.value })}
                            />
                        </div>

                        <div className="field-group full-span">
                            <label>Reason *</label>
                            <textarea
                                rows={2}
                                placeholder="Describe the reason for leave..."
                                value={leaveForm.reason}
                                onChange={(e) => setLeaveForm({ ...leaveForm, reason: e.target.value })}
                            />
                        </div>

                        <div className="form-actions full-span">
                            <button type="submit" className="btn btn-primary">
                                Submit Request
                            </button>
                            <button
                                type="button"
                                className="btn btn-secondary"
                                onClick={() => setShowForm(false)}
                            >
                                Cancel
                            </button>
                        </div>
                    </form>
                </div>
            )}

            {/* Filters */}
            <div className="panel filter-bar">
                <div className="filter-controls">
                    {canManage && (
                        <select
                            value={filters.employeeId}
                            onChange={(e) => setFilters({ ...filters, employeeId: e.target.value })}
                        >
                            <option value="">All Employees</option>
                            {employees.map((emp) => (
                                <option key={emp.id} value={emp.id}>
                                    {emp.fullName}
                                </option>
                            ))}
                        </select>
                    )}

                    <select
                        value={filters.status}
                        onChange={(e) => setFilters({ ...filters, status: e.target.value })}
                    >
                        <option value="">All Statuses</option>
                        <option value="PENDING">PENDING</option>
                        <option value="APPROVED">APPROVED</option>
                        <option value="REJECTED">REJECTED</option>
                        <option value="CANCELLED">CANCELLED</option>
                    </select>

                    <select
                        value={filters.leaveType}
                        onChange={(e) => setFilters({ ...filters, leaveType: e.target.value })}
                    >
                        <option value="">All Leave Types</option>
                        <option value="ANNUAL">ANNUAL</option>
                        <option value="SICK">SICK</option>
                        <option value="CASUAL">CASUAL</option>
                        <option value="UNPAID">UNPAID</option>
                    </select>
                </div>
            </div>

            {/* Leave History Table */}
            <div className="panel">
                <h3>Leave History</h3>
                {loading ? (
                    <p>Loading leave requests...</p>
                ) : requests.length === 0 ? (
                    <p className="muted-text">No leave requests found.</p>
                ) : (
                    <div className="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Employee</th>
                                    <th>Type</th>
                                    <th>Period</th>
                                    <th>Days</th>
                                    <th>Reason</th>
                                    <th>Status</th>
                                    <th>Review</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {requests.map((r) => (
                                    <tr key={r.id}>
                                        <td>
                                            {r.employeeName}{" "}
                                            <span className="muted-text">({r.employeeCode})</span>
                                        </td>
                                        <td>
                                            <span className="code-pill">{r.leaveType}</span>
                                        </td>
                                        <td>
                                            {r.startDate} → {r.endDate}
                                        </td>
                                        <td>{r.totalDays}</td>
                                        <td>{r.reason}</td>
                                        <td>
                                            <span className={`badge ${statusBadge(r.status)}`}>
                                                {r.status}
                                            </span>
                                        </td>
                                        <td>
                                            {r.reviewedBy ? (
                                                <small className="muted-text">
                                                    {r.reviewedBy}
                                                    {r.reviewComment ? `: "${r.reviewComment}"` : ""}
                                                </small>
                                            ) : (
                                                "-"
                                            )}
                                        </td>
                                        <td>
                                            <div className="row-actions">
                                                {canManage && r.status === "PENDING" && (
                                                    <>
                                                        <button
                                                            className="btn btn-sm btn-success"
                                                            onClick={() => {
                                                                setReviewComment("");
                                                                setReviewModal({ request: r, action: "approve" });
                                                            }}
                                                        >
                                                            Approve
                                                        </button>
                                                        <button
                                                            className="btn btn-sm btn-danger"
                                                            onClick={() => {
                                                                setReviewComment("");
                                                                setReviewModal({ request: r, action: "reject" });
                                                            }}
                                                        >
                                                            Reject
                                                        </button>
                                                    </>
                                                )}
                                                {r.status === "PENDING" &&
                                                    (canManage || r.employeeId === user?.employeeId) && (
                                                        <button
                                                            className="btn btn-sm btn-secondary"
                                                            onClick={() => handleCancelLeave(r.id)}
                                                        >
                                                            Cancel
                                                        </button>
                                                    )}
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>

            {/* Review Modal */}
            {reviewModal && (
                <div className="modal-overlay" onClick={() => setReviewModal(null)}>
                    <div className="modal-card" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h3>
                                {reviewModal.action === "approve" ? "Approve" : "Reject"} Leave Request
                            </h3>
                            <button className="modal-close" onClick={() => setReviewModal(null)}>
                                ×
                            </button>
                        </div>

                        <p className="muted-text" style={{ marginBottom: 14 }}>
                            {reviewModal.request.employeeName} — {reviewModal.request.leaveType} (
                            {reviewModal.request.totalDays} day(s): {reviewModal.request.startDate} to{" "}
                            {reviewModal.request.endDate})
                        </p>

                        <form onSubmit={handleReviewSubmit}>
                            <div className="field-group">
                                <label>Review Comment (optional)</label>
                                <textarea
                                    rows={3}
                                    placeholder="Add a note for the employee..."
                                    value={reviewComment}
                                    onChange={(e) => setReviewComment(e.target.value)}
                                />
                            </div>
                            <div className="form-actions" style={{ marginTop: 14 }}>
                                <button
                                    type="submit"
                                    className={`btn ${
                                        reviewModal.action === "approve" ? "btn-success" : "btn-danger"
                                    }`}
                                >
                                    Confirm {reviewModal.action === "approve" ? "Approval" : "Rejection"}
                                </button>
                                <button
                                    type="button"
                                    className="btn btn-secondary"
                                    onClick={() => setReviewModal(null)}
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
