import axios from "axios";

const TOKEN_KEY = "eh_token";
const USER_KEY = "eh_user";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:9000/api";

const API = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        "Content-Type": "application/json"
    }
});

API.interceptors.request.use((config) => {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

let unauthorizedHandler = null;

export const setUnauthorizedHandler = (handler) => {
    unauthorizedHandler = handler;
};

API.interceptors.response.use(
    (response) => response,
    (error) => {
        const status = error.response?.status;
        const url = error.config?.url || "";
        if (
            status === 401 &&
            !url.includes("/auth/login") &&
            !url.includes("/auth/register") &&
            !url.includes("/auth/forgot-password") &&
            !url.includes("/auth/verify-reset-otp") &&
            !url.includes("/auth/reset-password")
        ) {
            if (unauthorizedHandler) {
                unauthorizedHandler();
            }
        }
        return Promise.reject(error);
    }
);

export const storage = {
    getToken: () => localStorage.getItem(TOKEN_KEY),
    getUser: () => {
        try {
            const raw = localStorage.getItem(USER_KEY);
            return raw ? JSON.parse(raw) : null;
        } catch {
            return null;
        }
    },
    setSession: (token, user) => {
        localStorage.setItem(TOKEN_KEY, token);
        localStorage.setItem(USER_KEY, JSON.stringify(user));
    },
    clearSession: () => {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }
};

export const extractErrorMessage = (err, fallback = "Operation failed.") => {
    if (!err.response) {
        return `Cannot reach the backend server (${API_BASE_URL}). Please ensure the backend is running.`;
    }
    const data = err.response.data;
    if (!data) return err.message || fallback;
    if (data.data && typeof data.data === "object" && !Array.isArray(data.data)) {
        const details = Object.values(data.data).filter(Boolean);
        if (details.length > 0) {
            return `${data.message || fallback}: ${details.join(", ")}`;
        }
    }
    return data.message || fallback;
};

export const authApi = {
    login: (payload) => API.post("/auth/login", payload),
    register: (payload) => API.post("/auth/register", payload),
    logout: () => API.post("/auth/logout"),
    me: () => API.get("/auth/me"),
    changePassword: (payload) => API.post("/auth/change-password", payload),
    forgotPassword: (payload) => API.post("/auth/forgot-password", payload),
    verifyResetOtp: (payload) => API.post("/auth/verify-reset-otp", payload),
    resetPassword: (payload) => API.post("/auth/reset-password", payload)
};

export const adminApi = {
    getPendingRegistrations: () => API.get("/admin/registrations/pending"),
    approveRegistration: (id, role) => API.put(`/admin/registrations/${id}/approve`, { role }),
    rejectRegistration: (id) => API.put(`/admin/registrations/${id}/reject`),
    getUsers: (status) => API.get("/admin/users", { params: status ? { status } : {} }),
    createUser: (payload) => API.post("/admin/users", payload),
    updateUserRole: (id, role) => API.put(`/admin/users/${id}/role`, { role }),
    updateUserStatus: (id, status) => API.put(`/admin/users/${id}/status`, { status })
};

export const employeeApi = {
    getAll: (params) => API.get("/employees", { params }),
    getById: (id) => API.get(`/employees/${id}`),
    getMe: () => API.get("/employees/me"),
    create: (payload) => API.post("/employees", payload),
    update: (id, payload) => API.put(`/employees/${id}`, payload),
    activate: (id) => API.patch(`/employees/${id}/activate`),
    deactivate: (id) => API.patch(`/employees/${id}/deactivate`),
    remove: (id) => API.delete(`/employees/${id}`)
};

export const departmentApi = {
    getAll: () => API.get("/departments"),
    getById: (id) => API.get(`/departments/${id}`),
    create: (payload) => API.post("/departments", payload),
    update: (id, payload) => API.put(`/departments/${id}`, payload),
    remove: (id) => API.delete(`/departments/${id}`),
    getEmployees: (id) => API.get(`/departments/${id}/employees`),
    assignEmployees: (id, employeeIds) => API.post(`/departments/${id}/employees`, { employeeIds })
};

export const attendanceApi = {
    checkIn: (payload = {}) => API.post("/attendance/check-in", payload),
    checkOut: (payload = {}) => API.post("/attendance/check-out", payload),
    record: (payload) => API.post("/attendance", payload),
    update: (id, payload) => API.put(`/attendance/${id}`, payload),
    getHistory: (params) => API.get("/attendance", { params }),
    getToday: () => API.get("/attendance/today"),
    getSummary: (params) => API.get("/attendance/summary", { params })
};

export const leaveApi = {
    submit: (payload) => API.post("/leaves", payload),
    getHistory: (params) => API.get("/leaves", { params }),
    approve: (id, comment) => API.put(`/leaves/${id}/approve`, { comment }),
    reject: (id, comment) => API.put(`/leaves/${id}/reject`, { comment }),
    cancel: (id) => API.put(`/leaves/${id}/cancel`),
    getBalances: (params) => API.get("/leaves/balances", { params }),
    updateAllocation: (payload) => API.put("/leaves/balances", payload)
};

export const salaryApi = {
    getHistory: (params) => API.get("/salaries", { params }),
    create: (payload) => API.post("/salaries", payload),
    update: (id, payload) => API.put(`/salaries/${id}`, payload),
    markPaid: (id, paymentDate) =>
        API.patch(`/salaries/${id}/mark-paid`, null, {
            params: paymentDate ? { paymentDate } : {}
        }),
    remove: (id) => API.delete(`/salaries/${id}`),
    getReport: (params) => API.get("/salaries/reports", { params }),
    downloadCsv: (params) => API.get("/salaries/reports/csv", { params, responseType: "blob" })
};

export const dashboardApi = {
    getSummary: () => API.get("/dashboard/summary")
};

export default API;
