import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import {
    departmentApi,
    employeeApi,
    extractErrorMessage,
    leaveApi
} from "../api/employeeApi";

const INITIAL_FORM = {
    employeeCode: "",
    firstName: "",
    lastName: "",
    email: "",
    phone: "",
    departmentId: "",
    department: "",
    position: "",
    salary: "",
    hireDate: new Date().toISOString().slice(0, 10),
    status: "ACTIVE"
};

export default function EmployeesView({ user }) {
    const canManage = user?.role === "ADMIN" || user?.role === "HR";

    const [employees, setEmployees] = useState([]);
    const [departments, setDepartments] = useState([]);
    const [loading, setLoading] = useState(false);

    const [searchTerm, setSearchTerm] = useState("");
    const [departmentFilter, setDepartmentFilter] = useState("");
    const [statusFilter, setStatusFilter] = useState("");
    const [sortBy, setSortBy] = useState("id");
    const [sortOrder, setSortOrder] = useState("asc");
    const [currentPage, setCurrentPage] = useState(1);
    const pageSize = 8;

    const [showForm, setShowForm] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [formData, setFormData] = useState(INITIAL_FORM);
    const [validationErrors, setValidationErrors] = useState({});

    const [selectedEmployee, setSelectedEmployee] = useState(null);
    const [profileBalances, setProfileBalances] = useState([]);

    const fetchData = async (overrides = {}) => {
        try {
            setLoading(true);
            const activeSearch = overrides.search !== undefined ? overrides.search : searchTerm;
            const activeDept = overrides.departmentId !== undefined ? overrides.departmentId : departmentFilter;
            const activeStatus = overrides.status !== undefined ? overrides.status : statusFilter;

            const params = {};
            if (activeSearch.trim()) params.search = activeSearch.trim();
            if (activeDept) params.departmentId = activeDept;
            if (activeStatus) params.status = activeStatus;

            const [empRes, deptRes] = await Promise.all([
                employeeApi.getAll(params),
                departmentApi.getAll()
            ]);
            setEmployees(empRes.data.data || []);
            setDepartments(deptRes.data.data || []);
            setCurrentPage(1);
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to load employees."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        const timer = setTimeout(() => {
            fetchData();
        }, 200);
        return () => clearTimeout(timer);
    }, [searchTerm, departmentFilter, statusFilter]);

    const handleSearchSubmit = (e) => {
        e.preventDefault();
        fetchData();
    };

    const handleResetFilters = () => {
        setSearchTerm("");
        setDepartmentFilter("");
        setStatusFilter("");
    };

    const sortedEmployees = [...employees].sort((a, b) => {
        let valA = a[sortBy];
        let valB = b[sortBy];
        if (sortBy === "id" || sortBy === "salary") {
            valA = Number(valA || 0);
            valB = Number(valB || 0);
        } else {
            valA = String(valA || "").toLowerCase();
            valB = String(valB || "").toLowerCase();
        }
        if (valA < valB) return sortOrder === "asc" ? -1 : 1;
        if (valA > valB) return sortOrder === "asc" ? 1 : -1;
        return 0;
    });

    const totalPages = Math.max(1, Math.ceil(sortedEmployees.length / pageSize));
    const pagedEmployees = sortedEmployees.slice(
        (currentPage - 1) * pageSize,
        currentPage * pageSize
    );

    const validateForm = () => {
        const errs = {};
        if (!formData.firstName.trim()) errs.firstName = "First name is required";
        if (!formData.lastName.trim()) errs.lastName = "Last name is required";
        if (!formData.email.trim()) {
            errs.email = "Email is required";
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
            errs.email = "Enter a valid email address";
        }
        if (!formData.departmentId && !formData.department.trim()) {
            errs.department = "Department is required";
        }
        if (!formData.position.trim()) errs.position = "Position is required";
        if (!formData.salary || Number(formData.salary) <= 0) {
            errs.salary = "Salary must be greater than zero";
        }
        return errs;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        const errs = validateForm();
        setValidationErrors(errs);
        if (Object.keys(errs).length > 0) return;

        const payload = {
            employeeCode: formData.employeeCode.trim() || null,
            firstName: formData.firstName.trim(),
            lastName: formData.lastName.trim(),
            email: formData.email.trim(),
            phone: formData.phone.trim() || null,
            departmentId: formData.departmentId ? Number(formData.departmentId) : null,
            department: formData.department.trim() || null,
            position: formData.position.trim(),
            salary: Number(formData.salary),
            hireDate: formData.hireDate || null,
            status: formData.status
        };

        try {
            if (editingId !== null) {
                await employeeApi.update(editingId, payload);
                toast.success("Employee updated successfully!");
            } else {
                await employeeApi.create(payload);
                toast.success("Employee added successfully!");
            }
            setShowForm(false);
            setEditingId(null);
            setFormData(INITIAL_FORM);
            await fetchData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to save employee."));
        }
    };

    const handleEdit = (emp) => {
        setFormData({
            employeeCode: emp.employeeCode || "",
            firstName: emp.firstName || "",
            lastName: emp.lastName || "",
            email: emp.email || "",
            phone: emp.phone || "",
            departmentId: emp.departmentId ? String(emp.departmentId) : "",
            department: emp.department || "",
            position: emp.position || "",
            salary: emp.salary ?? "",
            hireDate: emp.hireDate || "",
            status: emp.status || "ACTIVE"
        });
        setValidationErrors({});
        setEditingId(emp.id);
        setShowForm(true);
    };

    const handleToggleStatus = async (emp) => {
        try {
            if (emp.status === "ACTIVE") {
                await employeeApi.deactivate(emp.id);
                toast.success(`${emp.fullName} deactivated.`);
            } else {
                await employeeApi.activate(emp.id);
                toast.success(`${emp.fullName} activated.`);
            }
            await fetchData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to update employee status."));
        }
    };

    const handleDelete = async (emp) => {
        if (!window.confirm(`Delete employee ${emp.fullName}?`)) return;
        try {
            await employeeApi.remove(emp.id);
            toast.success("Employee deleted.");
            await fetchData();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to delete employee."));
        }
    };

    const handleViewProfile = async (emp) => {
        setSelectedEmployee(emp);
        setProfileBalances([]);
        if (canManage || emp.email?.toLowerCase() === user?.email?.toLowerCase()) {
            try {
                const res = await leaveApi.getBalances({ employeeId: emp.id });
                setProfileBalances(res.data.data || []);
            } catch {
                // Non-critical if user cannot view balances
            }
        }
    };

    return (
        <div className="view-stack">
            <div className="section-header">
                <div>
                    <h2>Employee Management</h2>
                    <p className="muted-text">
                        {canManage
                            ? "Add, update, search, filter, deactivate, and inspect employee profiles."
                            : "Browse employee directory and inspect your profile."}
                    </p>
                </div>
                <div className="header-actions">
                    {canManage && (
                        <button
                            className={`btn ${showForm ? "btn-danger" : "btn-primary"}`}
                            onClick={() => {
                                if (showForm) {
                                    setShowForm(false);
                                    setEditingId(null);
                                    setFormData(INITIAL_FORM);
                                } else {
                                    setEditingId(null);
                                    setFormData(INITIAL_FORM);
                                    setValidationErrors({});
                                    setShowForm(true);
                                }
                            }}
                        >
                            {showForm ? "Close Form" : "+ Add Employee"}
                        </button>
                    )}
                    <button className="btn btn-secondary" onClick={fetchData}>
                        Refresh
                    </button>
                </div>
            </div>

            {showForm && canManage && (
                <div className="panel">
                    <h3>{editingId !== null ? "Edit Employee" : "Add New Employee"}</h3>
                    <form onSubmit={handleSubmit} className="form-grid">
                        <div className="field-group">
                            <label>First Name *</label>
                            <input
                                type="text"
                                value={formData.firstName}
                                onChange={(e) => setFormData({ ...formData, firstName: e.target.value })}
                            />
                            {validationErrors.firstName && (
                                <small className="field-error">{validationErrors.firstName}</small>
                            )}
                        </div>

                        <div className="field-group">
                            <label>Last Name *</label>
                            <input
                                type="text"
                                value={formData.lastName}
                                onChange={(e) => setFormData({ ...formData, lastName: e.target.value })}
                            />
                            {validationErrors.lastName && (
                                <small className="field-error">{validationErrors.lastName}</small>
                            )}
                        </div>

                        <div className="field-group">
                            <label>Email *</label>
                            <input
                                type="email"
                                value={formData.email}
                                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                            />
                            {validationErrors.email && (
                                <small className="field-error">{validationErrors.email}</small>
                            )}
                        </div>

                        <div className="field-group">
                            <label>Phone</label>
                            <input
                                type="text"
                                placeholder="+1 555 0100"
                                value={formData.phone}
                                onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Department *</label>
                            {departments.length > 0 ? (
                                <select
                                    value={formData.departmentId}
                                    onChange={(e) => {
                                        const id = e.target.value;
                                        const dept = departments.find((d) => String(d.id) === id);
                                        setFormData({
                                            ...formData,
                                            departmentId: id,
                                            department: dept ? dept.name : ""
                                        });
                                    }}
                                >
                                    <option value="">-- Select Department --</option>
                                    {departments.map((d) => (
                                        <option key={d.id} value={d.id}>
                                            {d.name} ({d.code})
                                        </option>
                                    ))}
                                </select>
                            ) : (
                                <input
                                    type="text"
                                    placeholder="e.g. Engineering"
                                    value={formData.department}
                                    onChange={(e) => setFormData({ ...formData, department: e.target.value })}
                                />
                            )}
                            {validationErrors.department && (
                                <small className="field-error">{validationErrors.department}</small>
                            )}
                        </div>

                        <div className="field-group">
                            <label>Position *</label>
                            <input
                                type="text"
                                placeholder="e.g. Software Engineer"
                                value={formData.position}
                                onChange={(e) => setFormData({ ...formData, position: e.target.value })}
                            />
                            {validationErrors.position && (
                                <small className="field-error">{validationErrors.position}</small>
                            )}
                        </div>

                        <div className="field-group">
                            <label>Base Salary *</label>
                            <input
                                type="number"
                                min="0.01"
                                step="0.01"
                                value={formData.salary}
                                onChange={(e) => setFormData({ ...formData, salary: e.target.value })}
                            />
                            {validationErrors.salary && (
                                <small className="field-error">{validationErrors.salary}</small>
                            )}
                        </div>

                        <div className="field-group">
                            <label>Hire Date</label>
                            <input
                                type="date"
                                value={formData.hireDate}
                                onChange={(e) => setFormData({ ...formData, hireDate: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Employee Code (optional)</label>
                            <input
                                type="text"
                                placeholder="Auto-generated if empty"
                                value={formData.employeeCode}
                                onChange={(e) => setFormData({ ...formData, employeeCode: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Status</label>
                            <select
                                value={formData.status}
                                onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                            >
                                <option value="ACTIVE">ACTIVE</option>
                                <option value="INACTIVE">INACTIVE</option>
                            </select>
                        </div>

                        <div className="form-actions full-span">
                            <button type="submit" className="btn btn-primary">
                                {editingId !== null ? "Update Employee" : "Save Employee"}
                            </button>
                            <button
                                type="button"
                                className="btn btn-secondary"
                                onClick={() => {
                                    setShowForm(false);
                                    setEditingId(null);
                                }}
                            >
                                Cancel
                            </button>
                        </div>
                    </form>
                </div>
            )}

            {/* Search & Filters */}
            <div className="panel filter-bar">
                <form onSubmit={handleSearchSubmit} className="filter-search">
                    <input
                        type="text"
                        placeholder="Search by code, name, email, department, or position..."
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                    />
                    <button type="submit" className="btn btn-primary">
                        Search
                    </button>
                </form>

                <div className="filter-controls">
                    <select
                        value={departmentFilter}
                        onChange={(e) => setDepartmentFilter(e.target.value)}
                    >
                        <option value="">All Departments</option>
                        {departments.map((d) => (
                            <option key={d.id} value={d.id}>
                                {d.name}
                            </option>
                        ))}
                    </select>

                    <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
                        <option value="">All Statuses</option>
                        <option value="ACTIVE">Active Only</option>
                        <option value="INACTIVE">Inactive Only</option>
                    </select>

                    <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
                        <option value="id">Sort: ID</option>
                        <option value="firstName">Sort: First Name</option>
                        <option value="department">Sort: Department</option>
                        {canManage && <option value="salary">Sort: Salary</option>}
                    </select>

                    <select value={sortOrder} onChange={(e) => setSortOrder(e.target.value)}>
                        <option value="asc">Asc ↑</option>
                        <option value="desc">Desc ↓</option>
                    </select>

                    {(searchTerm || departmentFilter || statusFilter) && (
                        <button
                            type="button"
                            className="btn btn-sm btn-secondary"
                            onClick={handleResetFilters}
                        >
                            Clear Filters
                        </button>
                    )}
                </div>
            </div>

            {/* Table */}
            <div className="panel">
                {loading ? (
                    <p>Loading employees...</p>
                ) : pagedEmployees.length === 0 ? (
                    <p className="muted-text">No employees found matching your criteria.</p>
                ) : (
                    <>
                        <div className="table-wrap">
                            <table>
                                <thead>
                                    <tr>
                                        <th>Code</th>
                                        <th>Name</th>
                                        <th>Email</th>
                                        <th>Department</th>
                                        <th>Position</th>
                                        <th>Status</th>
                                        <th>Salary</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {pagedEmployees.map((emp) => (
                                        <tr key={emp.id}>
                                            <td>
                                                <span className="code-pill">{emp.employeeCode || `#${emp.id}`}</span>
                                            </td>
                                            <td>{emp.fullName}</td>
                                            <td>{emp.email}</td>
                                            <td>{emp.department}</td>
                                            <td>{emp.position}</td>
                                            <td>
                                                <span
                                                    className={`badge ${
                                                        emp.status === "ACTIVE" ? "badge-success" : "badge-muted"
                                                    }`}
                                                >
                                                    {emp.status}
                                                </span>
                                            </td>
                                            <td>
                                                {emp.salary != null
                                                    ? `$${Number(emp.salary).toLocaleString("en-US", {
                                                          minimumFractionDigits: 2
                                                      })}`
                                                    : "Restricted"}
                                            </td>
                                            <td>
                                                <div className="row-actions">
                                                    <button
                                                        className="btn btn-sm btn-info"
                                                        onClick={() => handleViewProfile(emp)}
                                                    >
                                                        Profile
                                                    </button>
                                                    {canManage && (
                                                        <>
                                                            <button
                                                                className="btn btn-sm btn-success"
                                                                onClick={() => handleEdit(emp)}
                                                            >
                                                                Edit
                                                            </button>
                                                            <button
                                                                className="btn btn-sm btn-warning"
                                                                onClick={() => handleToggleStatus(emp)}
                                                            >
                                                                {emp.status === "ACTIVE" ? "Deactivate" : "Activate"}
                                                            </button>
                                                            <button
                                                                className="btn btn-sm btn-danger"
                                                                onClick={() => handleDelete(emp)}
                                                            >
                                                                Delete
                                                            </button>
                                                        </>
                                                    )}
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                        <div className="pagination">
                            <button
                                className="btn btn-sm btn-secondary"
                                disabled={currentPage <= 1}
                                onClick={() => setCurrentPage((p) => p - 1)}
                            >
                                Previous
                            </button>
                            <span>
                                Page {currentPage} of {totalPages} ({sortedEmployees.length} total)
                            </span>
                            <button
                                className="btn btn-sm btn-secondary"
                                disabled={currentPage >= totalPages}
                                onClick={() => setCurrentPage((p) => p + 1)}
                            >
                                Next
                            </button>
                        </div>
                    </>
                )}
            </div>

            {/* Employee Profile Modal */}
            {selectedEmployee && (
                <div className="modal-overlay" onClick={() => setSelectedEmployee(null)}>
                    <div className="modal-card" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h3>Employee Profile</h3>
                            <button className="modal-close" onClick={() => setSelectedEmployee(null)}>
                                ×
                            </button>
                        </div>

                        <div className="profile-details">
                            <div className="detail-row">
                                <span>Employee Code</span>
                                <strong>{selectedEmployee.employeeCode}</strong>
                            </div>
                            <div className="detail-row">
                                <span>Full Name</span>
                                <strong>{selectedEmployee.fullName}</strong>
                            </div>
                            <div className="detail-row">
                                <span>Email</span>
                                <strong>{selectedEmployee.email}</strong>
                            </div>
                            <div className="detail-row">
                                <span>Phone</span>
                                <strong>{selectedEmployee.phone || "-"}</strong>
                            </div>
                            <div className="detail-row">
                                <span>Department</span>
                                <strong>{selectedEmployee.department}</strong>
                            </div>
                            <div className="detail-row">
                                <span>Position</span>
                                <strong>{selectedEmployee.position}</strong>
                            </div>
                            <div className="detail-row">
                                <span>Hire Date</span>
                                <strong>{selectedEmployee.hireDate || "-"}</strong>
                            </div>
                            <div className="detail-row">
                                <span>Status</span>
                                <span
                                    className={`badge ${
                                        selectedEmployee.status === "ACTIVE" ? "badge-success" : "badge-muted"
                                    }`}
                                >
                                    {selectedEmployee.status}
                                </span>
                            </div>
                            <div className="detail-row">
                                <span>Base Salary</span>
                                <strong>
                                    {selectedEmployee.salary != null
                                        ? `$${Number(selectedEmployee.salary).toLocaleString("en-US", {
                                              minimumFractionDigits: 2
                                          })}`
                                        : "Restricted"}
                                </strong>
                            </div>
                        </div>

                        {profileBalances.length > 0 && (
                            <div className="profile-balances">
                                <h4>Leave Balances ({new Date().getFullYear()})</h4>
                                <div className="mini-balance-grid">
                                    {profileBalances.map((b) => (
                                        <div key={b.id} className="mini-stat">
                                            <span>{b.leaveType}</span>
                                            <strong>
                                                {b.remainingDays} / {b.totalAllocated} days
                                            </strong>
                                        </div>
                                    ))}
                                </div>
                            </div>
                        )}

                        <button
                            className="btn btn-primary btn-block"
                            style={{ marginTop: 18 }}
                            onClick={() => setSelectedEmployee(null)}
                        >
                            Close
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}
