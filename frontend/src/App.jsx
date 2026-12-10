
import { useEffect, useState } from "react";
import API from "./api/employeeApi";
import "./App.css";

function App() {
    const [employees, setEmployees] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        fetchEmployees();
    }, []);

    const fetchEmployees = async () => {
        try {
            const response = await API.get("/employees");

            setEmployees(response.data.data);
        } catch (error) {
            setError("Failed to load employees. Please check the backend.");
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="app">
            <h1>EmployeeHub</h1>
            <h2>Employee Management System</h2>

            {loading && <p>Loading employees...</p>}

            {error && <p className="error">{error}</p>}

            {!loading && !error && (
                <div>
                    <h3>Employee List</h3>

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
                            </tr>
                        </thead>

                        <tbody>
                            {employees.map((employee) => (
                                <tr key={employee.id}>
                                    <td>{employee.id}</td>
                                    <td>{employee.firstName}</td>
                                    <td>{employee.lastName}</td>
                                    <td>{employee.email}</td>
                                    <td>{employee.department}</td>
                                    <td>{employee.position}</td>
                                    <td>{employee.salary}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>

                    {employees.length === 0 && (
                        <p>No employees found.</p>
                    )}
                </div>
            )}
        </div>
    );
}

export default App;
