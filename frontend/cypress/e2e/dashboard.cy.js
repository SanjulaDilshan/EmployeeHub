
const loginAsAdmin = () => {
    cy.env(["adminEmail", "adminPassword"]).then(
        ({ adminEmail, adminPassword }) => {
            expect(adminEmail).to.be.a("string").and.not.be.empty;
            expect(adminPassword).to.be.a("string").and.not.be.empty;

            cy.get('input[type="email"]').type(adminEmail);
            cy.get('input[type="password"]').type(adminPassword, {
                log: false
            });

            cy.get('button[type="submit"]').click();
        }
    );

    cy.get(".sidebar-nav", { timeout: 15000 }).should("be.visible");
};

describe("EmployeeHub Dashboard Tests", () => {

    beforeEach(() => {
        cy.intercept("GET", "**/api/dashboard/summary").as("dashboardSummary");

        cy.visit("http://localhost:5173");

        loginAsAdmin();

        cy.wait("@dashboardSummary")
            .its("response.statusCode")
            .should("eq", 200);

        cy.get(".main-content h2", { timeout: 15000 })
            .should("contain.text", "Executive Dashboard & Reports");
    });

    // 1. Display dashboard
    it("should display the dashboard page", () => {
        cy.contains("Executive Dashboard & Reports").should("be.visible");

        cy.contains(
            "Real-time overview of workforce headcount"
        ).should("be.visible");

        cy.contains("button", "Refresh").should("be.visible");
    });

    // 2. Display primary KPI cards
    it("should display all four primary KPI cards", () => {
        cy.get(".kpi-grid").first().within(() => {
            cy.contains(".kpi-label", "Total Employees").should("be.visible");
            cy.contains(".kpi-label", "Active Employees").should("be.visible");
            cy.contains(".kpi-label", "Inactive Employees").should("be.visible");
            cy.contains(".kpi-label", "Departments").should("be.visible");
        });
    });

    // 3. Display KPI values
    it("should display numeric values in the KPI cards", () => {
        cy.get(".kpi-grid").first()
            .find(".kpi-card .kpi-value")
            .should("have.length", 4)
            .each(($value) => {
                expect($value.text().trim()).to.match(/^[\d,]+$/);
            });
    });

    // 4. Display attendance summary
    it("should display the attendance summary panel", () => {
        cy.contains(".panel-header h3", "Attendance Summary")
            .should("be.visible");
    });

    // 5. Display attendance statistics
    it("should display all attendance statistics", () => {
        cy.contains(".panel-header h3", "Attendance Summary")
            .closest(".panel")
            .within(() => {
                cy.contains("Present").should("be.visible");
                cy.contains("Late").should("be.visible");
                cy.contains("Half Day").should("be.visible");
                cy.contains("Absent").should("be.visible");
                cy.contains("On Leave").should("be.visible");
                cy.contains("Avg Hours (Month)").should("be.visible");
            });
    });

    // 6. Display leave summary
    it("should display the leave request summary panel", () => {
        cy.contains(".panel-header h3", "Leave Request Summary")
            .should("be.visible");
    });

    // 7. Display leave statistics
    it("should display all leave request statistics", () => {
        cy.contains(".panel-header h3", "Leave Request Summary")
            .closest(".panel")
            .within(() => {
                cy.contains("Total Requests").should("be.visible");
                cy.contains("Pending").should("be.visible");
                cy.contains("Approved").should("be.visible");
                cy.contains("Rejected").should("be.visible");
                cy.contains("Annual / Sick").should("be.visible");
                cy.contains("Casual / Unpaid").should("be.visible");
            });
    });

    // 8. Display payroll overview
    it("should display payroll overview for Admin", () => {
        cy.contains("Payroll & Salary Overview", { timeout: 15000 })
            .should("be.visible");
    });

    // 9. Display payroll statistics
    it("should display all payroll statistics", () => {
        cy.contains(".panel-header h3", "Payroll & Salary Overview")
            .closest(".panel")
            .within(() => {
                cy.contains("Monthly Base Salary Pool").should("be.visible");
                cy.contains("Average Base Salary").should("be.visible");
                cy.contains("Highest Base Salary").should("be.visible");
                cy.contains("This Month Net Payroll").should("be.visible");
            });
    });

    // 10. Display department statistics
    it("should display the department statistics panel", () => {
        cy.contains(".panel-header h3", "Department Statistics")
            .should("be.visible");
    });

    // 11. Display department table headers
    it("should display all department statistics table columns", () => {
        cy.contains(".panel-header h3", "Department Statistics")
            .closest(".panel")
            .within(() => {
                cy.get("table thead th").should("have.length", 8);

                [
                    "Code",
                    "Department",
                    "Total Employees",
                    "Active",
                    "Inactive",
                    "Total Base Salary",
                    "Average Salary",
                    "Share"
                ].forEach((heading) => {
                    cy.get("table thead")
                        .should("contain.text", heading);
                });
            });
    });

    // 12. Display department employee shares
    it("should display employee share percentages for departments", () => {
        cy.contains(".panel-header h3", "Department Statistics")
            .closest(".panel")
            .within(() => {
                cy.get("table tbody").then(($tbody) => {
                    const rows = $tbody.find("tr");

                    if (rows.length > 0) {
                        cy.wrap(rows).each(($row) => {
                            cy.wrap($row)
                                .find("td")
                                .last()
                                .invoke("text")
                                .should("match", /\d+%/);
                        });
                    } else {
                        cy.contains("No departments created yet.")
                            .should("be.visible");
                    }
                });
            });
    });

    // 13. Refresh dashboard
    it("should refresh dashboard data", () => {
        cy.get(".section-header")
            .contains("button", "Refresh")
            .click();

        cy.wait("@dashboardSummary")
            .its("response.statusCode")
            .should("eq", 200);

        cy.contains("Executive Dashboard & Reports")
            .should("be.visible");
    });

    // 14. Navigate to department management
    it("should navigate to department management", () => {
        cy.contains(".panel-header h3", "Department Statistics")
            .closest(".panel")
            .contains("button", "Manage Departments")
            .click();

        cy.get(".main-content", { timeout: 15000 })
            .should("contain.text", "Department");
    });

    // 15. Navigate to salary reports
    it("should navigate to salary management from payroll overview", () => {
        cy.contains(".panel-header h3", "Payroll & Salary Overview")
            .closest(".panel")
            .contains("button", "Open Salary Reports")
            .click();

        cy.get(".main-content h2", { timeout: 15000 })
            .should("contain.text", "Salary Management & Reports");
    });

    // 16. Personal workspace conditional display
    it("should display the personal workspace when an employee profile is linked", () => {
        cy.get("body").then(($body) => {
            if ($body.find(".personal-banner").length > 0) {
                cy.get(".personal-banner").should("be.visible");

                cy.get(".personal-banner")
                    .should("contain.text", "My Workspace")
                    .and("contain.text", "Request Leave");
            } else {
                cy.get(".personal-banner").should("not.exist");
            }
        });
    });

});
