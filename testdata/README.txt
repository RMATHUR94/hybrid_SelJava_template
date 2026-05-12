TESTDATA FOLDER
===============

Place your Excel test data files here.

LoginData.xlsx — Required for TC004 (data-driven login test)
-------------------------------------------------------------
Sheet name : Login
Columns    : username | password | expectedResult

Example rows:
| username          | password      | expectedResult |
|-------------------|---------------|----------------|
| standard_user     | secret_sauce  | pass           |
| locked_out_user   | secret_sauce  | fail           |
| problem_user      | secret_sauce  | pass           |
| invalid_user      | wrongpassword | fail           |
|                   |               | fail           |

Note: expectedResult must be exactly "pass" or "fail" (case-insensitive).
