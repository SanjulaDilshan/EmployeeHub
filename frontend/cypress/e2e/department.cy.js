
describe("EmployeeHub Department Management", () => {

    // Generate unique department details for every CRUD test.
    const buildTestDepartment = () => {
        const uniqueId = `${Date.now()}${Math.floor(Math.random() * 1000)}`;

        return {
            name: `Cypress Department ${uniqueId}`,
            code: `CY${uniqueId.slice(-8)}`,
            managerName: "Cypress Test Manager",
            updatedName: `Updated Department ${uniqueId}`
        };
    };


    // Find a form field using its label.
    const getField = (label) => {
        return cy.contains("label", label)
            .parent(".field-group")
            .find("input, select, textarea");
    };


    // Login and navigate to Department Management before every test.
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
                "Departments",
                { timeout: 15000 }
            )
                .should("be.visible")
                .click();

            cy.get(".main-content h2", { timeout: 15000 })
                .should("be.visible")
                .and("contain.text", "Department Management");
        });
    });


    // Helper: Create a department.
    const createDepartment = (dept) => {

        cy.contains("button", "+ Create Department").click();

        getField("Department Name *")
            .type(dept.name);

        getField("Code (optional)")
            .type(dept.code);

        getField("Manager / Lead Name")
            .type(dept.managerName);

        getField("Description")
            .type("Department created during Cypress automation testing.");

        cy.contains("button", "Create Department").click();

        cy.contains("Department created successfully!", {
            timeout: 15000
        }).should("be.visible");

        cy.contains("td", dept.name, {
            timeout: 15000
        }).should("be.visible");
    };


    // =====================================================
    // TEST 1: Display Department Management page
    // =====================================================

    it("should display the Department Management page", () => {

        cy.get(".main-content h2")
            .should("be.visible")
            .and("contain.text", "Department Management");

        cy.contains("button", "+ Create Department")
            .should("be.visible");

        cy.contains("button", "Refresh")
            .should("be.visible");
    });


    // =====================================================
    // TEST 2: Verify department table headers
    // =====================================================

    
it("should display all department table headers", () => {

    const headers = [
        "Code",
        "Name",
        "Manager",
        "Description",
        "Employees",
        "Status",
        "Actions"
    ];

    headers.forEach((header) => {

        cy.get("table")
            .contains("th", header)
            .scrollIntoView()
            .should("exist")
            .and("contain.text", header);

    });

});



    // =====================================================
    // TEST 3: Open department creation form
    // =====================================================

    it("should open the department creation form", () => {

        cy.contains("button", "+ Create Department").click();

        cy.contains("Create Department")
            .should("be.visible");

        getField("Department Name *")
            .should("be.visible");

        getField("Code (optional)")
            .should("be.visible");

        getField("Manager / Lead Name")
            .should("be.visible");

        getField("Description")
            .should("be.visible");

        cy.contains("button", "Create Department")
            .should("be.visible");

        cy.contains("button", "Cancel")
            .should("be.visible");
    });


    // =====================================================
    // TEST 4: Validate required department name
    // =====================================================

    it("should validate the required department name", () => {

        cy.contains("button", "+ Create Department").click();

        cy.contains("button", "Create Department").click();

        cy.contains("Department name is required.")
            .should("be.visible");
    });


    // =====================================================
    // TEST 5: Create a department
    // =====================================================

    it("should successfully create a department", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {

            cy.contains("td", dept.code)
                .should("be.visible");

            cy.contains("td", dept.managerName)
                .should("be.visible");
        });
    });


    // =====================================================
    // TEST 6: Edit a department
    // =====================================================

    it("should successfully update a department", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "Edit").click();
        });

        getField("Department Name *")
            .should("have.value", dept.name)
            .clear()
            .type(dept.updatedName);

        cy.contains("button", "Update Department").click();

        cy.contains("Department updated successfully!", {
            timeout: 15000
        }).should("be.visible");

        cy.contains("td", dept.updatedName, {
            timeout: 15000
        }).should("be.visible");
    });


    // =====================================================
    // TEST 7: Change department status
    // =====================================================

    it("should successfully change department status to inactive", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "Edit").click();
        });

        getField("Status")
            .select("false");

        cy.contains("button", "Update Department").click();

        cy.contains("Department updated successfully!", {
            timeout: 15000
        }).should("be.visible");

        cy.contains("tr", dept.name)
            .should("contain.text", "INACTIVE");
    });


    // =====================================================
    // TEST 8: Delete a department
    // =====================================================

    it("should successfully delete a department", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        // Accept the browser confirmation dialog.
        cy.on("window:confirm", () => true);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "Delete").click();
        });

        cy.contains("Department deleted.", {
            timeout: 15000
        }).should("be.visible");

        cy.contains("td", dept.name)
            .should("not.exist");
    });


    // =====================================================
    // TEST 9: Open Assign Employees modal
    // =====================================================

    it("should open the Assign Employees modal", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "Assign").click();
        });

        cy.get(".modal-overlay")
            .should("be.visible")
            .and("contain.text", `Assign Employees to ${dept.name}`);

        cy.get(".checkbox-list")
            .should("be.visible");
    });


    // =====================================================
    // TEST 10: Display available employees
    // =====================================================

    it("should display available employees in the assignment modal", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "Assign").click();
        });

        cy.get(".modal-overlay")
            .should("be.visible");

        cy.get(".checkbox-list")
            .should("be.visible");

        cy.get(".checkbox-item")
            .should("have.length.greaterThan", 0);

        cy.get('.checkbox-item input[type="checkbox"]')
            .should("be.visible");
    });


    // =====================================================
    // TEST 11: Validate assignment without selecting employees
    // =====================================================

    it("should show an error when assigning without selecting employees", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "Assign").click();
        });

        cy.get(".modal-overlay")
            .should("be.visible");

        cy.contains("button", "Assign Selected (0)")
            .should("be.visible")
            .click();

        cy.contains("Select at least one employee to assign.")
            .should("be.visible");

        // The assignment modal should remain open.
        cy.get(".modal-overlay")
            .should("be.visible")
            .and("contain.text", `Assign Employees to ${dept.name}`);
    });


    // =====================================================
    // TEST 12: Assign an employee to a department
    // =====================================================

    it("should successfully assign an employee to a department", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "Assign").click();
        });

        cy.get('.checkbox-item input[type="checkbox"]')
            .first()
            .check();

        cy.contains("button", "Assign Selected (1)")
            .click();

        cy.contains(`Assigned 1 employee(s) to ${dept.name}`, {
            timeout: 15000
        }).should("be.visible");

        // Verify that the assignment modal closes.
        cy.get(".modal-overlay")
            .should("not.exist");
    });


    // =====================================================
    // TEST 13: Verify assigned employee in department roster
    // =====================================================

    it("should display assigned employees in the department roster", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "Assign").click();
        });

        cy.get(".checkbox-item")
            .first()
            .invoke("text")
            .then((employeeText) => {

                const employeeName = employeeText
                    .split("(")[0]
                    .trim();

                // Assign the first available employee.
                cy.get('.checkbox-item input[type="checkbox"]')
                    .first()
                    .check();

                cy.contains("button", "Assign Selected (1)")
                    .click();

                cy.contains(`Assigned 1 employee(s) to ${dept.name}`, {
                    timeout: 15000
                }).should("be.visible");

                // Open the department roster.
                cy.contains("tr", dept.name).within(() => {
                    cy.contains("button", "View Roster").click();
                });

                // Check the roster modal, not the sidebar.
                cy.get(".modal-overlay")
                    .should("be.visible")
                    .and("contain.text", dept.name);

                cy.get(".modal-overlay")
                    .contains("td", employeeName)
                    .should("be.visible");
            });
    });


    // =====================================================
    // TEST 14: Close department roster modal
    // =====================================================

    it("should close the department roster modal", () => {

        const dept = buildTestDepartment();

        createDepartment(dept);

        cy.contains("tr", dept.name).within(() => {
            cy.contains("button", "View Roster").click();
        });

        cy.get(".modal-overlay")
            .should("be.visible");

        cy.get(".modal-overlay button.modal-close")
            .should("be.visible")
            .click();

        cy.get(".modal-overlay")
            .should("not.exist");
    });

});
