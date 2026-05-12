# 🧪 Selenium Hybrid Test Automation Framework

![Java](https://img.shields.io/badge/Java-11+-orange?logo=java)
![Selenium](https://img.shields.io/badge/Selenium-4.18-green?logo=selenium)
![TestNG](https://img.shields.io/badge/TestNG-7.9-blue)
![Maven](https://img.shields.io/badge/Maven-3.8+-red?logo=apache-maven)
![ExtentReports](https://img.shields.io/badge/Reports-ExtentReports_5-purple)

A production-ready **Hybrid Test Automation Framework** built with Java + Selenium WebDriver.  
Combines **Page Object Model (POM)**, **Data-Driven**, and **Keyword-Driven** approaches for maximum reusability and maintainability.

---

## 📐 Framework Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                     testng.xml (Test Runner)                  │
│          Controls: which tests, browser, env, parallel        │
└───────────────────────────┬──────────────────────────────────┘
                            │
              ┌─────────────▼─────────────┐
              │       BaseTest.java        │
              │  setUp() → tearDown()      │
              │  DriverFactory (ThreadLocal)│
              └─────────────┬─────────────┘
                            │
          ┌─────────────────┼─────────────────┐
          │                 │                 │
   ┌──────▼──────┐  ┌───────▼───────┐  ┌─────▼──────┐
   │  Test Class  │  │  Page Objects  │  │  Utilities  │
   │ LoginTest    │  │  LoginPage     │  │ WaitHelper  │
   │ ProductTest  │  │  InventoryPage │  │ ExcelReader │
   └──────┬──────┘  └───────┬───────┘  │ ConfigReader│
          │                 │           │ ScreenshotU │
          │          ┌──────▼──────┐    │ JSHelper    │
          │          │  BasePage   │    └────────────┘
          │          │ (actions)   │
          │          └─────────────┘
          │
   ┌──────▼──────────────────────────────────┐
   │           TestListener (ITestListener)   │
   │  onStart → onPass → onFail → onFinish   │
   └──────┬──────────────────────────────────┘
          │
   ┌──────▼──────────────────────────────────┐
   │         ExtentReportManager              │
   │   reports/TestReport_<timestamp>.html    │
   └─────────────────────────────────────────┘
```

---

## 📁 Project Structure

```
selenium-hybrid-framework/
│
├── src/
│   ├── main/java/com/framework/
│   │   ├── base/
│   │   │   ├── DriverFactory.java      ← ThreadLocal WebDriver
│   │   │   ├── BaseTest.java           ← @BeforeMethod / @AfterMethod
│   │   │   └── BasePage.java           ← Reusable Selenium actions
│   │   │
│   │   ├── pages/
│   │   │   ├── LoginPage.java          ← Login screen (POM)
│   │   │   └── InventoryPage.java      ← Products screen (POM)
│   │   │
│   │   ├── utils/
│   │   │   ├── ConfigReader.java       ← Reads config.properties
│   │   │   ├── ExcelReader.java        ← Apache POI Excel reader
│   │   │   ├── WaitHelper.java         ← Explicit waits
│   │   │   ├── ScreenshotUtil.java     ← Failure screenshots
│   │   │   ├── JavaScriptHelper.java   ← JS Executor wrapper
│   │   │   └── ExtentReportManager.java← Report generation
│   │   │
│   │   └── listeners/
│   │       ├── TestListener.java       ← ITestListener (report hooks)
│   │       └── RetryAnalyzer.java      ← IRetryAnalyzer (flaky retry)
│   │
│   └── test/
│       ├── java/com/framework/tests/
│       │   ├── LoginTest.java          ← Login test scenarios
│       │   └── ProductTest.java        ← Inventory test scenarios
│       │
│       └── resources/
│           ├── testng.xml              ← Suite configuration
│           ├── log4j2.xml              ← Logging configuration
│           └── config/
│               └── config.properties   ← URLs, browser, credentials
│
├── testdata/
│   ├── LoginData.xlsx                  ← Excel test data (create manually)
│   └── README.txt                      ← Excel column guide
│
├── reports/                            ← Generated HTML reports (git-ignored)
├── screenshots/                        ← Failure screenshots  (git-ignored)
├── logs/                               ← Log4j log files      (git-ignored)
│
├── pom.xml                             ← Maven dependencies
├── .gitignore
└── README.md
```

---

## 🛠️ Technology Stack

| Technology        | Version  | Purpose                              |
|-------------------|----------|--------------------------------------|
| Java              | 11+      | Programming language                 |
| Selenium WebDriver| 4.18.1   | Browser automation                   |
| TestNG            | 7.9.0    | Test runner & assertions             |
| Maven             | 3.8+     | Build tool & dependency management   |
| WebDriverManager  | 5.7.0    | Auto driver binary management        |
| Extent Reports    | 5.1.1    | HTML test reporting                  |
| Log4j2            | 2.22.1   | Logging framework                    |
| Apache POI        | 5.2.5    | Excel file reader (test data)        |
| Jackson           | 2.16.1   | JSON data reader                     |
| Commons IO        | 2.15.1   | File utilities (screenshots)         |

---

## ⚡ Quick Start

### 1. Prerequisites

- Java JDK 11+ installed
- Maven 3.8+ installed
- Chrome / Firefox / Edge browser installed
- Git installed

### 2. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/selenium-hybrid-framework.git
cd selenium-hybrid-framework
```

### 3. Install Dependencies

```bash
mvn clean install -DskipTests
```

### 4. Create Test Data (Excel)

Create `testdata/LoginData.xlsx` with:
- Sheet name: `Login`
- Columns: `username` | `password` | `expectedResult`

See `testdata/README.txt` for sample data.

### 5. Run Tests

```bash
# Run full suite (default: chrome, qa env)
mvn test

# Run with specific browser
mvn test -Dbrowser=firefox

# Run with specific environment
mvn test -Denv=staging

# Run specific test class
mvn test -Dtest=LoginTest

# Run smoke tests only
mvn test -Dgroups=smoke

# Run headless Chrome (for CI)
# Uncomment headless line in DriverFactory.java, then:
mvn test
```

---

## 🔧 Configuration

Edit `src/test/resources/config/config.properties`:

```properties
# Application URLs
qa.url=https://www.saucedemo.com
staging.url=https://staging.example.com

# Browser: chrome | firefox | edge
browser=chrome

# Timeouts (seconds)
implicit.wait=10
explicit.wait=20
page.load.timeout=30

# Test credentials
valid.username=standard_user
valid.password=secret_sauce
```

---

## 🔄 Framework Components Deep Dive

### 1. DriverFactory (ThreadLocal WebDriver)

```java
// ThreadLocal ensures parallel tests each get their own driver
private static ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

// Initialize
DriverFactory.initDriver("chrome");

// Get driver in any class
DriverFactory.getDriver();

// Quit + cleanup (prevents memory leaks)
DriverFactory.quitDriver();
```

**Why ThreadLocal?**  
In parallel execution, multiple threads run simultaneously. Without ThreadLocal, all threads would share one WebDriver and overwrite each other's browser sessions.

---

### 2. Page Object Model (LoginPage example)

```java
// Locators — private, annotated with @FindBy
@FindBy(id = "user-name") private WebElement usernameField;

// Actions — public methods that return page objects
public InventoryPage login(String user, String pass) {
    type(usernameField, user);
    type(passwordField, pass);
    click(loginButton);
    return new InventoryPage(driver); // returns NEXT page
}
```

**Rule:** Methods that navigate return the destination page object.

---

### 3. Data-Driven Testing (@DataProvider + Excel)

```java
@DataProvider(name = "loginDataProvider")
public Object[][] loginData() {
    return ExcelReader.getData("LoginData.xlsx", "Login");
}

@Test(dataProvider = "loginDataProvider")
public void loginTest(String user, String pass, String expected) {
    // runs once per row in Excel
}
```

---

### 4. TestListener (Report + Screenshot automation)

```java
// Automatically fires on every test — no code changes needed in tests
public void onTestFailure(ITestResult result) {
    String screenshotPath = ScreenshotUtil.capture(result.getName());
    ExtentReportManager.getTest().addScreenCaptureFromPath(screenshotPath);
}
```

---

### 5. Explicit Waits (WaitHelper)

```java
// Always prefer explicit over implicit waits
waitHelper.waitForClickable(element);
waitHelper.waitForVisible(By.id("username"));
waitHelper.waitForURLContains("inventory");
```

---

## 📊 Test Reports

After execution, find the HTML report at:

```
reports/TestReport_yyyy-MM-dd_HH-mm-ss.html
```

Open in any browser. The report includes:
- ✅ Pass / ❌ Fail / ⚠️ Skip counts
- Execution timeline
- System info (OS, Java, Browser)
- Failure screenshots (attached inline)
- Step-by-step test logs

---

## 🖥️ Cross-Browser Testing

Configure in `testng.xml`:

```xml
<!-- Run same tests on Chrome AND Firefox simultaneously -->
<suite name="CrossBrowser" parallel="tests" thread-count="2">

    <test name="Chrome">
        <parameter name="browser" value="chrome"/>
        <classes><class name="com.framework.tests.LoginTest"/></classes>
    </test>

    <test name="Firefox">
        <parameter name="browser" value="firefox"/>
        <classes><class name="com.framework.tests.LoginTest"/></classes>
    </test>

</suite>
```

---

## 🔁 Retry Failed Tests

Apply `RetryAnalyzer` to flaky tests:

```java
@Test(retryAnalyzer = RetryAnalyzer.class)
public void flakyTest() { ... }
```

Default: 2 retries. Change `MAX_RETRY` in `RetryAnalyzer.java`.

---

## 🔬 Test Groups

| Group       | Tests Included                        | Run Command               |
|-------------|---------------------------------------|---------------------------|
| `smoke`     | TC001, TC002 (critical path only)     | `-Dgroups=smoke`          |
| `regression`| All tests                             | `-Dgroups=regression`     |

---

## 🚀 CI/CD Integration (GitHub Actions)

Create `.github/workflows/test.yml`:

```yaml
name: Selenium Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '11'
          distribution: 'temurin'
      - name: Run Tests (Headless)
        run: mvn test -Dbrowser=chrome -Denv=qa
      - name: Upload Report
        uses: actions/upload-artifact@v3
        if: always()
        with:
          name: test-report
          path: reports/
```

---

## 📝 Interview Key Points

| Question | Answer |
|---|---|
| Why Hybrid Framework? | Combines POM (maintainability) + Data-Driven (scalability) + TestNG (flexibility) |
| Why ThreadLocal? | Thread-safe WebDriver for parallel test execution |
| Why Explicit Waits? | Condition-specific, prevents flakiness vs implicit waits |
| How are screenshots automated? | ITestListener.onTestFailure() — no test code changes needed |
| What is @DataProvider? | TestNG annotation to feed data row-by-row to a test method |
| What is PageFactory? | Selenium class that initializes @FindBy annotated elements lazily |
| What is ITestListener? | TestNG interface to hook into test lifecycle (Observer pattern) |
| What is RetryAnalyzer? | IRetryAnalyzer interface to auto-retry failed/flaky tests |
| Why ConfigReader? | Centralizes config — change URL/browser in one file, not in code |
| How to run cross-browser? | testng.xml `<parameter name="browser">` + DriverFactory switch-case |

---

## 📦 Maven Commands Reference

```bash
mvn clean test                          # Clean + run all tests
mvn test -Dtest=LoginTest               # Run single class
mvn test -Dtest=LoginTest#tc001*        # Run single method
mvn test -Dgroups=smoke                 # Run by group
mvn test -Dbrowser=firefox -Denv=qa    # Parameterized run
mvn surefire-report:report              # Generate Surefire HTML report
mvn dependency:tree                     # View dependency tree
```

---

## 🤝 Contributing

1. Fork the repo
2. Create feature branch: `git checkout -b feature/add-cart-tests`
3. Commit changes: `git commit -m "Add CartPage and CartTest"`
4. Push: `git push origin feature/add-cart-tests`
5. Open a Pull Request

---

## 📄 License

MIT License — free to use, modify, and distribute.

---

> **Demo Application Used:** [SauceDemo](https://www.saucedemo.com) — a publicly available Selenium practice site.  
> Credentials: `standard_user` / `secret_sauce`
