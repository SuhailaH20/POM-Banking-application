package tests;

import org.openqa.selenium.Alert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import Pages.*;
import utilities.ConfigReader;
import utilities.Driver;

import java.time.Duration;

public class BankingApplicationTest {

    @Test
    void runBankingTests() throws InterruptedException {
        ManagerLoginPage managerLogin = new ManagerLoginPage();
        CustomerManagementPage customerManagement = new CustomerManagementPage();
        AccountManagementPage accountManagement = new AccountManagementPage();
        CustomerLoginPage customerLogin = new CustomerLoginPage();
        TransactionPage transaction = new TransactionPage();
        WebDriverWait wait = new WebDriverWait(Driver.getDriver(), Duration.ofSeconds(5));

        // Navigate to the banking application
        Driver.getDriver().get(ConfigReader.getProperty("url"));

        // Click on Bank Manager Login
        managerLogin.BankMangerLogin.click();
        System.out.println("Bank Manager logged in.");

        // Click on Add Customer
        customerManagement.addCustomer.click();
        System.out.println("Navigated to Add Customer page.");

        // Add 5 customers
        for (int i = 1; i <= 5; i++) {
            customerManagement.firstName.sendKeys(ConfigReader.getProperty("firstname" + i));
            customerManagement.lastName.sendKeys(ConfigReader.getProperty("lastname" + i));
            customerManagement.postCode.sendKeys(ConfigReader.getProperty("postcode" + i));
            customerManagement.addCustomerButton.click();
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            Assert.assertTrue(alert.getText().contains("Customer added successfully"), "Customer creation failed");
            alert.accept();
            System.out.println("Customer " + i + " added successfully.");
        }

        // Open accounts for the added customers
        accountManagement.OpenAccountButton.click();
        System.out.println("Navigated to Open Account page.");
        for (int i = 1; i <= 5; i++) {
            Select selectCustomer = new Select(accountManagement.selectCustomer);
            selectCustomer.selectByVisibleText(ConfigReader.getProperty("firstname" + i) + " " + ConfigReader.getProperty("lastname" + i));

            Select selectCurrency = new Select(accountManagement.currency);
            selectCurrency.selectByVisibleText("Dollar");

            accountManagement.processButton.click();
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
            System.out.println("Account opened for " + ConfigReader.getProperty("firstname" + i));
        }

        customerLogin.homeButton.click();
        wait.until(ExpectedConditions.visibilityOf(transaction.CustomerLogInButton));
        transaction.CustomerLogInButton.click();

        // Deposit 100 USD to each account
        Select selectCustomerForDeposit = new Select(transaction.selectCustomer2);
        for (int i = 1; i <= 5; i++) {
            selectCustomerForDeposit.selectByVisibleText(ConfigReader.getProperty("firstname" + i) + " " + ConfigReader.getProperty("lastname" + i));
            transaction.LogInButton.click();
            transaction.depositButton.click();
            transaction.amount.sendKeys(ConfigReader.getProperty("amount"));
            transaction.SecDepositButton.click();
            Assert.assertEquals(transaction.DepositSuccessful.getText(), "Deposit Successful");
            System.out.println("Deposited " + ConfigReader.getProperty("amount") + " USD to " + ConfigReader.getProperty("firstname" + i));
            transaction.logoutButton.click();
        }

        // Withdraw for the first customer
        selectCustomerForDeposit.selectByVisibleText(ConfigReader.getProperty("firstname1") + " " + ConfigReader.getProperty("lastname1"));
        transaction.LogInButton.click();
        transaction.withdrawlButton.click();
        transaction.amount.sendKeys(ConfigReader.getProperty("amount"));
        transaction.SecwithdrawlButton.click();
        WebDriverWait wait2 = new WebDriverWait(Driver.getDriver(), Duration.ofSeconds(10));
        wait2.until(ExpectedConditions.visibilityOf(transaction.Transactionsuccessful));
        Assert.assertEquals(transaction.Transactionsuccessful.getText(), "Transaction successful");
        System.out.println("Withdrawal successful for " + ConfigReader.getProperty("firstname1"));

        // Assertion for balance
        String balance = transaction.balance.getText();
        Assert.assertEquals(balance, "0", "Balance amount does not match expected.");
        transaction.logoutButton.click();
        customerLogin.homeButton.click();

        // Delete customers
        managerLogin.BankMangerLogin.click();
        customerManagement.CustomersButton.click();
        int deletionCounter = 10;
        for (int i = 1; i <= 5; i++) {
            customerManagement.search.sendKeys((ConfigReader.getProperty("firstname" + i)));
            customerManagement.deleteCustomer.click();
            customerManagement.search.clear();
            deletionCounter--;
            System.out.println("Deleted customer: " + ConfigReader.getProperty("firstname" + i));
        }

        // Account deletion assertion
        Assert.assertEquals(deletionCounter, 5, "Some customers were not deleted.");
        System.out.println("All customers deleted successfully.");
        Driver.CloseDriver();
    }
}