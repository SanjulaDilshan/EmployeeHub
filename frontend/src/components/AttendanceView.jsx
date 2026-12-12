import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import { attendanceApi, employeeApi, extractErrorMessage } from "../api/employeeApi";

const INITIAL_RECORD = {
    employeeId: "",
    attendanceDate: new Date().toISOString().slice(0, 10),
    checkInTime: "09:00",
    checkOutTime: "17:00",
    status: "PRESENT",
    notes: ""
};

export default function AttendanceView({ user }) {
    const canManage = user?.role === "ADMIN" || user?.role === "HR";

    const [records, setRecords] = useState([]);
    const [summary, setSummary] = useState(null);
    const [todayRecord, setTodayRecord] = useState(null);
    const [employees, setEmployees] = useState([]);
    const [loading, setLoading] = useState(false);

    const [checkNotes, setCheckNotes] = useState("");
    const [filters, setFilters] = useState({
        employeeId: "",
        startDate: "",
        endDate: "",
        status: ""
    });

    const [showForm, setShowForm] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [recordForm, setRecordForm] = useState(INITIAL_RECORD);

    const isTodayAbsent = todayRecord?.status === "ABSENT";
    const isEditingAbsent = recordForm.status === "ABSENT";

    const loadData = async () => {
        try {
            setLoading(true);
            const params = {};
            if (filters.employeeId) params.employeeId = filters.employeeId;
            if (filters.startDate) params.startDate = filters.startDate;
            if (filters.endDate) params.endDate = filters.endDate;
            if (filters.status) params.status = filters.status;

            const requests = [
                attendanceApi.getHistory(params),
                attendanceApi.getSummary(params),
                attendanceApi.getToday()
            ];
            if (canManage) {
                requests.push(employeeApi.getAll({ status: "ACTIVE" }));
            }

            const results = await Promise.all(requests);
            setRecords(results[0].data.data || []);
            setSummary(results[1].data.data || null);
            setTodayRecord(results[2].data.data || null);
            if (canManage && results[3]) {
                setEmployees(results[3].data.data || []);
            }
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to load attendance data."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadData();
    }, [filters.employeeId, filters.startDate, filters.endDate, filters.status]);

    const handleCheckIn = async () => {
        try {
            await attendanceApi.checkIn({ notes: checkNotes.trim() || null });
            toast.success("Checked in successfully!");
            setCheckNotes("");
            await loadData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Check-in failed."));
        }
    };

    const handleCheckOut = async () => {
        try {
            await attendanceApi.checkOut({ notes: checkNotes.trim() || null });
            toast.success("Checked out successfully! Working hours calculated.");
            setCheckNotes("");
            await loadData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Check-out failed."));
        }
    };

    const handleRecordSubmit = async (e) => {
        e.preventDefault();
        if (!recordForm.employeeId || !recordForm.attendanceDate) {
            toast.error("Employee and date are required.");
            return;
        }
        const payload = {
            employeeId: Number(recordForm.employeeId),
            attendanceDate: recordForm.attendanceDate,
            checkInTime: recordForm.status === "ABSENT" ? null : (recordForm.checkInTime || null),
            checkOutTime: recordForm.status === "ABSENT" ? null : (recordForm.checkOutTime || null),
            status: recordForm.status,
            notes: recordForm.notes.trim() || null
        };

        try {
            if (editingId !== null) {
                await attendanceApi.update(editingId, payload);
                toast.success("Attendance record updated!");
            } else {
                await attendanceApi.record(payload);
                toast.success("Attendance recorded!");
            }
            setShowForm(false);
            setEditingId(null);
            setRecordForm(INITIAL_RECORD);
            await loadData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to save attendance."));
        }
    };

    const handleEdit = (rec) => {
        setRecordForm({
            employeeId: String(rec.employeeId),
            attendanceDate: rec.attendanceDate,
            checkInTime: rec.checkInTime ? rec.checkInTime.slice(0, 5) : "",
            checkOutTime: rec.checkOutTime ? rec.checkOutTime.slice(0, 5) : "",
            status: rec.status,
            notes: rec.notes || ""
        });
        setEditingId(rec.id);
        setShowForm(true);
    };

    const statusBadgeClass = (status) => {
        switch (status) {
            case "PRESENT":
                return "badge-success";
            case "LATE":
                return "badge-warning";
            case "HALF_DAY":
                return "badge-info";
            case "ON_LEAVE":
                return "badge-purple";
            default:
                return "badge-danger";
        }
    };

    return (
        <div className="view-stack">
            <div className="section-header">
                <div>
                    <h2>Attendance Management</h2>
                    <p className="muted-text">
                        Daily check-in & check-out, working hours calculation, and attendance history.
                    </p>
                </div>
                <div className="header-actions">
                    {canManage && (
                        <button
                            className={`btn ${showForm ? "btn-danger" : "btn-primary"}`}
                            onClick={() => {
                                setShowForm(!showForm);
                                setEditingId(null);
                                setRecordForm(INITIAL_RECORD);
                            }}
                        >
                            {showForm ? "Close Form" : "+ Record Attendance"}
                        </button>
                    )}
                    <button className="btn btn-secondary" onClick={loadData}>
                        Refresh
                    </button>
                </div>
            </div>

            {/* Check-in / Check-out Card */}
            <div className="panel personal-banner">
                <div className="personal-banner-left">
                    <h3>Today&apos;s Check-In / Check-Out</h3>
                    {todayRecord ? (
                        <p className="muted-text">
                            Status: <strong>{todayRecord.status}</strong> • Check-In:{" "}
                            <strong>{todayRecord.checkInTime || "--"}</strong> • Check-Out:{" "}
                            <strong>{todayRecord.checkOutTime || "Pending"}</strong> • Working Hours:{" "}
                            <strong>{todayRecord.workingHours ?? 0} hrs</strong>
                        </p>
                    ) : (
                        <p className="muted-text">
                            {user?.employeeId
                                ? "You have not checked in today."
                                : "Link your account email to an employee profile to use self check-in/out."}
                        </p>
                    )}
                </div>

                {user?.employeeId && (
                    <div className="checkin-controls">
                        <input
                            type="text"
                            placeholder="Optional note..."
                            value={checkNotes}
                            onChange={(e) => setCheckNotes(e.target.value)}
                            className="inline-input"
                        />
                        {isTodayAbsent ? (
                            <p className="muted-text" role="status">
                                You are marked absent today. Check-in and check-out are disabled.
                            </p>
                        ) : !todayRecord ? (
                            <button className="btn btn-success" onClick={handleCheckIn}>
                                Check In
                            </button>
                        ) : !todayRecord.checkOutTime ? (
                            <button className="btn btn-warning" onClick={handleCheckOut}>
                                Check Out
                            </button>
                        ) : null}
                    </div>
                )}
            </div>

            {/* Summary KPIs */}
            {summary && (
                <div className="kpi-grid compact">
                    <div className="mini-stat">
                        <span>Total Records</span>
                        <strong>{summary.totalRecords}</strong>
                    </div>
                    <div className="mini-stat">
                        <span>Present / Late / Half</span>
                        <strong>
                            {summary.presentDays} / {summary.lateDays} / {summary.halfDays}
                        </strong>
                    </div>
                    <div className="mini-stat">
                        <span>Absent / On Leave</span>
                        <strong>
                            {summary.absentDays} / {summary.onLeaveDays}
                        </strong>
                    </div>
                    <div className="mini-stat">
                        <span>Total / Avg Working Hours</span>
                        <strong className="text-green">
                            {summary.totalWorkingHours}h (avg {summary.averageWorkingHours}h)
                        </strong>
                    </div>
                </div>
            )}

            {/* Manual Record Form (HR / Admin) */}
            {showForm && canManage && (
                <div className="panel">
                    <h3>{editingId !== null ? "Update Attendance Record" : "Record Employee Attendance"}</h3>
                    <form onSubmit={handleRecordSubmit} className="form-grid">
                        <div className="field-group">
                            <label>Employee *</label>
                            <select
                                value={recordForm.employeeId}
                                onChange={(e) => setRecordForm({ ...recordForm, employeeId: e.target.value })}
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
                            <label>Date *</label>
                            <input
                                type="date"
                                value={recordForm.attendanceDate}
                                onChange={(e) => setRecordForm({ ...recordForm, attendanceDate: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Status *</label>
                            <select
                                value={recordForm.status}
                                onChange={(e) => {
                                    const status = e.target.value;
                                    setRecordForm({
                                        ...recordForm,
                                        status,
                                        ...(status === "ABSENT" ? { checkInTime: "", checkOutTime: "" } : {})
                                    });
                                }}
                            >
                                <option value="PRESENT">PRESENT</option>
                                <option value="LATE">LATE</option>
                                <option value="HALF_DAY">HALF_DAY</option>
                                <option value="ABSENT">ABSENT</option>
                                <option value="ON_LEAVE">ON_LEAVE</option>
                            </select>
                        </div>

                        <div className="field-group">
                            <label>Check-In Time</label>
                            <input
                                type="time"
                                value={recordForm.checkInTime}
                                disabled={isEditingAbsent}
                                onChange={(e) => setRecordForm({ ...recordForm, checkInTime: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Check-Out Time</label>
                            <input
                                type="time"
                                value={recordForm.checkOutTime}
                                disabled={isEditingAbsent}
                                onChange={(e) => setRecordForm({ ...recordForm, checkOutTime: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Notes</label>
                            <input
                                type="text"
                                placeholder="Optional remarks"
                                value={recordForm.notes}
                                onChange={(e) => setRecordForm({ ...recordForm, notes: e.target.value })}
                            />
                        </div>

                        <div className="form-actions full-span">
                            <button type="submit" className="btn btn-primary">
                                {editingId !== null ? "Update Attendance" : "Save Attendance"}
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

                    <input
                        type="date"
                        value={filters.startDate}
                        onChange={(e) => setFilters({ ...filters, startDate: e.target.value })}
                        title="Start Date"
                    />
                    <input
                        type="date"
                        value={filters.endDate}
                        onChange={(e) => setFilters({ ...filters, endDate: e.target.value })}
                        title="End Date"
                    />

                    <select
                        value={filters.status}
                        onChange={(e) => setFilters({ ...filters, status: e.target.value })}
                    >
                        <option value="">All Statuses</option>
                        <option value="PRESENT">PRESENT</option>
                        <option value="LATE">LATE</option>
                        <option value="HALF_DAY">HALF_DAY</option>
                        <option value="ABSENT">ABSENT</option>
                        <option value="ON_LEAVE">ON_LEAVE</option>
                    </select>

                    <button
                        type="button"
                        className="btn btn-sm btn-secondary"
                        onClick={() => setFilters({ employeeId: "", startDate: "", endDate: "", status: "" })}
                    >
                        Clear Filters
                    </button>
                </div>
            </div>

            {/* Attendance History Table */}
            <div className="panel">
                <h3>Attendance History</h3>
                {loading ? (
                    <p>Loading attendance history...</p>
                ) : records.length === 0 ? (
                    <p className="muted-text">No attendance records found.</p>
                ) : (
                    <div className="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Date</th>
                                    <th>Employee</th>
                                    <th>Department</th>
                                    <th>Check In</th>
                                    <th>Check Out</th>
                                    <th>Working Hours</th>
                                    <th>Status</th>
                                    <th>Notes</th>
                                    {canManage && <th>Actions</th>}
                                </tr>
                            </thead>
                            <tbody>
                                {records.map((r) => (
                                    <tr key={r.id}>
                                        <td>{r.attendanceDate}</td>
                                        <td>
                                            {r.employeeName}{" "}
                                            <span className="muted-text">({r.employeeCode})</span>
                                        </td>
                                        <td>{r.department}</td>
                                        <td>{r.checkInTime || "-"}</td>
                                        <td>{r.checkOutTime || "-"}</td>
                                        <td>
                                            <strong>{r.workingHours ?? 0} hrs</strong>
                                        </td>
                                        <td>
                                            <span className={`badge ${statusBadgeClass(r.status)}`}>
                                                {r.status}
                                            </span>
                                        </td>
                                        <td>{r.notes || "-"}</td>
                                        {canManage && (
                                            <td>
                                                <button
                                                    className="btn btn-sm btn-success"
                                                    onClick={() => handleEdit(r)}
                                                >
                                                    Edit
                                                </button>
                                            </td>
                                        )}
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
