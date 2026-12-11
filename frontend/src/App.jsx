
import { useEffect, useState } from "react";
import API from "./api/employeeApi";
import "./App.css";
import toast from "react-hot-toast";
function App() {
    const [employees, setEmployees] = useState([]);
    const [searchTerm, setSearchTerm] = useState("");
    const [sortBy, setSortBy] = useState("id");
    const [sortOrder, setSortOrder] = useState("asc");
    const [currentPage, setCurrentPage] = useState(1);
    const [employeesPerPage, setEmployeesPerPage] = useState(5);
    const totalEmployees = employees.length;
    const [selectedEmployee, setSelectedEmployee] = useState(null);
    const [showDetails, setShowDetails] = useState(false);

    const totalDepartments = new Set(
        employees.map((employee) => employee.department?.trim())
            .filter(Boolean)
    ).size;

    const averageSalary = employees.length > 0
        ? employees.reduce((total, employee) => total + Number(employee.salary || 0), 0) / employees.length
        : 0;

    const highestSalary = employees.length > 0
        ? Math.max(...employees.map((employee) => Number(employee.salary || 0)))
        : 0;


    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [validationErrors, setValidationErrors] = useState({});

    const [showForm, setShowForm] = useState(false);
    const [editingId, setEditingId] = useState(null);

    const initialFormData = {
        firstName: "",
        lastName: "",
        email: "",
        department: "",
        position: "",
        salary: ""
    };
    const handleViewDetails = (employee) => {
        setSelectedEmployee(employee);
        setShowDetails(true);
    };

    const [formData, setFormData] = useState(initialFormData);

    // Get all employees
    const fetchEmployees = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await API.get("/employees");
            setEmployees(response.data.data || []);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Failed to load employees. Please check the backend server."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchEmployees();
    }, []);
        const filteredEmployees = employees.filter((employee) => {
    const search = searchTerm.toLowerCase();

    return (
        employee.firstName?.toLowerCase().includes(search) ||
        employee.lastName?.toLowerCase().includes(search) ||
        employee.email?.toLowerCase().includes(search) ||
        employee.department?.toLowerCase().includes(search) ||
        employee.position?.toLowerCase().includes(search)
    );
});

    const sortedEmployees = [...filteredEmployees].sort((a, b) => {
        let valueA = a[sortBy];
        let valueB = b[sortBy];

        if (sortBy === "id" || sortBy === "salary") {
            valueA = Number(valueA);
            valueB = Number(valueB);
        } else {
            valueA = String(valueA || "").toLowerCase();
            valueB = String(valueB || "").toLowerCase();
        }

        if (valueA < valueB) return sortOrder === "asc" ? -1 : 1;
        if (valueA > valueB) return sortOrder === "asc" ? 1 : -1;

        return 0;
    });
            const totalPages = Math.ceil(
            sortedEmployees.length / employeesPerPage
            );

            const indexOfLastEmployee = currentPage * employeesPerPage;
            const indexOfFirstEmployee = indexOfLastEmployee - employeesPerPage;

            const currentEmployees = sortedEmployees.slice(
                indexOfFirstEmployee,
                indexOfLastEmployee
            );

        // Handle form input changes
        const handleChange = (e) => {
        const { name, value } = e.target;

        setFormData({
            ...formData,
            [name]: value
        });

        setValidationErrors({
            ...validationErrors,
            [name]: ""
        });
    };
        const validateForm = () => {
        const errors = {};

        if (!formData.firstName.trim()) {
            errors.firstName = "First name is required";
        }

        if (!formData.lastName.trim()) {
            errors.lastName = "Last name is required";
        }

        if (!formData.email.trim()) {
            errors.email = "Email is required";
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
            errors.email = "Please enter a valid email address";
        }

        if (!formData.department.trim()) {
            errors.department = "Department is required";
        }

        if (!formData.position.trim()) {
            errors.position = "Position is required";
        }

        if (formData.salary === "" || Number(formData.salary) <= 0) {
            errors.salary = "Salary must be greater than zero";
        }

        return errors;
    };

    // Add or update employee
    const handleSubmit = async (e) => {
        e.preventDefault();
        const errors = validateForm();

        setValidationErrors(errors);

        if (Object.keys(errors).length > 0) {
            return;
        }

        try {
            setError("");

            const employeeData = {
                ...formData,
                salary: Number(formData.salary)
            };

            if (editingId !== null) {
                await API.put(`/employees/${editingId}`, employeeData);
                toast.success("Employee updated successfully!");
            } else {
                await API.post("/employees", employeeData);
                toast.success("Employee added successfully!");
            }

            setFormData(initialFormData);
            setEditingId(null);
            setShowForm(false);

            await fetchEmployees();
        } catch (err) {
            const responseData = err.response?.data;
            let message = responseData?.message || "Operation failed.";

            if (responseData?.data && typeof responseData.data === "object") {
                const validationMessages = Object.values(responseData.data);
                message += "\n" + validationMessages.join("\n");
            }

            setError(message);
            toast.error(message);
        }
            };

    // Fill the form when editing
    const handleEdit = (employee) => {
        setFormData({
            firstName: employee.firstName || "",
            lastName: employee.lastName || "",
            email: employee.email || "",
            department: employee.department || "",
            position: employee.position || "",
            salary: employee.salary ?? ""
        });

        setEditingId(employee.id);
        setShowForm(true);
        setError("");
    };

    // Delete employee
    const handleDelete = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this employee?"
        );

        if (!confirmed) return;

        try {
            setError("");

            await API.delete(`/employees/${id}`);

            toast.success("Employee deleted successfully!");

            await fetchEmployees();
        } catch (err) {
            const message =
                err.response?.data?.message ||
                "Failed to delete employee.";

            setError(message);
            toast.error(message);
        }
    };

    // Cancel form
    const handleCancel = () => {
        setFormData(initialFormData);
        setEditingId(null);
        setShowForm(false);
        setError("");
    };

    return (
        <div className="app-container">
            <h1>EmployeeHub</h1>
            <p>Employee Management System</p>
            <div className="dashboard-stats">

    <div className="stat-card total-card">
        <h3>Total Employees</h3>
        <h2>{totalEmployees}</h2>
    </div>

        <div className="stat-card department-card">
            <h3>Departments</h3>
            <h2>{totalDepartments}</h2>
        </div>

        <div className="stat-card average-card">
            <h3>Average Salary</h3>
            <h2>{averageSalary.toLocaleString("en-US", {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            })}</h2>
        </div>

        <div className="stat-card highest-card">
            <h3>Highest Salary</h3>
            <h2>{highestSalary.toLocaleString("en-US", {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            })}</h2>
        </div>

    </div>

            {error && (
                <div className="error-message">
                    {error}
                </div>
            )}

            <div className="top-actions">
                <button
                    className={`action-btn ${showForm ? "close-btn" : "add-btn"}`}
                    onClick={() => setShowForm(!showForm)}
                >
                    {showForm ? "Close Form" : "+ Add Employee"}
                </button>

                <button
                    className="action-btn refresh-btn"
                    onClick={fetchEmployees}
                >
                    Refresh
                </button>
            </div>

            {showForm && (
                <div className="employee-form-container">
                    <h2>
                        {editingId !== null
                            ? "Edit Employee"
                            : "Add New Employee"}
                    </h2>

                    <form onSubmit={handleSubmit}>
                        <div className="form-field">
                        <input
                            type="text"
                            name="firstName"
                            placeholder="First Name"
                            value={formData.firstName}
                            onChange={handleChange}
                        />
                        {validationErrors.firstName && (
                            <small className="field-error">
                                {validationErrors.firstName}
                            </small>
                        )}
                    </div>

                        <div className="form-field">
                        <input
                            type="text"
                            name="lastName"
                            placeholder="Last Name"
                            value={formData.lastName}
                            onChange={handleChange}
                        />
                        {validationErrors.lastName && (
                            <small className="field-error">
                                {validationErrors.lastName}
                            </small>
                        )}
                    </div>

                        <div className="form-field">
                        <input
                            type="email"
                            name="email"
                            placeholder="Email"
                            value={formData.email}
                            onChange={handleChange}
                        />
                        {validationErrors.email && (
                            <small className="field-error">
                                {validationErrors.email}
                            </small>
                        )}
                    </div>

                        <div className="form-field">
                        <input
                            type="text"
                            name="department"
                            placeholder="Department"
                            value={formData.department}
                            onChange={handleChange}
                        />
                        {validationErrors.department && (
                            <small className="field-error">
                                {validationErrors.department}
                            </small>
                        )}
                    </div>
                        <div className="form-field">
                        <input
                            type="text"
                            name="position"
                            placeholder="Position"
                            value={formData.position}
                            onChange={handleChange}
                        />
                        {validationErrors.position && (
                            <small className="field-error">
                                {validationErrors.position}
                            </small>
                        )}
                    </div>

                        <div className="form-field">
                        <input
                            type="number"
                            name="salary"
                            placeholder="Salary"
                            value={formData.salary}
                            onChange={handleChange}
                            min="0.01"
                            step="0.01"
                        />
                        {validationErrors.salary && (
                            <small className="field-error">
                                {validationErrors.salary}
                            </small>
                        )}
                    </div>

                        <div className="form-actions">
                            <button type="submit" className="submit-btn">
                                {editingId !== null
                                    ? "Update Employee"
                                    : "Save Employee"}
                            </button>

                            <button
                                type="button"
                                className="cancel-btn"
                                onClick={handleCancel}
                            >
                                Cancel
                            </button>
                        </div>
                    </form>
                </div>
            )}

            <h2>Employee List</h2>

            <div className="sorting-container">
            <label>Sort By:</label>

            <select
                value={sortBy}
                onChange={(e) => setSortBy(e.target.value)}
            >
                <option value="id">ID</option>
                <option value="firstName">First Name</option>
                <option value="department">Department</option>
                <option value="salary">Salary</option>
            </select>

            <select
                value={sortOrder}
                onChange={(e) => setSortOrder(e.target.value)}
            >
                <option value="asc">Ascending ↑</option>
                <option value="desc">Descending ↓</option>
            </select>
        </div>

            <div className="search-container">
                <input
                    type="text"
                    placeholder="Search by name, email, department or position..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />
            </div>

            {loading ? (
                <p>Loading employees...</p>
            ) : sortedEmployees.length === 0 ? (
                <p>No employees found.</p>
            ) : (
                <div className="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>First Name</th>
                                <th>Last Name</th>
                                <th>Email</th>
                                <th>Department</th>
                                <th>Position</th>
                                <th>Salary</th>
                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>
                            {currentEmployees.map((employee) => (
                                <tr key={employee.id}>
                                    <td>{employee.id}</td>
                                    <td>{employee.firstName}</td>
                                    <td>{employee.lastName}</td>
                                    <td>{employee.email}</td>
                                    <td>{employee.department}</td>
                                    <td>{employee.position}</td>
                                    <td>{employee.salary}</td>

                                    <td>
                                    <button
                                        className="action-btn view-btn"
                                        onClick={() => handleViewDetails(employee)}
                                    >
                                        View
                                    </button>    
                                    <button
                                        className="action-btn edit-btn"
                                        onClick={() => handleEdit(employee)}
                                    >
                                        Edit
                                    </button>

                                    <button
                                        className="action-btn delete-btn"
                                        onClick={() => handleDelete(employee.id)}
                                    >
                                        Delete
                                    </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                    {sortedEmployees.length > 0 && (
                    <div className="pagination-container">

                        <button
                            className="pagination-btn"
                            onClick={() => setCurrentPage(currentPage - 1)}
                            disabled={currentPage === 1}
                        >
                            Previous
                        </button>

                        <span className="page-info">
                            Page {currentPage} of {totalPages}
                        </span>

                        <button
                            className="pagination-btn"
                            onClick={() => setCurrentPage(currentPage + 1)}
                            disabled={currentPage === totalPages}
                        >
                            Next
                        </button>

                    </div>
                )}
                </div>
            )}
        {showDetails && selectedEmployee && (
    <div className="modal-overlay">
        <div className="details-modal">

            <div className="modal-header">
                <h2>Employee Details</h2>

                <button
                    className="modal-close-btn"
                    onClick={() => {
                        setShowDetails(false);
                        setSelectedEmployee(null);
                    }}
                >
                    ×
                </button>
            </div>

            <div className="employee-details">

                <div className="detail-item">
                    <span>Employee ID</span>
                    <strong>{selectedEmployee.id}</strong>
                </div>

                <div className="detail-item">
                    <span>First Name</span>
                    <strong>{selectedEmployee.firstName}</strong>
                </div>

                <div className="detail-item">
                    <span>Last Name</span>
                    <strong>{selectedEmployee.lastName}</strong>
                </div>

                <div className="detail-item">
                    <span>Email</span>
                    <strong>{selectedEmployee.email}</strong>
                </div>

                <div className="detail-item">
                    <span>Department</span>
                    <strong>{selectedEmployee.department}</strong>
                </div>

                <div className="detail-item">
                    <span>Position</span>
                    <strong>{selectedEmployee.position}</strong>
                </div>

                <div className="detail-item">
                    <span>Salary</span>
                    <strong>
                        {Number(selectedEmployee.salary).toLocaleString("en-US", {
                            minimumFractionDigits: 2,
                            maximumFractionDigits: 2
                        })}
                    </strong>
                </div>

            </div>

            <button
                className="modal-done-btn"
                onClick={() => {
                    setShowDetails(false);
                    setSelectedEmployee(null);
                }}
            >
                Close
            </button>

        </div>
    </div>
)}
        </div>
    );
}

export default App;
