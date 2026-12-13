
describe("EmployeeHub Login Tests", () => {

    beforeEach(() => {
        cy.visit("http://localhost:5173");
    });

    it("should display the EmployeeHub sign-in page", () => {
        cy.contains("Sign In").should("be.visible");

        cy.get('input[type="email"]').should("be.visible");

        cy.get('input[type="password"]').should("be.visible");

        cy.get('button[type="submit"]')
            .should("contain.text", "Sign In");
    });

    it("should reject invalid login credentials", () => {
        cy.get('input[type="email"]')
            .type("wrong@example.com");

        cy.get('input[type="password"]')
            .type("WrongPassword123");

        cy.get('button[type="submit"]').click();

        cy.get(".alert-error", { timeout: 10000 })
            .should("be.visible")
            .and("not.be.empty");
    });

    it("should display validation for empty credentials", () => {
        cy.get('button[type="submit"]').click();

        cy.contains("Email and password are required.")
            .should("be.visible");
    });

});
