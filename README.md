# Pothsobuj
Needs JDK 17+ and Maven (IntelliJ IDEA includes Maven).

Run: `mvn spring-boot:run`, then open http://localhost:8081
MySQL: `DB_PASSWORD=yourpass mvn spring-boot:run -Dspring-boot.run.profiles=mysql`
Home page: / . REST API (login required): /api/routes?from=Dhaka&to=Tangail&distance=100 and /api/hazards.
Roles: traveler, driver (admin must verify), admin. Jam Assist at /jam is a simulation, not live traffic.
Demo admin: admin / admin123 (change before deploying).

Route options, crowd levels, fuel price and emission factors are sample estimates, not live data.
Map: Leaflet + OpenStreetMap, road distance from the OSRM demo server (needs internet).
Not yet built: live traffic and weather.
Open ui-preview.html in a browser to see the design.
