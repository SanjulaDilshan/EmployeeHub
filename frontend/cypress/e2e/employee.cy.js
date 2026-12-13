
describe("EmployeeHub Employee Management Tests", () => {

    const uniqueId = Date.now();

    const testEmployee = {
        firstName: "Cypress",
        lastName: `QA${uniqueId}`,
        fullName: `Cypress QA${uniqueId}`,
        email: `cypress.employee.${uniqueId}@example.com`
    };


    // Locate form fields using their labels.
    const getField = (label) => {
        return cy.contains("label", label)
            .parent(".field-group")
            .find("input, select");
    };


    // Search for the test employee.
    const searchForEmployee = () => {

        cy.get('input[placeholder*="Search"]')
            .should("be.visible")
            .clear()
            .type(testEmployee.email);

        cy.contains("tr", testEmployee.email, {
            timeout: 15000
        }).should("be.visible");

    };


    // Fill Department field.
    const fillDepartment = () => {

        getField("Department").then(($field) => {

            if ($field.is("select")) {

                const departmentValue = $field.find("option").eq(1).val();

                expect(departmentValue, "Department option").to.exist;

                cy.wrap($field).select(departmentValue);

            } else {

                cy.wrap($field).type("IT");

            }

        });

    };


    // Login and navigate to Employee Management.
    beforeEach(() => {

        cy.visit("http://localhost:5173");

        cy.env(["adminEmail", "adminPassword"]).then((env) => {

            expect(env.adminEmail)
                .to.be.a("string")
                .and.not.be.empty;

            expect(env.adminPassword)
                .to.be.a("string")
                .and.not.be.empty;

            cy.get('input[type="email"]')
                .type(env.adminEmail);

            cy.get('input[type="password"]')
                .type(env.adminPassword, {
                    log: false
                });

            cy.get('button[type="submit"]').click();

            cy.get(".sidebar-nav", {
                timeout: 15000
            }).should("be.visible");

            cy.contains(
                ".sidebar-nav .nav-item",
                "Employees",
                { timeout: 15000 }
            )
                .should("be.visible")
                .click();

            cy.get(".main-content h2", {
                timeout: 15000
            })
                .should("be.visible")
                .and("contain.text", "Employee Management");

        });

    });


    // TEST 1: Display Employee Management page.
    it("should display the Employee Management page", () => {

        cy.contains("h2", "Employee Management")
            .should("be.visible");

        cy.contains("button", "Add Employee")
            .should("be.visible");

    });


    // TEST 2: Display employee table columns.
    it("should display all employee table columns", () => {

        const columns = [
            "Code",
            "Name",
            "Email",
            "Department",
            "Position",
            "Status",
            "Salary",
            "Actions"
        ];

        columns.forEach((column) => {

            cy.contains("th", column)
                .should("be.visible");

        });

    });


    // TEST 3: Open Add Employee form.
    it("should open the Add Employee form", () => {

        cy.contains("button", "+ Add Employee").click();

        cy.contains("h3", "Add New Employee")
            .should("be.visible");

        getField("First Name").should("be.visible");
        getField("Last Name").should("be.visible");
        getField("Email").should("be.visible");
        getField("Position").should("be.visible");
        getField("Base Salary").should("be.visible");

    });


    // TEST 4: Validate empty required fields.
    it("should display validation errors for empty required fields", () => {

        cy.contains("button", "+ Add Employee").click();

        cy.contains("button", "Save Employee").click();

        cy.get(".field-error")
            .should("have.length.greaterThan", 0);

        cy.contains(".field-error", "First name is required")
            .should("be.visible");

        cy.contains(".field-error", "Last name is required")
            .should("be.visible");

        cy.contains(".field-error", "Email is required")
            .should("be.visible");

        cy.contains(".field-error", "Position is required")
            .should("be.visible");

    });


    // TEST 5: Validate invalid email.
    it("should reject an invalid email address", () => {

        cy.contains("button", "+ Add Employee").click();

        cy.get("form.form-grid")
            .invoke("attr", "novalidate", "novalidate");

        getField("First Name").type("Test");
        getField("Last Name").type("Employee");
        getField("Email").type("invalid-email");

        fillDepartment();

        getField("Position").type("Software Engineer");
        getField("Base Salary").type("50000");

        cy.contains("button", "Save Employee").click();

        cy.contains(
            ".field-error",
            "Enter a valid email address",
            { timeout: 10000 }
        ).should("be.visible");

    });


    // TEST 6: Validate zero salary.
    it("should reject a zero salary", () => {

        cy.contains("button", "+ Add Employee").click();

        cy.get("form.form-grid")
            .invoke("attr", "novalidate", "novalidate");

        getField("First Name").type("Test");
        getField("Last Name").type("Salary");

        getField("Email")
            .type(`salary.test.${uniqueId}@example.com`);

        fillDepartment();

        getField("Position").type("Tester");

        getField("Base Salary")
            .clear()
            .type("0");

        cy.contains("button", "Save Employee").click();

        cy.contains(
            ".field-error",
            "Salary must be greater than zero"
        ).should("be.visible");

    });


    // TEST 7: Add a new employee.
    it("should successfully add a new employee", () => {

        cy.contains("button", "+ Add Employee").click();

        getField("First Name")
            .type(testEmployee.firstName);

        getField("Last Name")
            .type(testEmployee.lastName);

        getField("Email")
            .type(testEmployee.email);

        fillDepartment();

        getField("Position")
            .type("QA Engineer");

        getField("Base Salary")
            .type("50000");

        cy.contains("button", "Save Employee").click();

        cy.contains("Employee added successfully!", {
            timeout: 15000
        }).should("be.visible");

        // Search because pagination may hide the newly added row.
        searchForEmployee();

    });


    // TEST 8: Search employee.
    it("should search for an employee", () => {

        searchForEmployee();

    });


    // TEST 9: View employee profile.
    it("should open an employee profile", () => {

        searchForEmployee();

        cy.contains("tr", testEmployee.email)
            .contains("button", "Profile")
            .scrollIntoView()
            .click();

        cy.contains("Employee Profile")
            .should("be.visible");

        cy.contains("button", "Close").click();

    });


    // TEST 10: Edit employee.
    it("should edit an employee", () => {

        searchForEmployee();

        cy.contains("tr", testEmployee.email)
            .contains("button", "Edit")
            .scrollIntoView()
            .click();

        cy.contains("h3", "Edit Employee")
            .should("be.visible");

        getField("Position")
            .clear()
            .type("Senior QA Engineer");

        // Use the form's actual submit button.
        cy.get("form.form-grid")
            .find('button[type="submit"]')
            .should("be.visible")
            .click();

        cy.contains("Employee updated successfully!", {
            timeout: 15000
        }).should("be.visible");

        searchForEmployee();

        cy.contains("tr", testEmployee.email)
            .should("contain.text", "Senior QA Engineer");

    });


    // TEST 11: Deactivate and reactivate employee.
    it("should deactivate and reactivate an employee", () => {

        cy.on("window:confirm", () => true);

        searchForEmployee();

        // Deactivate.
        cy.contains("tr", testEmployee.email)
            .contains("button", "Deactivate")
            .scrollIntoView()
            .click();

        cy.contains("deactivated.", {
            timeout: 15000
        }).should("be.visible");

        searchForEmployee();

        // Reactivate.
        cy.contains("tr", testEmployee.email)
            .contains("button", "Activate")
            .scrollIntoView()
            .click();

        cy.contains("activated.", {
            timeout: 15000
        }).should("be.visible");

    });


    // TEST 12: Delete employee.
    it("should delete an employee", () => {

        cy.on("window:confirm", () => true);

        searchForEmployee();

        cy.contains("tr", testEmployee.email)
            .contains("button", "Delete")
            .scrollIntoView()
            .click();

        cy.contains("Employee deleted.", {
            timeout: 15000
        }).should("be.visible");

        cy.contains("tr", testEmployee.email)
            .should("not.exist");

    });

});
