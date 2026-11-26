# Basic user accounts for CS4013

Passwords are stored **in plain text** in `data/accounts.csv`.

## Files

- `model/UserRole.java` — account roles
- `model/UserAccount.java` — an account (username, password, role and optional student ID)
- `repository/UserAccountCsvRepository.java` — read/write `data/accounts.csv`
- `service/AuthenticationService.java` — login, add accounts and change passwords
- `cli/ConsoleApp.java` — login and role menus
- `Main.java` — constructs the classes and starts the app

