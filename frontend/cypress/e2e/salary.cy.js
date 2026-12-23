
const getField = (label) => {
    return cy.contains("label", label)
        .parent(".field-group")
        .find("input, select, textarea");
};

const buildSalaryData = () => ({
    payMonth: String(Math.floor(Math.random() * 12) + 1),
    payYear: String(new Date().getFullYear()),
    allowances: "100",
    bonus: "50",
    deductions: "25",
    notes: `Cypress salary test ${Date.now()}`
});

const openSalaryForm = () => {
    cy.contains("button", "+ Record Salary")
        .should("be.visible")
        .click();

    cy.contains("h3", "Record Employee Salary")
        .should("be.visible");

    cy.get("form.form-grid").should("be.visible");
};

const findSalaryRow = (data) => {
    expect(data.salaryId, "Salary database ID").to.exist;

    return cy.get(
        `[data-cy="salary-row-${data.salaryId}"]`,
        { timeout: 15000 }
    );
};

// Create a salary record and capture its database ID.
const createSalaryRecord = () => {
    const data = buildSalaryData();

    openSalaryForm();

    getField("Employee *")
        .find("option")
        .should("have.length.greaterThan", 1)
        .then(($options) => {
            const employeeIndex =
                1 + Math.floor(Math.random() * ($options.length - 1));

            const selectedOption = $options[employeeIndex];

            data.employeeId = selectedOption.value;

            data.employeeName = selectedOption.textContent
                .split("(")[0]
                .trim();

            getField("Employee *").select(data.employeeId);
        });

    getField("Pay Month (1-12) *")
        .clear()
        .type(data.payMonth);

    getField("Pay Year *")
        .clear()
        .type(data.payYear);

    getField("Allowances").clear().type(data.allowances);
    getField("Bonus").clear().type(data.bonus);
    getField("Deductions").clear().type(data.deductions);

    getField("Notes").type(data.notes);

    // Capture the actual salary creation API response.
    cy.intercept("POST", "**/api/salaries").as("createSalary");

    cy.contains("button", "Save Salary").click();

    cy.wait("@createSalary", { timeout: 15000 }).then(
        ({ request, response }) => {
            expect(response, "Salary creation response").to.exist;

            expect(response.statusCode).to.equal(201);

            cy.log("Salary POST request:");
            cy.log(JSON.stringify(request.body));

            cy.log("Salary POST response:");
            cy.log(JSON.stringify(response.body));

            console.log("SALARY POST REQUEST:", request.body);
            console.log("SALARY POST RESPONSE:", response.body);

            expect(response.body.success).to.equal(true);

            const createdRecord = response.body.data;

            expect(
                createdRecord,
                "Created salary response data"
            ).to.exist;

            expect(
                createdRecord,
                "Created salary response must contain database ID"
            ).to.have.property("id");

            expect(
                createdRecord.id,
                "Salary database ID"
            ).to.not.be.null;

            data.salaryId = createdRecord.id;

            expect(data.salaryId).to.exist;
        }
    );

    cy.contains("Salary record created!", {
        timeout: 15000
    }).should("be.visible");

    findSalaryRow(data).should("be.visible");

    return cy.wrap(data);
};

describe("EmployeeHub Salary Management", () => {

    beforeEach(() => {
        cy.visit("http://localhost:5173");

        cy.env(["adminEmail", "adminPassword"]).then(
            ({ adminEmail, adminPassword }) => {
                expect(adminEmail).to.be.a("string").and.not.be.empty;
                expect(adminPassword).to.be.a("string").and.not.be.empty;

                cy.get('input[type="email"]').type(adminEmail);

                cy.get('input[type="password"]')
                    .type(adminPassword, { log: false });

                cy.get('button[type="submit"]').click();
            }
        );

        cy.get(".sidebar-nav", { timeout: 15000 })
            .should("be.visible");

        cy.contains(".sidebar-nav .nav-item", "Salaries")
            .should("be.visible")
            .click();

        cy.get(".main-content h2")
            .should("contain.text", "Salary Management & Reports");
    });

    // 1. Display salary management page.
    it("should display the Salary Management page", () => {
        cy.get(".main-content h2")
            .should("contain.text", "Salary Management & Reports");

        cy.contains("Salary History").should("be.visible");
        cy.contains("Salary Reports").should("be.visible");
        cy.contains("+ Record Salary").should("be.visible");
    });

    // 2. Open salary form.
    it("should open the salary record form", () => {
        openSalaryForm();

        cy.contains("h3", "Record Employee Salary")
            .should("be.visible");

        cy.contains("button", "Save Salary")
            .should("be.visible");
    });

    // 3. Display employees.
    it("should display employees in the salary form", () => {
        openSalaryForm();

        getField("Employee *")
            .find("option")
            .should("have.length.greaterThan", 1);
    });

    // 4. Validate missing employee.
    it("should validate a missing employee", () => {
        openSalaryForm();

        cy.contains("button", "Save Salary").click();

        cy.contains("Employee, month, and year are required.")
            .should("be.visible");
    });

    // 5. Prevent deductions exceeding gross salary.
    it("should prevent deductions from exceeding gross salary", () => {
        openSalaryForm();

        getField("Employee *")
            .find("option")
            .eq(1)
            .then(($option) => {
                getField("Employee *").select($option.val());
            });

        getField("Base Salary *").clear().type("1000");
        getField("Allowances").clear().type("100");
        getField("Bonus").clear().type("50");
        getField("Deductions").clear().type("2000");

        cy.contains("button", "Save Salary").click();

        cy.contains("Deductions cannot exceed gross salary.")
            .should("be.visible");
    });

    // 6. Calculate net salary.
    it("should calculate the net salary correctly", () => {
        openSalaryForm();

        getField("Employee *")
            .find("option")
            .eq(1)
            .then(($option) => {
                getField("Employee *").select($option.val());
            });

        getField("Base Salary *").clear().type("1000");
        getField("Allowances").clear().type("200");
        getField("Bonus").clear().type("100");
        getField("Deductions").clear().type("50");

        cy.get(".net-preview")
            .should("contain.text", "1,250.00");
    });

    // 7. Create salary record.
    it("should successfully create a salary record", () => {
        createSalaryRecord().then((data) => {
            findSalaryRow(data)
                .should("contain.text", data.employeeName)
                .and("contain.text", "PENDING");
        });
    });

    // 8. Update salary record.
    it("should successfully update a salary record", () => {
        createSalaryRecord().then((data) => {
            findSalaryRow(data)
                .contains("button", "Edit")
                .click();

            cy.contains("h3", "Update Salary Details")
                .should("be.visible");

            getField("Allowances").clear().type("250");

            cy.contains("button", "Update Salary").click();

            cy.contains("Salary record updated!", {
                timeout: 15000
            }).should("be.visible");

            findSalaryRow(data)
                .should("contain.text", "$250.00");
        });
    });

    // 9. Mark salary as paid.
    it("should successfully mark a salary record as paid", () => {
        createSalaryRecord().then((data) => {
            findSalaryRow(data)
                .contains("button", "Mark Paid")
                .click();

            cy.contains("Salary marked as PAID!", {
                timeout: 15000
            }).should("be.visible");

            findSalaryRow(data)
                .should("contain.text", "PAID")
                .and("not.contain", "Mark Paid");
        });
    });

    // 10. Delete salary record.
    it("should successfully delete a salary record", () => {
        cy.window().then((win) => {
            cy.stub(win, "confirm").returns(true);
        });

        createSalaryRecord().then((data) => {
            findSalaryRow(data)
                .contains("button", "Delete")
                .click();

            cy.contains("Salary record deleted.", {
                timeout: 15000
            }).should("be.visible");

            cy.get(
                `[data-cy="salary-row-${data.salaryId}"]`,
                { timeout: 15000 }
            ).should("not.exist");
        });
    });

    // 11. Filter by employee.
    it("should filter salary records by employee", () => {
        createSalaryRecord().then((data) => {
            cy.get(".filter-controls select")
                .eq(0)
                .select(data.employeeId);

            findSalaryRow(data).should("be.visible");
        });
    });

    // 12. Filter by month.
    it("should filter salary records by month", () => {
        createSalaryRecord().then((data) => {
            cy.get(".filter-controls select")
                .eq(2)
                .select(data.payMonth);

            findSalaryRow(data).should("be.visible");
        });
    });

    // 13. Filter by payment status.
    it("should filter salary records by payment status", () => {
        createSalaryRecord().then((data) => {
            cy.get(".filter-controls select")
                .eq(3)
                .select("PENDING");

            findSalaryRow(data).should("be.visible");
        });
    });

    // 14. Filter by year.
    it("should filter salary records by year", () => {
        createSalaryRecord().then((data) => {
            cy.get('input[placeholder="Year"]')
                .first()
                .clear()
                .type(data.payYear);

            findSalaryRow(data).should("be.visible");
        });
    });

    // 15. Display salary reports.
    it("should display salary reports", () => {
        cy.intercept("GET", "**/api/salaries/reports**")
            .as("salaryReports");

        cy.contains("button", "Salary Reports").click();

        cy.wait("@salaryReports", { timeout: 15000 })
            .its("response.statusCode")
            .should("equal", 200);

        cy.contains("button", "Export CSV Report")
            .should("be.visible");

        cy.contains("button", "Print Report")
            .should("be.visible");

        cy.get(".kpi-grid").should("be.visible");

        cy.contains("Department Payroll Breakdown")
            .should("be.visible");
    });

    // 16. Export CSV report.
    it("should successfully export a CSV salary report", () => {
        cy.intercept("GET", "**/api/salaries/reports/csv**")
            .as("salaryCsv");

        cy.contains("button", "Salary Reports").click();

        cy.contains("button", "Export CSV Report").click();

        cy.wait("@salaryCsv", { timeout: 15000 })
            .its("response.statusCode")
            .should("equal", 200);

        cy.contains("CSV report downloaded!", {
            timeout: 15000
        }).should("be.visible");
    });

});
