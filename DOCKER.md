# MarketSim local Docker setup

Place these files beside pom.xml at the root of econ-market-sim. The build assumes src/main and src/ui with package-lock.json, the Tailwind CLI, style.css, fonts and index.html. It builds the UI and an executable Spring Boot 4.1.1 jar separately. Tests are skipped for image packaging. Run your usual test suite separately.

Keep DB_USERNAME, DB_PASSWORD and EIA_API_KEY in your existing untracked .env beside compose.yaml, one NAME=value per line. Use a dedicated local database password. Ensure .env is in .gitignore. You can also point Compose at a parent file by passing --env-file ../.env after docker compose.

Start Docker Desktop and run from the project root.

    docker compose config --quiet
    docker compose up --build -d
    docker compose logs -f backend

Once Spring Boot starts, press Ctrl+C to leave the log view. Open http://localhost:8081 and test the API through Nginx.

    curl -i 'http://localhost:8081/api/simulation/equilibrium?demandIntercept=85&supplyIntercept=25&good=NaturalGas&price=30'
    curl -i 'http://localhost:8081/api/simulation/historical/natural-gas?period=2026-09'

Expect equilibrium near price 20 and quantity 45. The history lookup requires both observations for September 2026. The Docker database starts empty. Run your normal EIA import against this instance if the application does not already import on startup. A history 404 can mean missing data. Hibernate creates the schema only.

The frontend image converts http://localhost:8080/api/ prefixes to /api/ during build. The published address is localhost:8081 for both the UI and API. The backend and database stay on the private Compose network. Your local PostgreSQL and IntelliJ settings are unchanged.

    docker compose down

The named volume retains data between runs. Initial database credentials are applied on first creation only. Rebuild after source changes.
