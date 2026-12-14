# Fantasy Premier League

1. Run `database.sql` in MySQL Workbench (it drops and recreates `fantasy_pl`).
2. Set the `DB_PASSWORD` environment variable, or put your password in `application.properties`.
3. Run `mvn spring-boot:run` (or run PremierLeagueApplication in your IDE with Lombok enabled).
4. Open http://localhost:8080. Admin login: admin@fpl.com / Admin@123

Postman: POST /api/auth/login with {"email":"admin@fpl.com","password":"Admin@123"}, then send the token as a Bearer token to /api/players.

Pending (part 2): team create/view/edit/delete with business rules, About page, admin users list.
Sample prices and points are made up; some players may have changed clubs.
