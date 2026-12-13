
describe("EmployeeHub Attendance Management", () => {

    // -----------------------------------------------------
    // Helpers
    // -----------------------------------------------------

    const getField = (label) => {
        return cy.contains("label", label)
            .parent(".field-group")
            .find("input, select, textarea");
    };

    // Generate a date within the past several years.
    // This helps avoid duplicate employee/date combinations.
    const buildAttendanceData = () => {
        const daysAgo = Math.floor(Math.random() * 3000) + 1;

        const date = new Date(
            Date.now() - daysAgo * 24 * 60 * 60 * 1000
        );

        return {
            attendanceDate: date.toISOString().slice(0, 10),
            notes: `Cypress attendance test ${Date.now()}`
        };
    };

    const openRecordForm = () => {
        cy.contains("button", "+ Record Attendance")
            .should("be.visible")
            .click();

        cy.contains("Record Employee Attendance")
            .should("be.visible");

        cy.get("form.form-grid")
            .should("be.visible");
    };

    // Creates a record for the first available active employee.
    const createAttendanceRecord = (status = "PRESENT") => {
        const data = buildAttendanceData();

        openRecordForm();

        getField("Employee *")
            .should("be.visible")
            .find("option")
            .its("length")
            .should("be.greaterThan", 1);

        getField("Employee *").select(1);

        getField("Employee *")
            .find("option:selected")
            .invoke("text")
            .then((employeeText) => {

                data.employeeName = employeeText
                    .split("(")[0]
                    .trim();

                getField("Date")
                    .clear()
                    .type(data.attendanceDate);

                getField("Status")
                    .select(status);

                getField("Notes")
                    .type(data.notes);

                cy.contains("button", "Save Attendance")
                    .click();

                cy.contains("Attendance recorded!", {
                    timeout: 15000
                }).should("be.visible");

            });

        return cy.wrap(data);
    };


    // -----------------------------------------------------
    // Login and navigation
    // -----------------------------------------------------

    beforeEach(() => {

        cy.visit("http://localhost:5173");

        cy.env(["adminEmail", "adminPassword"]).then((env) => {

            expect(env.adminEmail).to.be.a("string").and.not.be.empty;
            expect(env.adminPassword).to.be.a("string").and.not.be.empty;

            cy.get('input[type="email"]')
                .type(env.adminEmail);

            cy.get('input[type="password"]')
                .type(env.adminPassword, { log: false });

            cy.get('button[type="submit"]').click();

            cy.get(".sidebar-nav", { timeout: 15000 })
                .should("be.visible");

            cy.contains(
                ".sidebar-nav .nav-item",
                "Attendance",
                { timeout: 15000 }
            )
                .should("be.visible")
                .click();

            cy.get(".main-content h2", { timeout: 15000 })
                .should("be.visible")
                .and("contain.text", "Attendance Management");

        });

    });


    // =====================================================
    // TEST 1: Display Attendance Management page
    // =====================================================

    it("should display the Attendance Management page", () => {

        cy.get(".main-content h2")
            .should("be.visible")
            .and("contain.text", "Attendance Management");

        cy.contains("Today's Check-In / Check-Out")
            .should("be.visible");

        cy.contains("Attendance History")
            .should("be.visible");

        cy.contains("button", "+ Record Attendance")
            .should("be.visible");

        cy.contains("button", "Refresh")
            .should("be.visible");

    });


    // =====================================================
    // TEST 2: Display attendance summary
    // =====================================================

    it("should display attendance summary statistics", () => {

        cy.get(".kpi-grid", { timeout: 15000 })
            .should("be.visible");

        cy.get(".mini-stat")
            .should("have.length", 4);

        cy.contains(".mini-stat", "Total Records")
            .should("be.visible");

        cy.contains(".mini-stat", "Present / Late / Half")
            .should("be.visible");

        cy.contains(".mini-stat", "Absent / On Leave")
            .should("be.visible");

        cy.contains(".mini-stat", "Total / Avg Working Hours")
            .should("be.visible");

    });


    // =====================================================
    // TEST 3: Verify attendance table headers
    // =====================================================

    it("should display all attendance table headers", () => {

        createAttendanceRecord("PRESENT").then(() => {

            const headers = [
                "Date",
                "Employee",
                "Department",
                "Check In",
                "Check Out",
                "Working Hours",
                "Status",
                "Notes",
                "Actions"
            ];

            headers.forEach((header) => {

                cy.get(".table-wrap table")
                    .contains("th", header)
                    .scrollIntoView()
                    .should("exist")
                    .and("contain.text", header);

            });

        });

    });


    // =====================================================
    // TEST 4: Open Record Attendance form
    // =====================================================

    it("should open the Record Attendance form", () => {

        openRecordForm();

        getField("Employee *")
            .should("be.visible");

        getField("Date")
            .should("be.visible");

        getField("Status")
            .should("be.visible");

        getField("Check-In Time")
            .should("be.visible");

        getField("Check-Out Time")
            .should("be.visible");

        getField("Notes")
            .should("be.visible");

        cy.contains("button", "Save Attendance")
            .should("be.visible");

        cy.contains("button", "Cancel")
            .should("be.visible");

    });


    // =====================================================
    // TEST 5: Display active employees
    // =====================================================

    it("should display active employees in the attendance form", () => {

        openRecordForm();

        getField("Employee *")
            .find("option")
            .should("have.length.greaterThan", 1);

        getField("Employee *")
            .find("option")
            .first()
            .should("contain.text", "-- Select Employee --");

    });


    // =====================================================
    // TEST 6: Validate required employee and date
    // =====================================================

    it("should validate required employee and date fields", () => {

        openRecordForm();

        getField("Employee *")
            .select("");

        getField("Date")
            .clear();

        cy.contains("button", "Save Attendance")
            .click();

        cy.contains("Employee and date are required.")
            .should("be.visible");

        // Form should remain open.
        cy.get("form.form-grid")
            .should("be.visible");

    });


    // =====================================================
    // TEST 7: Record PRESENT attendance
    // =====================================================

    it("should successfully record PRESENT attendance", () => {

        createAttendanceRecord("PRESENT").then((data) => {

            // Find the exact newly created attendance record using its date.
            cy.contains("tr", data.attendanceDate, { timeout: 15000 })
            .should("be.visible")
            .and("contain.text", data.employeeName)
            .and("contain.text", "PRESENT");

        });

    });


    // =====================================================
    // TEST 8: Record ABSENT attendance
    // =====================================================

    it("should successfully record ABSENT attendance", () => {

        const data = buildAttendanceData();

        openRecordForm();

        getField("Employee *")
            .select(1);

        getField("Employee *")
            .find("option:selected")
            .invoke("text")
            .then((employeeText) => {

                data.employeeName = employeeText
                    .split("(")[0]
                    .trim();

                getField("Date")
                    .clear()
                    .type(data.attendanceDate);

                getField("Status")
                    .select("ABSENT");

                // Time fields should be disabled for ABSENT.
                getField("Check-In Time")
                    .should("be.disabled");

                getField("Check-Out Time")
                    .should("be.disabled");

                cy.contains("button", "Save Attendance")
                    .click();

                cy.contains("Attendance recorded!", {
                    timeout: 15000
                }).should("be.visible");

                cy.contains("tr", data.employeeName, {
                    timeout: 15000
                })
                    .should("be.visible")
                    .and("contain.text", "ABSENT");

            });

    });


    // =====================================================
    // TEST 9: Edit attendance record
    // =====================================================

    it("should successfully update an attendance record", () => {

        createAttendanceRecord("PRESENT").then((data) => {

            cy.contains("tr", data.employeeName, {
                timeout: 15000
            }).within(() => {

                cy.contains("button", "Edit")
                    .click();

            });

            cy.contains("Update Attendance Record")
                .should("be.visible");

            getField("Notes")
                .clear()
                .type("Updated by Cypress automation.");

            cy.contains("button", "Update Attendance")
                .click();

            cy.contains("Attendance record updated!", {
                timeout: 15000
            }).should("be.visible");

            cy.contains("tr", data.employeeName)
                .should("contain.text", "Updated by Cypress automation.");

        });

    });


    // =====================================================
    // TEST 10: Filter by attendance status
    // =====================================================

    it("should filter attendance records by status", () => {

        createAttendanceRecord("PRESENT").then(() => {

            cy.intercept("GET", "**/api/attendance**")
                .as("attendanceFilter");

            cy.get(".filter-bar .filter-controls select")
                .last()
                .select("PRESENT");

            cy.wait("@attendanceFilter").then((interception) => {

                expect(interception.request.url)
                    .to.include("status=PRESENT");

            });

            cy.get(".filter-bar .filter-controls select")
                .last()
                .should("have.value", "PRESENT");

        });

    });


    // =====================================================
    // TEST 11: Filter by date range
    // =====================================================

    it("should filter attendance records by date range", () => {

        const startDate = "2020-01-01";
        const endDate = "2020-12-31";

        cy.intercept("GET", "**/api/attendance**")
            .as("attendanceDateFilter");

        cy.get('.filter-bar input[title="Start Date"]')
            .clear()
            .type(startDate);

        cy.wait("@attendanceDateFilter").then((interception) => {

            expect(interception.request.url)
                .to.include("startDate=2020-01-01");

        });

        cy.intercept("GET", "**/api/attendance**")
            .as("attendanceEndDateFilter");

        cy.get('.filter-bar input[title="End Date"]')
            .clear()
            .type(endDate);

        cy.wait("@attendanceEndDateFilter").then((interception) => {

            expect(interception.request.url)
                .to.include("startDate=2020-01-01");

            expect(interception.request.url)
                .to.include("endDate=2020-12-31");

        });

    });


    // =====================================================
    // TEST 12: Filter by employee
    // =====================================================

    it("should filter attendance records by employee", () => {

        cy.get(".filter-bar .filter-controls select")
            .first()
            .find("option")
            .should("have.length.greaterThan", 1);

        cy.intercept("GET", "**/api/attendance**")
            .as("attendanceEmployeeFilter");

        cy.get(".filter-bar .filter-controls select")
            .first()
            .select(1);

        cy.wait("@attendanceEmployeeFilter").then((interception) => {

            expect(interception.request.url)
                .to.include("employeeId=");

        });

        cy.get(".filter-bar .filter-controls select")
            .first()
            .should("not.have.value", "");

    });


    // =====================================================
    // TEST 13: Clear attendance filters
    // =====================================================

    it("should clear all attendance filters", () => {

        cy.get(".filter-bar .filter-controls select")
            .last()
            .select("PRESENT");

        cy.get(".filter-bar .filter-controls select")
            .last()
            .should("have.value", "PRESENT");

        cy.contains("button", "Clear Filters")
            .click();

        cy.get(".filter-bar .filter-controls select")
            .first()
            .should("have.value", "");

        cy.get(".filter-bar .filter-controls select")
            .last()
            .should("have.value", "");

        cy.get('.filter-bar input[title="Start Date"]')
            .should("have.value", "");

        cy.get('.filter-bar input[title="End Date"]')
            .should("have.value", "");

    });


    // =====================================================
    // TEST 14: Refresh attendance data
    // =====================================================

    it("should refresh attendance data", () => {

        cy.intercept("GET", "**/api/attendance**")
            .as("attendanceRefresh");

        cy.contains("button", "Refresh")
            .should("be.visible")
            .click();

        cy.wait("@attendanceRefresh")
            .its("response.statusCode")
            .should("eq", 200);

        cy.get(".main-content h2")
            .should("contain.text", "Attendance Management");

    });

});
