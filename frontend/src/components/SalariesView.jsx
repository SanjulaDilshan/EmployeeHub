import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import {
    departmentApi,
    employeeApi,
    extractErrorMessage,
    salaryApi
} from "../api/employeeApi";

const now = new Date();
const INITIAL_SALARY = {
    employeeId: "",
    payMonth: String(now.getMonth() + 1),
    payYear: String(now.getFullYear()),
    baseSalary: "",
    allowances: "0",
    bonus: "0",
    deductions: "0",
    paymentStatus: "PENDING",
    paymentDate: "",
    notes: "",
    syncBaseSalary: false
};

export default function SalariesView({ user }) {
    const canManage = user?.role === "ADMIN" || user?.role === "HR";

    const [subTab, setSubTab] = useState("history");
    const [records, setRecords] = useState([]);
    const [employees, setEmployees] = useState([]);
    const [departments, setDepartments] = useState([]);
    const [loading, setLoading] = useState(false);

    const [showForm, setShowForm] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [formData, setFormData] = useState(INITIAL_SALARY);

    const [filters, setFilters] = useState({
        employeeId: "",
        payMonth: "",
        payYear: String(now.getFullYear()),
        departmentId: "",
        paymentStatus: ""
    });

    const [reportFilters, setReportFilters] = useState({
        payMonth: String(now.getMonth() + 1),
        payYear: String(now.getFullYear()),
        departmentId: ""
    });
    const [report, setReport] = useState(null);

    const fmtMoney = (v) =>
        Number(v || 0).toLocaleString("en-US", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });

    const loadHistory = async () => {
        try {
            setLoading(true);
            const params = {};
            if (filters.employeeId) params.employeeId = filters.employeeId;
            if (filters.payMonth) params.payMonth = filters.payMonth;
            if (filters.payYear) params.payYear = filters.payYear;
            if (filters.departmentId) params.departmentId = filters.departmentId;
            if (filters.paymentStatus) params.paymentStatus = filters.paymentStatus;

            const calls = [salaryApi.getHistory(params)];
            if (canManage) {
                calls.push(employeeApi.getAll({}));
                calls.push(departmentApi.getAll());
            }

            const results = await Promise.all(calls);
            setRecords(results[0].data.data || []);
            if (canManage) {
                setEmployees(results[1].data.data || []);
                setDepartments(results[2].data.data || []);
            }
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to load salary records."));
        } finally {
            setLoading(false);
        }
    };

    const loadReport = async () => {
        if (!canManage) return;
        try {
            setLoading(true);
            const params = {};
            if (reportFilters.payMonth) params.payMonth = reportFilters.payMonth;
            if (reportFilters.payYear) params.payYear = reportFilters.payYear;
            if (reportFilters.departmentId) params.departmentId = reportFilters.departmentId;

            const res = await salaryApi.getReport(params);
            setReport(res.data.data);
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to generate salary report."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (subTab === "history") {
            loadHistory();
        } else {
            loadReport();
        }
    }, [subTab, filters, reportFilters]);

    const computedNet = () => {
        const base = Number(formData.baseSalary || 0);
        const allow = Number(formData.allowances || 0);
        const bonus = Number(formData.bonus || 0);
        const deduct = Number(formData.deductions || 0);
        return base + allow + bonus - deduct;
    };

    const handleEmployeeSelect = (empId) => {
        const emp = employees.find((e) => String(e.id) === empId);
        setFormData({
            ...formData,
            employeeId: empId,
            baseSalary: emp?.salary != null ? String(emp.salary) : formData.baseSalary
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!formData.employeeId || !formData.payMonth || !formData.payYear) {
            toast.error("Employee, month, and year are required.");
            return;
        }
        if (computedNet() < 0) {
            toast.error("Deductions cannot exceed gross salary.");
            return;
        }

        const payload = {
            employeeId: Number(formData.employeeId),
            payMonth: Number(formData.payMonth),
            payYear: Number(formData.payYear),
            baseSalary: formData.baseSalary ? Number(formData.baseSalary) : null,
            allowances: Number(formData.allowances || 0),
            bonus: Number(formData.bonus || 0),
            deductions: Number(formData.deductions || 0),
            paymentStatus: formData.paymentStatus,
            paymentDate: formData.paymentDate || null,
            notes: formData.notes.trim() || null,
            syncBaseSalary: formData.syncBaseSalary
        };

        try {
            if (editingId !== null) {
                await salaryApi.update(editingId, payload);
                toast.success("Salary record updated!");
            } else {
                await salaryApi.create(payload);
                toast.success("Salary record created!");
            }
            setShowForm(false);
            setEditingId(null);
            setFormData(INITIAL_SALARY);
            await loadHistory();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to save salary record."));
        }
    };

    const handleEdit = (rec) => {
        setFormData({
            employeeId: String(rec.employeeId),
            payMonth: String(rec.payMonth),
            payYear: String(rec.payYear),
            baseSalary: String(rec.baseSalary),
            allowances: String(rec.allowances),
            bonus: String(rec.bonus),
            deductions: String(rec.deductions),
            paymentStatus: rec.paymentStatus,
            paymentDate: rec.paymentDate || "",
            notes: rec.notes || "",
            syncBaseSalary: false
        });
        setEditingId(rec.id);
        setShowForm(true);
    };

    const handleMarkPaid = async (id) => {
        try {
            await salaryApi.markPaid(id);
            toast.success("Salary marked as PAID!");
            await loadHistory();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to mark salary as paid."));
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Delete this salary record?")) return;
        try {
            await salaryApi.remove(id);
            toast.success("Salary record deleted.");
            await loadHistory();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to delete salary record."));
        }
    };

    const handleDownloadCsv = async () => {
        try {
            const params = {};
            if (reportFilters.payMonth) params.payMonth = reportFilters.payMonth;
            if (reportFilters.payYear) params.payYear = reportFilters.payYear;
            if (reportFilters.departmentId) params.departmentId = reportFilters.departmentId;

            const res = await salaryApi.downloadCsv(params);
            const url = window.URL.createObjectURL(new Blob([res.data]));
            const link = document.createElement("a");
            link.href = url;
            link.setAttribute(
                "download",
                `salary-report-${reportFilters.payYear || "all"}-${reportFilters.payMonth || "all"}.csv`
            );
            document.body.appendChild(link);
            link.click();
            link.remove();
            window.URL.revokeObjectURL(url);
            toast.success("CSV report downloaded!");
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to export CSV."));
        }
    };

    return (
        <div className="view-stack">
            <div className="section-header">
                <div>
                    <h2>Salary Management & Reports</h2>
                    <p className="muted-text">
                        {canManage
                            ? "Record payroll, manage salary details, view history, and generate salary reports."
                            : "View your salary history and payment details."}
                    </p>
                </div>
                <div className="header-actions">
                    {canManage && (
                        <div className="pill-tabs">
                            <button
                                className={`pill-tab ${subTab === "history" ? "active" : ""}`}
                                onClick={() => setSubTab("history")}
                            >
                                Salary History
                            </button>
                            <button
                                className={`pill-tab ${subTab === "reports" ? "active" : ""}`}
                                onClick={() => setSubTab("reports")}
                            >
                                Salary Reports
                            </button>
                        </div>
                    )}
                    {canManage && subTab === "history" && (
                        <button
                            className={`btn ${showForm ? "btn-danger" : "btn-primary"}`}
                            onClick={() => {
                                setShowForm(!showForm);
                                setEditingId(null);
                                setFormData(INITIAL_SALARY);
                            }}
                        >
                            {showForm ? "Close Form" : "+ Record Salary"}
                        </button>
                    )}
                </div>
            </div>

            {subTab === "history" ? (
                <>
                    {showForm && canManage && (
                        <div className="panel">
                            <h3>{editingId !== null ? "Update Salary Details" : "Record Employee Salary"}</h3>
                            <form onSubmit={handleSubmit} className="form-grid">
                                <div className="field-group">
                                    <label>Employee *</label>
                                    <select
                                        value={formData.employeeId}
                                        onChange={(e) => handleEmployeeSelect(e.target.value)}
                                    >
                                        <option value="">-- Select Employee --</option>
                                        {employees.map((emp) => (
                                            <option key={emp.id} value={emp.id}>
                                                {emp.fullName} ({emp.employeeCode})
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                <div className="field-group">
                                    <label>Pay Month (1-12) *</label>
                                    <input
                                        type="number"
                                        min="1"
                                        max="12"
                                        value={formData.payMonth}
                                        onChange={(e) => setFormData({ ...formData, payMonth: e.target.value })}
                                    />
                                </div>

                                <div className="field-group">
                                    <label>Pay Year *</label>
                                    <input
                                        type="number"
                                        min="2000"
                                        value={formData.payYear}
                                        onChange={(e) => setFormData({ ...formData, payYear: e.target.value })}
                                    />
                                </div>

                                <div className="field-group">
                                    <label>Base Salary *</label>
                                    <input
                                        type="number"
                                        min="0.01"
                                        step="0.01"
                                        value={formData.baseSalary}
                                        onChange={(e) => setFormData({ ...formData, baseSalary: e.target.value })}
                                    />
                                </div>

                                <div className="field-group">
                                    <label>Allowances</label>
                                    <input
                                        type="number"
                                        min="0"
                                        step="0.01"
                                        value={formData.allowances}
                                        onChange={(e) => setFormData({ ...formData, allowances: e.target.value })}
                                    />
                                </div>

                                <div className="field-group">
                                    <label>Bonus</label>
                                    <input
                                        type="number"
                                        min="0"
                                        step="0.01"
                                        value={formData.bonus}
                                        onChange={(e) => setFormData({ ...formData, bonus: e.target.value })}
                                    />
                                </div>

                                <div className="field-group">
                                    <label>Deductions</label>
                                    <input
                                        type="number"
                                        min="0"
                                        step="0.01"
                                        value={formData.deductions}
                                        onChange={(e) => setFormData({ ...formData, deductions: e.target.value })}
                                    />
                                </div>

                                <div className="field-group">
                                    <label>Payment Status</label>
                                    <select
                                        value={formData.paymentStatus}
                                        onChange={(e) =>
                                            setFormData({ ...formData, paymentStatus: e.target.value })
                                        }
                                    >
                                        <option value="PENDING">PENDING</option>
                                        <option value="PAID">PAID</option>
                                    </select>
                                </div>

                                <div className="field-group">
                                    <label>Payment Date</label>
                                    <input
                                        type="date"
                                        value={formData.paymentDate}
                                        onChange={(e) =>
                                            setFormData({ ...formData, paymentDate: e.target.value })
                                        }
                                    />
                                </div>

                                <div className="field-group">
                                    <label>Notes</label>
                                    <input
                                        type="text"
                                        placeholder="Optional payroll notes"
                                        value={formData.notes}
                                        onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
                                    />
                                </div>

                                <div className="field-group full-span">
                                    <label className="checkbox-inline">
                                        <input
                                            type="checkbox"
                                            checked={formData.syncBaseSalary}
                                            onChange={(e) =>
                                                setFormData({ ...formData, syncBaseSalary: e.target.checked })
                                            }
                                        />
                                        Also update employee&apos;s default base salary profile
                                    </label>
                                    <div className="net-preview">
                                        Calculated Net Salary: <strong>${fmtMoney(computedNet())}</strong>
                                    </div>
                                </div>

                                <div className="form-actions full-span">
                                    <button type="submit" className="btn btn-primary">
                                        {editingId !== null ? "Update Salary" : "Save Salary"}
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
                                <>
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

                                    <select
                                        value={filters.departmentId}
                                        onChange={(e) => setFilters({ ...filters, departmentId: e.target.value })}
                                    >
                                        <option value="">All Departments</option>
                                        {departments.map((d) => (
                                            <option key={d.id} value={d.id}>
                                                {d.name}
                                            </option>
                                        ))}
                                    </select>
                                </>
                            )}

                            <select
                                value={filters.payMonth}
                                onChange={(e) => setFilters({ ...filters, payMonth: e.target.value })}
                            >
                                <option value="">All Months</option>
                                {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
                                    <option key={m} value={m}>
                                        Month {m}
                                    </option>
                                ))}
                            </select>

                            <input
                                type="number"
                                placeholder="Year"
                                value={filters.payYear}
                                onChange={(e) => setFilters({ ...filters, payYear: e.target.value })}
                                style={{ width: 100 }}
                            />

                            <select
                                value={filters.paymentStatus}
                                onChange={(e) => setFilters({ ...filters, paymentStatus: e.target.value })}
                            >
                                <option value="">All Statuses</option>
                                <option value="PENDING">PENDING</option>
                                <option value="PAID">PAID</option>
                            </select>
                        </div>
                    </div>

                    <div className="panel">
                        <h3>Salary History</h3>
                        {loading ? (
                            <p>Loading salary records...</p>
                        ) : records.length === 0 ? (
                            <p className="muted-text">No salary records found.</p>
                        ) : (
                            <div className="table-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Period</th>
                                            <th>Employee</th>
                                            <th>Department</th>
                                            <th>Base</th>
                                            <th>Allowances</th>
                                            <th>Bonus</th>
                                            <th>Deductions</th>
                                            <th>Net Salary</th>
                                            <th>Status</th>
                                            {canManage && <th>Actions</th>}
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {records.map((r) => (
                                            <tr key={r.id} data-cy={`salary-row-${r.id}`}>
                                                <td>
                                                    <strong>
                                                        {String(r.payMonth).padStart(2, "0")}/{r.payYear}
                                                    </strong>
                                                </td>
                                                <td>
                                                    {r.employeeName}{" "}
                                                    <span className="muted-text">({r.employeeCode})</span>
                                                </td>
                                                <td>{r.department}</td>
                                                <td>${fmtMoney(r.baseSalary)}</td>
                                                <td>${fmtMoney(r.allowances)}</td>
                                                <td>${fmtMoney(r.bonus)}</td>
                                                <td>${fmtMoney(r.deductions)}</td>
                                                <td>
                                                    <strong className="text-green">${fmtMoney(r.netSalary)}</strong>
                                                </td>
                                                <td>
                                                    <span
                                                        className={`badge ${
                                                            r.paymentStatus === "PAID"
                                                                ? "badge-success"
                                                                : "badge-warning"
                                                        }`}
                                                    >
                                                        {r.paymentStatus}
                                                    </span>
                                                    {r.paymentDate && (
                                                        <div className="muted-text" style={{ fontSize: 11 }}>
                                                            {r.paymentDate}
                                                        </div>
                                                    )}
                                                </td>
                                                {canManage && (
                                                    <td>
                                                        <div className="row-actions">
                                                            {r.paymentStatus === "PENDING" && (
                                                                <button
                                                                    className="btn btn-sm btn-primary"
                                                                    onClick={() => handleMarkPaid(r.id)}
                                                                >
                                                                    Mark Paid
                                                                </button>
                                                            )}
                                                            <button
                                                                className="btn btn-sm btn-success"
                                                                onClick={() => handleEdit(r)}
                                                            >
                                                                Edit
                                                            </button>
                                                            <button
                                                                className="btn btn-sm btn-danger"
                                                                onClick={() => handleDelete(r.id)}
                                                            >
                                                                Delete
                                                            </button>
                                                        </div>
                                                    </td>
                                                )}
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </div>
                </>
            ) : (
                /* Salary Reports Tab */
                <div className="view-stack">
                    <div className="panel filter-bar">
                        <div className="filter-controls">
                            <select
                                value={reportFilters.payMonth}
                                onChange={(e) =>
                                    setReportFilters({ ...reportFilters, payMonth: e.target.value })
                                }
                            >
                                <option value="">All Months</option>
                                {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
                                    <option key={m} value={m}>
                                        Month {m}
                                    </option>
                                ))}
                            </select>

                            <input
                                type="number"
                                placeholder="Year"
                                value={reportFilters.payYear}
                                onChange={(e) =>
                                    setReportFilters({ ...reportFilters, payYear: e.target.value })
                                }
                                style={{ width: 100 }}
                            />

                            <select
                                value={reportFilters.departmentId}
                                onChange={(e) =>
                                    setReportFilters({ ...reportFilters, departmentId: e.target.value })
                                }
                            >
                                <option value="">All Departments</option>
                                {departments.map((d) => (
                                    <option key={d.id} value={d.id}>
                                        {d.name}
                                    </option>
                                ))}
                            </select>

                            <button className="btn btn-primary" onClick={handleDownloadCsv}>
                                Export CSV Report
                            </button>
                            <button className="btn btn-secondary" onClick={() => window.print()}>
                                Print Report
                            </button>
                        </div>
                    </div>

                    {report && (
                        <>
                            <div className="kpi-grid">
                                <div className="kpi-card kpi-blue">
                                    <span className="kpi-label">Total Net Payroll</span>
                                    <strong className="kpi-value">${fmtMoney(report.totalNetPayroll)}</strong>
                                    <span className="kpi-sub">{report.totalRecords} salary record(s)</span>
                                </div>
                                <div className="kpi-card kpi-green">
                                    <span className="kpi-label">Base + Allowances + Bonus</span>
                                    <strong className="kpi-value">
                                        $
                                        {fmtMoney(
                                            Number(report.totalBaseSalary) +
                                                Number(report.totalAllowances) +
                                                Number(report.totalBonus)
                                        )}
                                    </strong>
                                    <span className="kpi-sub">
                                        Base ${fmtMoney(report.totalBaseSalary)}
                                    </span>
                                </div>
                                <div className="kpi-card kpi-amber">
                                    <span className="kpi-label">Total Deductions</span>
                                    <strong className="kpi-value">${fmtMoney(report.totalDeductions)}</strong>
                                    <span className="kpi-sub">
                                        Avg Net ${fmtMoney(report.averageNetSalary)}
                                    </span>
                                </div>
                                <div className="kpi-card kpi-purple">
                                    <span className="kpi-label">Payment Status</span>
                                    <strong className="kpi-value">
                                        {report.paidCount} / {report.totalRecords} Paid
                                    </strong>
                                    <span className="kpi-sub">{report.pendingCount} pending</span>
                                </div>
                            </div>

                            <div className="panel">
                                <h3>Department Payroll Breakdown</h3>
                                {report.departmentBreakdowns?.length === 0 ? (
                                    <p className="muted-text">No payroll records for the selected period.</p>
                                ) : (
                                    <div className="table-wrap">
                                        <table>
                                            <thead>
                                                <tr>
                                                    <th>Department</th>
                                                    <th>Employees</th>
                                                    <th>Base Salary</th>
                                                    <th>Allowances</th>
                                                    <th>Bonus</th>
                                                    <th>Deductions</th>
                                                    <th>Total Net Payout</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                {report.departmentBreakdowns.map((b) => (
                                                    <tr key={b.departmentName}>
                                                        <td>
                                                            <strong>{b.departmentName}</strong>
                                                        </td>
                                                        <td>{b.headcount}</td>
                                                        <td>${fmtMoney(b.totalBaseSalary)}</td>
                                                        <td>${fmtMoney(b.totalAllowances)}</td>
                                                        <td>${fmtMoney(b.totalBonus)}</td>
                                                        <td>${fmtMoney(b.totalDeductions)}</td>
                                                        <td>
                                                            <strong className="text-green">
                                                                ${fmtMoney(b.totalNetSalary)}
                                                            </strong>
                                                        </td>
                                                    </tr>
                                                ))}
                                            </tbody>
                                        </table>
                                    </div>
                                )}
                            </div>
                        </>
                    )}
                </div>
            )}
        </div>
    );
}
