
describe("EmployeeHub Registration Tests", () => {

    beforeEach(() => {
        cy.visit("http://localhost:5173");

        // Switch to registration form
        cy.contains("Request Access").click();
    });

    it("should display the registration form", () => {
        cy.get('input[placeholder="Jane Doe"]')
            .should("be.visible");

        cy.get('input[placeholder="jane.doe@company.com"]')
            .should("be.visible");

        cy.get('input[placeholder="Create a strong password"]')
            .should("be.visible");

        cy.get('input[placeholder="Re-enter password"]')
            .should("be.visible");

        cy.contains("Submit Registration Request")
            .should("be.visible");
    });

    it("should validate empty registration fields", () => {
        cy.contains("Submit Registration Request").click();

        cy.contains("All fields are required.")
            .should("be.visible");
    });

    it("should reject a short password", () => {
        cy.get('input[placeholder="Jane Doe"]')
            .type("Test Employee");

        cy.get('input[placeholder="jane.doe@company.com"]')
            .type("testemployee@example.com");

        cy.get('input[placeholder="Create a strong password"]')
            .type("12345");

        cy.get('input[placeholder="Re-enter password"]')
            .type("12345");

        cy.contains("Submit Registration Request").click();

        cy.contains("Password must be at least 8 characters.")
            .should("be.visible");
    });

    it("should reject mismatched passwords", () => {
        cy.get('input[placeholder="Jane Doe"]')
            .type("Test Employee");

        cy.get('input[placeholder="jane.doe@company.com"]')
            .type("testemployee2@example.com");

        cy.get('input[placeholder="Create a strong password"]')
            .type("Password123");

        cy.get('input[placeholder="Re-enter password"]')
            .type("Different123");

        cy.contains("Submit Registration Request").click();

        cy.contains("Passwords do not match.")
            .should("be.visible");
    });

});
