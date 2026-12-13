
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
    const period = `${String(data.payMonth).padStart(2, "0")}/${data.payYear}`;

    return cy.get(".table-wrap tbody tr", { timeout: 15000 })
        .filter((index, row) => {
            const text = row.innerText;
            return text.includes(period) &&
                text.includes(data.employeeName);
        })
        .should("have.length", 1);
};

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

    cy.contains("button", "Save Salary").click();

    cy.contains("Salary record created!", {
        timeout: 15000
    }).should("be.visible");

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

                cy.get('input[type="password"]').type(adminPassword, {
                    log: false
                });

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

    // TEST 1
    it("should display the Salary Management page", () => {
        cy.contains("Salary History").should("be.visible");
        cy.contains("Salary Reports").should("be.visible");
        cy.contains("button", "+ Record Salary").should("be.visible");
    });

    // TEST 2
    it("should open the salary record form", () => {
        openSalaryForm();

        getField("Employee *").should("be.visible");
        getField("Pay Month (1-12) *").should("be.visible");
        getField("Pay Year *").should("be.visible");
        getField("Base Salary *").should("be.visible");
        getField("Allowances").should("be.visible");
        getField("Bonus").should("be.visible");
        getField("Deductions").should("be.visible");
        getField("Payment Status").should("be.visible");
        getField("Payment Date").should("be.visible");
        getField("Notes").should("be.visible");

        cy.contains("button", "Save Salary").should("be.visible");
    });

    // TEST 3
    it("should display employees in the salary form", () => {
        openSalaryForm();

        getField("Employee *")
            .find("option")
            .its("length")
            .should("be.greaterThan", 1);
    });

    // TEST 4
    it("should validate a missing employee", () => {
        openSalaryForm();

        getField("Employee *").select("");

        cy.contains("button", "Save Salary").click();

        cy.contains(
            "Employee, month, and year are required."
        ).should("be.visible");
    });

    // TEST 5
    it("should prevent deductions from exceeding gross salary", () => {
        openSalaryForm();

        getField("Employee *").select(1);

        getField("Deductions").clear().type("999999999");

        cy.contains("button", "Save Salary").click();

        cy.contains(
            "Deductions cannot exceed gross salary."
        ).should("be.visible");
    });

    // TEST 6
    it("should calculate the net salary correctly", () => {
        openSalaryForm();

        getField("Employee *").select(1);

        getField("Base Salary").invoke("val").then((baseSalary) => {
            const base = Number(baseSalary);

            getField("Allowances").clear().type("100");
            getField("Bonus").clear().type("50");
            getField("Deductions").clear().type("25");

            const expectedNet = (base + 100 + 50 - 25)
                .toLocaleString("en-US", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2
                });

            cy.get(".net-preview")
                .should("contain.text", expectedNet);
        });
    });

    // TEST 7
    it("should successfully create a salary record", () => {
        createSalaryRecord().then((data) => {
            findSalaryRow(data)
                .should("contain.text", data.employeeName)
                .and("contain.text", "PENDING");
        });
    });

    // TEST 8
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

    // TEST 9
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

    // TEST 10
    it("should successfully delete a salary record", () => {
        createSalaryRecord().then((data) => {
            cy.on("window:confirm", (message) => {
                expect(message).to.equal(
                    "Delete this salary record?"
                );
                return true;
            });

            findSalaryRow(data)
                .contains("button", "Delete")
                .click();

            cy.contains("Salary record deleted.", {
                timeout: 15000
            }).should("be.visible");

            cy.contains(".table-wrap tbody tr", data.employeeName)
                .should("not.exist");
        });
    });

    // TEST 11
    it("should filter salary records by employee", () => {
        createSalaryRecord().then((data) => {
            cy.get(".filter-bar .filter-controls select")
                .eq(0)
                .select(data.employeeId);

            findSalaryRow(data)
                .should("contain.text", data.employeeName);
        });
    });

    // TEST 12
    it("should filter salary records by month", () => {
        createSalaryRecord().then((data) => {
            cy.get(".filter-bar .filter-controls select")
                .eq(2)
                .select(data.payMonth);

            findSalaryRow(data);
        });
    });

    // TEST 13
    it("should filter salary records by payment status", () => {
        createSalaryRecord().then((data) => {
            cy.get(".filter-bar .filter-controls select")
                .eq(3)
                .select("PENDING");

            findSalaryRow(data)
                .should("contain.text", "PENDING");
        });
    });

    // TEST 14
    it("should filter salary records by year", () => {
        createSalaryRecord().then((data) => {
            cy.get('.filter-bar .filter-controls input[placeholder="Year"]')
                .clear()
                .type(data.payYear);

            findSalaryRow(data);
        });
    });

    // TEST 15
    it("should display salary reports", () => {
        cy.intercept("GET", "**/api/salaries/reports**")
            .as("salaryReport");

        cy.contains("button", "Salary Reports").click();

        cy.wait("@salaryReport")
            .its("response.statusCode")
            .should("eq", 200);

        cy.contains("Export CSV Report").should("be.visible");
        cy.contains("Print Report").should("be.visible");

        cy.get(".kpi-grid").should("be.visible");
        cy.contains("Department Payroll Breakdown")
            .should("be.visible");
    });

    // TEST 16
    it("should successfully export a CSV salary report", () => {
        cy.intercept("GET", "**/api/salaries/reports/csv**")
            .as("csvReport");

        cy.contains("button", "Salary Reports").click();

        cy.contains("button", "Export CSV Report")
            .should("be.visible")
            .click();

        cy.wait("@csvReport")
            .its("response.statusCode")
            .should("eq", 200);

        cy.contains("CSV report downloaded!", {
            timeout: 15000
        }).should("be.visible");
    });

});
