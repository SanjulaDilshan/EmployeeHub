import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import { departmentApi, employeeApi, extractErrorMessage } from "../api/employeeApi";

const INITIAL_DEPT = {
    name: "",
    code: "",
    managerName: "",
    description: "",
    active: true
};

export default function DepartmentsView({ user }) {
    const canManage = user?.role === "ADMIN" || user?.role === "HR";

    const [departments, setDepartments] = useState([]);
    const [allEmployees, setAllEmployees] = useState([]);
    const [loading, setLoading] = useState(false);

    const [showForm, setShowForm] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [formData, setFormData] = useState(INITIAL_DEPT);

    const [viewingDept, setViewingDept] = useState(null);
    const [deptEmployees, setDeptEmployees] = useState([]);

    const [assignDept, setAssignDept] = useState(null);
    const [selectedEmpIds, setSelectedEmpIds] = useState([]);

    const loadDepartments = async () => {
        try {
            setLoading(true);
            const [deptRes, empRes] = await Promise.all([
                departmentApi.getAll(),
                employeeApi.getAll({})
            ]);
            setDepartments(deptRes.data.data || []);
            setAllEmployees(empRes.data.data || []);
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to load departments."));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadDepartments();
    }, []);

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!formData.name.trim()) {
            toast.error("Department name is required.");
            return;
        }
        try {
            const payload = {
                name: formData.name.trim(),
                code: formData.code.trim() || null,
                managerName: formData.managerName.trim() || null,
                description: formData.description.trim() || null,
                active: formData.active
            };
            if (editingId !== null) {
                await departmentApi.update(editingId, payload);
                toast.success("Department updated successfully!");
            } else {
                await departmentApi.create(payload);
                toast.success("Department created successfully!");
            }
            setShowForm(false);
            setEditingId(null);
            setFormData(INITIAL_DEPT);
            await loadDepartments();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to save department."));
        }
    };

    const handleEdit = (dept) => {
        setFormData({
            name: dept.name || "",
            code: dept.code || "",
            managerName: dept.managerName || "",
            description: dept.description || "",
            active: dept.active
        });
        setEditingId(dept.id);
        setShowForm(true);
    };

    const handleDelete = async (dept) => {
        if (!window.confirm(`Delete department "${dept.name}"?`)) return;
        try {
            await departmentApi.remove(dept.id);
            toast.success("Department deleted.");
            await loadDepartments();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to delete department."));
        }
    };

    const handleViewEmployees = async (dept) => {
        try {
            const res = await departmentApi.getEmployees(dept.id);
            setDeptEmployees(res.data.data || []);
            setViewingDept(dept);
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to load department employees."));
        }
    };

    const openAssignModal = (dept) => {
        setAssignDept(dept);
        setSelectedEmpIds([]);
    };

    const toggleEmployeeSelection = (id) => {
        setSelectedEmpIds((prev) =>
            prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
        );
    };

    const handleAssignSubmit = async (e) => {
        e.preventDefault();
        if (selectedEmpIds.length === 0) {
            toast.error("Select at least one employee to assign.");
            return;
        }
        try {
            await departmentApi.assignEmployees(assignDept.id, selectedEmpIds);
            toast.success(`Assigned ${selectedEmpIds.length} employee(s) to ${assignDept.name}`);
            setAssignDept(null);
            await loadDepartments();
        } catch (err) {
            toast.error(extractErrorMessage(err, "Failed to assign employees."));
        }
    };

    return (
        <div className="view-stack">
            <div className="section-header">
                <div>
                    <h2>Department Management</h2>
                    <p className="muted-text">
                        Create and manage organizational departments, assign employees, and view team rosters.
                    </p>
                </div>
                <div className="header-actions">
                    {canManage && (
                        <button
                            className={`btn ${showForm ? "btn-danger" : "btn-primary"}`}
                            onClick={() => {
                                setShowForm(!showForm);
                                setEditingId(null);
                                setFormData(INITIAL_DEPT);
                            }}
                        >
                            {showForm ? "Close Form" : "+ Create Department"}
                        </button>
                    )}
                    <button className="btn btn-secondary" onClick={loadDepartments}>
                        Refresh
                    </button>
                </div>
            </div>

            {showForm && canManage && (
                <div className="panel">
                    <h3>{editingId !== null ? "Update Department" : "Create Department"}</h3>
                    <form onSubmit={handleSubmit} className="form-grid">
                        <div className="field-group">
                            <label>Department Name *</label>
                            <input
                                type="text"
                                placeholder="e.g. Engineering"
                                value={formData.name}
                                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Code (optional)</label>
                            <input
                                type="text"
                                placeholder="e.g. ENG"
                                value={formData.code}
                                onChange={(e) => setFormData({ ...formData, code: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Manager / Lead Name</label>
                            <input
                                type="text"
                                placeholder="e.g. Alice Johnson"
                                value={formData.managerName}
                                onChange={(e) => setFormData({ ...formData, managerName: e.target.value })}
                            />
                        </div>

                        <div className="field-group">
                            <label>Status</label>
                            <select
                                value={formData.active ? "true" : "false"}
                                onChange={(e) => setFormData({ ...formData, active: e.target.value === "true" })}
                            >
                                <option value="true">Active</option>
                                <option value="false">Inactive</option>
                            </select>
                        </div>

                        <div className="field-group full-span">
                            <label>Description</label>
                            <textarea
                                rows={2}
                                placeholder="Department responsibilities and scope..."
                                value={formData.description}
                                onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                            />
                        </div>

                        <div className="form-actions full-span">
                            <button type="submit" className="btn btn-primary">
                                {editingId !== null ? "Update Department" : "Create Department"}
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

            <div className="panel">
                {loading ? (
                    <p>Loading departments...</p>
                ) : departments.length === 0 ? (
                    <p className="muted-text">No departments found. Create your first department above.</p>
                ) : (
                    <div className="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Code</th>
                                    <th>Name</th>
                                    <th>Manager</th>
                                    <th>Description</th>
                                    <th>Employees (Active / Total)</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {departments.map((d) => (
                                    <tr key={d.id}>
                                        <td>
                                            <span className="code-pill">{d.code || "-"}</span>
                                        </td>
                                        <td>
                                            <strong>{d.name}</strong>
                                        </td>
                                        <td>{d.managerName || "-"}</td>
                                        <td>{d.description || "-"}</td>
                                        <td>
                                            <span className="badge badge-info">
                                                {d.activeEmployees} / {d.totalEmployees}
                                            </span>
                                        </td>
                                        <td>
                                            <span className={`badge ${d.active ? "badge-success" : "badge-muted"}`}>
                                                {d.active ? "ACTIVE" : "INACTIVE"}
                                            </span>
                                        </td>
                                        <td>
                                            <div className="row-actions">
                                                <button
                                                    className="btn btn-sm btn-info"
                                                    onClick={() => handleViewEmployees(d)}
                                                >
                                                    View Roster
                                                </button>
                                                {canManage && (
                                                    <>
                                                        <button
                                                            className="btn btn-sm btn-primary"
                                                            onClick={() => openAssignModal(d)}
                                                        >
                                                            Assign
                                                        </button>
                                                        <button
                                                            className="btn btn-sm btn-success"
                                                            onClick={() => handleEdit(d)}
                                                        >
                                                            Edit
                                                        </button>
                                                        <button
                                                            className="btn btn-sm btn-danger"
                                                            onClick={() => handleDelete(d)}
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
                )}
            </div>

            {/* Department Employees Modal */}
            {viewingDept && (
                <div className="modal-overlay" onClick={() => setViewingDept(null)}>
                    <div className="modal-card modal-wide" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h3>
                                {viewingDept.name} ({viewingDept.code}) — Employees
                            </h3>
                            <button className="modal-close" onClick={() => setViewingDept(null)}>
                                ×
                            </button>
                        </div>

                        {deptEmployees.length === 0 ? (
                            <p className="muted-text">No employees currently assigned to this department.</p>
                        ) : (
                            <div className="table-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Code</th>
                                            <th>Name</th>
                                            <th>Email</th>
                                            <th>Position</th>
                                            <th>Status</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {deptEmployees.map((emp) => (
                                            <tr key={emp.id}>
                                                <td>{emp.employeeCode}</td>
                                                <td>{emp.fullName}</td>
                                                <td>{emp.email}</td>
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
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </div>
                </div>
            )}

            {/* Assign Employees Modal */}
            {assignDept && (
                <div className="modal-overlay" onClick={() => setAssignDept(null)}>
                    <div className="modal-card modal-wide" onClick={(e) => e.stopPropagation()}>
                        <div className="modal-header">
                            <h3>Assign Employees to {assignDept.name}</h3>
                            <button className="modal-close" onClick={() => setAssignDept(null)}>
                                ×
                            </button>
                        </div>

                        <form onSubmit={handleAssignSubmit}>
                            <p className="muted-text" style={{ marginBottom: 12 }}>
                                Select employees to move/assign into <strong>{assignDept.name}</strong>:
                            </p>
                            <div className="checkbox-list">
                                {allEmployees.map((emp) => (
                                    <label key={emp.id} className="checkbox-item">
                                        <input
                                            type="checkbox"
                                            checked={selectedEmpIds.includes(emp.id)}
                                            onChange={() => toggleEmployeeSelection(emp.id)}
                                        />
                                        <span>
                                            <strong>{emp.fullName}</strong> ({emp.employeeCode}) — Current:{" "}
                                            {emp.department}
                                        </span>
                                    </label>
                                ))}
                            </div>
                            <div className="form-actions" style={{ marginTop: 16 }}>
                                <button type="submit" className="btn btn-primary">
                                    Assign Selected ({selectedEmpIds.length})
                                </button>
                                <button
                                    type="button"
                                    className="btn btn-secondary"
                                    onClick={() => setAssignDept(null)}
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
