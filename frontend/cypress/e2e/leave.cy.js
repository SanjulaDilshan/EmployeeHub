
const getField = (label) => {
    return cy.contains("label", label)
        .parent(".field-group")
        .find("input, select, textarea");
};

// Generate future dates to avoid conflicts with previous test records.
const buildLeaveData = () => {
    const daysAhead = Math.floor(Math.random() * 100) + 30;
    const start = new Date();
    start.setDate(start.getDate() + daysAhead);

    const end = new Date(start);
    end.setDate(end.getDate() + 1);

    return {
        startDate: start.toISOString().slice(0, 10),
        endDate: end.toISOString().slice(0, 10),
        reason: `Cypress leave test ${Date.now()}`
    };
};

const openLeaveForm = () => {
    cy.contains("button", "+ Submit Leave Request")
        .should("be.visible")
        .click();

    cy.contains("h3", "Submit Leave Request")
        .should("be.visible");

    cy.get("form.form-grid").should("be.visible");
};

const createLeaveRequest = (leaveType = "UNPAID") => {
    const data = buildLeaveData();

    openLeaveForm();

    // Admin must select an employee for the leave request.
    getField("Employee (leave blank for yourself)")
        .should("be.visible")
        .find("option")
        .its("length")
        .should("be.greaterThan", 1);

    getField("Employee (leave blank for yourself)").select(1);

    getField("Employee (leave blank for yourself)")
        .find("option:selected")
        .invoke("text")
        .then((employeeText) => {
            data.employeeName = employeeText.split("(")[0].trim();

            getField("Leave Type *").select(leaveType);
            getField("Start Date *").clear().type(data.startDate);
            getField("End Date").clear().type(data.endDate);
            getField("Reason *").type(data.reason);

            cy.contains("button", "Submit Request").click();

            cy.contains("Leave request submitted!", {
                timeout: 15000
            }).should("be.visible");
        });

    return cy.wrap(data);
};

const findLeaveRow = (reason) => {
    return cy.contains("tr", reason, { timeout: 15000 })
        .should("be.visible");
};

describe("EmployeeHub Leave Management", () => {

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

        cy.contains(".sidebar-nav .nav-item", "Leaves")
            .should("be.visible")
            .click();

        cy.get(".main-content h2")
            .should("contain.text", "Leave Management");
    });

    // TEST 1
    it("should display the Leave Management page", () => {
        cy.get(".main-content h2")
            .should("contain.text", "Leave Management");

        cy.contains("Remaining Leave Balances").should("be.visible");
        cy.contains("Leave History").should("be.visible");

        cy.contains("button", "+ Submit Leave Request")
            .should("be.visible");

        cy.contains("button", "Refresh")
            .should("be.visible");
    });

    // TEST 2
    it("should display leave balance information", () => {
        cy.contains("Remaining Leave Balances").should("be.visible");

        cy.get(".panel")
            .first()
            .should("be.visible");
    });

    // TEST 3
    it("should open the submit leave request form", () => {
        openLeaveForm();

        getField("Employee (leave blank for yourself)")
            .should("be.visible");

        getField("Leave Type *").should("be.visible");
        getField("Start Date *").should("be.visible");
        getField("End Date").should("be.visible");
        getField("Reason *").should("be.visible");

        cy.contains("button", "Submit Request").should("be.visible");
        cy.contains("button", "Cancel").should("be.visible");
    });

    // TEST 4
    it("should display active employees in the leave form", () => {
        openLeaveForm();

        getField("Employee (leave blank for yourself)")
            .find("option")
            .its("length")
            .should("be.greaterThan", 1);
    });

    // TEST 5
    it("should display all leave types", () => {
        openLeaveForm();

        getField("Leave Type *")
            .find("option")
            .should("have.length", 4);

        getField("Leave Type *")
            .should("contain", "ANNUAL")
            .and("contain", "SICK")
            .and("contain", "CASUAL")
            .and("contain", "UNPAID");
    });

    // TEST 6
    it("should validate an empty leave reason", () => {
        openLeaveForm();

        getField("Employee (leave blank for yourself)").select(1);
        getField("Reason *").clear();

        cy.contains("button", "Submit Request").click();

        cy.contains(
            "Please provide start date, end date, and reason."
        ).should("be.visible");
    });

    // TEST 7
    it("should validate an end date before the start date", () => {
        openLeaveForm();

        const start = "2027-06-20";
        const end = "2027-06-18";

        getField("Employee (leave blank for yourself)").select(1);
        getField("Start Date *").clear().type(start);
        getField("End Date").clear().type(end);
        getField("Reason *").type("Cypress invalid date test");

        cy.contains("button", "Submit Request").click();

        cy.contains(
            "End date must be on or after start date."
        ).should("be.visible");
    });

    // TEST 8
    it("should calculate the number of leave days", () => {
        openLeaveForm();

        getField("Start Date *").clear().type("2027-07-10");
        getField("End Date").clear().type("2027-07-12");

        cy.contains("label", "End Date")
            .should("contain.text", "3 day(s)");
    });

    // TEST 9
    it("should successfully submit a leave request", () => {
        createLeaveRequest("UNPAID").then((data) => {
            findLeaveRow(data.reason)
                .should("contain.text", data.employeeName)
                .and("contain.text", "UNPAID")
                .and("contain.text", data.startDate)
                .and("contain.text", "PENDING");
        });
    });

    // TEST 10
    it("should successfully approve a pending leave request", () => {
        createLeaveRequest("UNPAID").then((data) => {
            findLeaveRow(data.reason)
                .contains("button", "Approve")
                .click();

            cy.get(".modal-overlay")
                .should("be.visible")
                .and("contain.text", "Approve Leave Request");

            cy.get(".modal-overlay")
                .find("textarea")
                .type("Approved by Cypress automated test");

            cy.get(".modal-overlay")
                .contains("button", "Confirm Approval")
                .click();

            cy.contains("Leave request approved!", {
                timeout: 15000
            }).should("be.visible");

            findLeaveRow(data.reason)
                .should("contain.text", "APPROVED")
                .and("contain.text", "Approved by Cypress automated test");
        });
    });

    // TEST 11
    it("should successfully reject a pending leave request", () => {
        createLeaveRequest("UNPAID").then((data) => {
            findLeaveRow(data.reason)
                .contains("button", "Reject")
                .click();

            cy.get(".modal-overlay")
                .should("be.visible")
                .and("contain.text", "Reject Leave Request");

            cy.get(".modal-overlay")
                .find("textarea")
                .type("Rejected by Cypress automated test");

            cy.get(".modal-overlay")
                .contains("button", "Confirm Rejection")
                .click();

            cy.contains("Leave request rejected.", {
                timeout: 15000
            }).should("be.visible");

            findLeaveRow(data.reason)
                .should("contain.text", "REJECTED")
                .and("contain.text", "Rejected by Cypress automated test");
        });
    });

    // TEST 12
    it("should successfully cancel a pending leave request", () => {
        createLeaveRequest("UNPAID").then((data) => {
            cy.on("window:confirm", (message) => {
                expect(message).to.equal(
                    "Cancel this pending leave request?"
                );
                return true;
            });

            findLeaveRow(data.reason)
                .contains("button", "Cancel")
                .click();

            cy.contains("Leave request cancelled!", {
                timeout: 15000
            }).should("not.exist");

            cy.contains("Leave request cancelled.", {
                timeout: 15000
            }).should("be.visible");

            findLeaveRow(data.reason)
                .should("contain.text", "CANCELLED");
        });
    });


    // TEST 13
    it("should filter leave requests by status", () => {
        createLeaveRequest("UNPAID").then((data) => {
            cy.get(".filter-bar .filter-controls select")
                .eq(1)
                .select("PENDING");

            findLeaveRow(data.reason)
                .should("contain.text", "PENDING");
        });
    });

    // TEST 14
        it("should filter leave requests by leave type", () => {
            createLeaveRequest("UNPAID").then((data) => {
                cy.get(".filter-bar .filter-controls select")
                    .eq(2)
                    .select("UNPAID");

                findLeaveRow(data.reason)
                    .should("contain.text", "UNPAID");
            });
        });

    // TEST 15
    it("should filter leave requests by employee", () => {
        createLeaveRequest("UNPAID").then((data) => {
            cy.get(".filter-bar .filter-controls select")
                .eq(0)
                .select(1);

            findLeaveRow(data.reason)
                .should("contain.text", data.employeeName);
        });
    });

    // TEST 16
    it("should refresh leave records successfully", () => {
        cy.intercept("GET", "**/api/leaves").as("getLeaves");

        cy.contains("button", "Refresh").click();

        cy.wait("@getLeaves")
            .its("response.statusCode")
            .should("eq", 200);

        cy.get(".main-content h2")
            .should("contain.text", "Leave Management");
    });

});
