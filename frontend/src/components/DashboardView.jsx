import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import { attendanceApi, dashboardApi, extractErrorMessage } from "../api/employeeApi";

export default function DashboardView({ user, onNavigate }) {
    const [summary, setSummary] = useState(null);
    const [loading, setLoading] = useState(true);
    const [actionLoading, setActionLoading] = useState(false);

    const isAdminOrHr = user?.role === "ADMIN" || user?.role === "HR";

    const loadDashboard = async () => {
        try {
            setLoading(true);
            const res = await dashboardApi.getSummary();
            setSummary(res.data.data);
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to load dashboard summary."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadDashboard();
    }, []);

    const handleQuickCheckIn = async () => {
        try {
            setActionLoading(true);
            await attendanceApi.checkIn({});
            toast.success("Checked in for today!");
            await loadDashboard();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Check-in failed."));
        } finally {
            setActionLoading(false);
        }
    };

    const handleQuickCheckOut = async () => {
        try {
            setActionLoading(true);
            await attendanceApi.checkOut({});
            toast.success("Checked out for today!");
            await loadDashboard();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Check-out failed."));
        } finally {
            setActionLoading(false);
        }
    };

    const fmtMoney = (val) =>
        Number(val || 0).toLocaleString("en-US", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });

    if (loading) {
        return <div className="panel">Loading dashboard insights...</div>;
    }

    if (!summary) {
        return (
            <div className="panel">
                <p>Unable to load dashboard data.</p>
                <button className="btn btn-primary" onClick={loadDashboard}>Retry</button>
            </div>
        );
    }

    const att = summary.attendanceSummary;
    const leave = summary.leaveSummary;
    const sal = summary.salarySummary;
    const personal = summary.personalSummary;

    return (
        <div className="view-stack">
            <div className="section-header">
                <div>
                    <h2>Executive Dashboard & Reports</h2>
                    <p className="muted-text">
                        Real-time overview of workforce headcount, departments, attendance, leaves, and payroll.
                    </p>
                </div>
                <button className="btn btn-secondary" onClick={loadDashboard}>
                    Refresh
                </button>
            </div>

            {/* Primary KPI Cards */}
            <div className="kpi-grid">
                <div className="kpi-card kpi-blue">
                    <span className="kpi-label">Total Employees</span>
                    <strong className="kpi-value">{summary.totalEmployees}</strong>
                    <span className="kpi-sub">Organization-wide</span>
                </div>

                <div className="kpi-card kpi-green">
                    <span className="kpi-label">Active Employees</span>
                    <strong className="kpi-value">{summary.activeEmployees}</strong>
                    <span className="kpi-sub">Currently active</span>
                </div>

                <div className="kpi-card kpi-amber">
                    <span className="kpi-label">Inactive Employees</span>
                    <strong className="kpi-value">{summary.inactiveEmployees}</strong>
                    <span className="kpi-sub">Deactivated accounts</span>
                </div>

                <div className="kpi-card kpi-purple">
                    <span className="kpi-label">Departments</span>
                    <strong className="kpi-value">{summary.totalDepartments}</strong>
                    <span className="kpi-sub">
                        {user?.role === "ADMIN" && summary.pendingRegistrations > 0
                            ? `${summary.pendingRegistrations} pending user approvals`
                            : "Active units"}
                    </span>
                </div>
            </div>

            {/* Personal Self-Service Banner (when user has a linked Employee profile) */}
            {personal && (
                <div className="panel personal-banner">
                    <div className="personal-banner-left">
                        <h3>My Workspace ({personal.employeeProfile.employeeCode})</h3>
                        <p className="muted-text">
                            {personal.employeeProfile.department} • {personal.employeeProfile.position}
                        </p>
                        <div className="mini-badges">
                            <span className="badge badge-info">
                                Today:{" "}
                                {personal.todayAttendance
                                    ? `${personal.todayAttendance.status} (${personal.todayAttendance.checkInTime || "--"}${
                                          personal.todayAttendance.checkOutTime
                                              ? ` - ${personal.todayAttendance.checkOutTime} | ${personal.todayAttendance.workingHours}h`
                                              : ""
                                      })`
                                    : "Not checked in"}
                            </span>
                            {personal.latestSalary && (
                                <span className="badge badge-success">
                                    Latest Net Pay ({personal.latestSalary.payMonth}/{personal.latestSalary.payYear}): $
                                    {fmtMoney(personal.latestSalary.netSalary)}
                                </span>
                            )}
                        </div>
                    </div>
                    <div className="personal-banner-actions">
                        {!personal.todayAttendance && (
                            <button
                                className="btn btn-success"
                                disabled={actionLoading}
                                onClick={handleQuickCheckIn}
                            >
                                Check In Now
                            </button>
                        )}
                        {personal.todayAttendance && !personal.todayAttendance.checkOutTime && (
                            <button
                                className="btn btn-warning"
                                disabled={actionLoading}
                                onClick={handleQuickCheckOut}
                            >
                                Check Out Now
                            </button>
                        )}
                        <button className="btn btn-secondary" onClick={() => onNavigate("leaves")}>
                            Request Leave
                        </button>
                    </div>
                </div>
            )}

            {/* Attendance & Leave Summaries */}
            <div className="two-col-grid">
                <div className="panel">
                    <div className="panel-header">
                        <h3>Attendance Summary</h3>
                        <span className="muted-text">{att?.date}</span>
                    </div>
                    <div className="summary-stats-grid">
                        <div className="mini-stat">
                            <span>Present</span>
                            <strong className="text-green">{att?.presentCount ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Late</span>
                            <strong className="text-amber">{att?.lateCount ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Half Day</span>
                            <strong className="text-cyan">{att?.halfDayCount ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Absent</span>
                            <strong className="text-red">{att?.absentCount ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>On Leave</span>
                            <strong className="text-purple">{att?.onLeaveCount ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Avg Hours (Month)</span>
                            <strong>{att?.monthAverageWorkingHours ?? 0} hrs</strong>
                        </div>
                    </div>
                </div>

                <div className="panel">
                    <div className="panel-header">
                        <h3>Leave Request Summary</h3>
                        <span className="muted-text">{leave?.currentlyOnLeave ?? 0} on leave today</span>
                    </div>
                    <div className="summary-stats-grid">
                        <div className="mini-stat">
                            <span>Total Requests</span>
                            <strong>{leave?.totalRequests ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Pending</span>
                            <strong className="text-amber">{leave?.pendingRequests ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Approved</span>
                            <strong className="text-green">{leave?.approvedRequests ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Rejected</span>
                            <strong className="text-red">{leave?.rejectedRequests ?? 0}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Annual / Sick</span>
                            <strong>
                                {leave?.byType?.ANNUAL ?? 0} / {leave?.byType?.SICK ?? 0}
                            </strong>
                        </div>
                        <div className="mini-stat">
                            <span>Casual / Unpaid</span>
                            <strong>
                                {leave?.byType?.CASUAL ?? 0} / {leave?.byType?.UNPAID ?? 0}
                            </strong>
                        </div>
                    </div>
                </div>
            </div>

            {/* Salary Overview (Admin & HR only) */}
            {isAdminOrHr && sal && (
                <div className="panel">
                    <div className="panel-header">
                        <h3>
                            Payroll & Salary Overview ({sal.payMonth}/{sal.payYear})
                        </h3>
                        <button className="btn btn-sm btn-secondary" onClick={() => onNavigate("salaries")}>
                            Open Salary Reports
                        </button>
                    </div>
                    <div className="kpi-grid compact">
                        <div className="mini-stat">
                            <span>Monthly Base Salary Pool</span>
                            <strong>${fmtMoney(sal.totalBaseSalaryPool)}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Average Base Salary</span>
                            <strong>${fmtMoney(sal.averageEmployeeSalary)}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>Highest Base Salary</span>
                            <strong>${fmtMoney(sal.highestSalary)}</strong>
                        </div>
                        <div className="mini-stat">
                            <span>This Month Net Payroll</span>
                            <strong className="text-green">
                                ${fmtMoney(sal.currentMonthNetPayroll)} ({sal.currentMonthPaidCount} paid /{" "}
                                {sal.currentMonthPendingCount} pending)
                            </strong>
                        </div>
                    </div>
                </div>
            )}

            {/* Department Statistics */}
            <div className="panel">
                <div className="panel-header">
                    <h3>Department Statistics</h3>
                    <button className="btn btn-sm btn-secondary" onClick={() => onNavigate("departments")}>
                        Manage Departments
                    </button>
                </div>
                {summary.departmentStats?.length === 0 ? (
                    <p className="muted-text">No departments created yet.</p>
                ) : (
                    <div className="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Code</th>
                                    <th>Department</th>
                                    <th>Total Employees</th>
                                    <th>Active</th>
                                    <th>Inactive</th>
                                    {isAdminOrHr && <th>Total Base Salary</th>}
                                    {isAdminOrHr && <th>Average Salary</th>}
                                    <th>Share</th>
                                </tr>
                            </thead>
                            <tbody>
                                {summary.departmentStats.map((d) => {
                                    const pct =
                                        summary.totalEmployees > 0
                                            ? Math.round((d.totalEmployees / summary.totalEmployees) * 100)
                                            : 0;
                                    return (
                                        <tr key={d.departmentId}>
                                            <td>
                                                <span className="code-pill">{d.departmentCode || "-"}</span>
                                            </td>
                                            <td>{d.departmentName}</td>
                                            <td>{d.totalEmployees}</td>
                                            <td>
                                                <span className="badge badge-success">{d.activeEmployees}</span>
                                            </td>
                                            <td>
                                                <span className="badge badge-muted">{d.inactiveEmployees}</span>
                                            </td>
                                            {isAdminOrHr && <td>${fmtMoney(d.totalSalary)}</td>}
                                            {isAdminOrHr && <td>${fmtMoney(d.averageSalary)}</td>}
                                            <td>
                                                <div className="progress-cell">
                                                    <div className="progress-track">
                                                        <div
                                                            className="progress-fill"
                                                            style={{ width: `${pct}%` }}
                                                        />
                                                    </div>
                                                    <span>{pct}%</span>
                                                </div>
                                            </td>
                                        </tr>
                                    );
                                })}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>
        </div>
    );
}
