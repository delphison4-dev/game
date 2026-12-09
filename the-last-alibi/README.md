# THE LAST ALIBI

A Java 17 + Spring Boot multiplayer mystery party game starter. The application serves its own HTML/CSS/JavaScript frontend and uses WebSockets for live room chat and room-state updates.

## Requirements
- Java 17+
- Maven 3.9+
- Internet connection for Google Identity Services and Google Fonts (optional; guest mode works without Google sign-in).

## Run locally
1. Open a terminal in this folder.
2. Run `mvn spring-boot:run`.
3. Visit http://localhost:8080 in two or more browser windows.
4. Create a room in one window. Join with the room code in the other windows.
5. Use at least three players to start the mystery.

## Google sign-in setup
Google sign-in is optional. Guest sign-in works without configuration.

1. Create a web OAuth client in the Google Cloud Console and configure the OAuth consent screen.
2. Add your local origin (for example `http://localhost:8080`) and your deployed HTTPS origin as authorised JavaScript origins.
3. Copy the OAuth **Client ID** (never put a client secret in frontend code).
4. Put the client ID in `src/main/resources/static/config.json`:
   `{"googleClientId":"YOUR_CLIENT_ID"}`
5. Restart the app and test the Google button.

The backend verifies the Google ID token with Google's token verification endpoint and checks the audience against the configured client ID. This does not access Gmail messages.

## Deploying and invitation links
Deploy the Spring Boot application to a Java-capable host with HTTPS and WebSocket support. The invite link is generated from the current site origin, so it becomes a public link after deployment. Configure the deployed HTTPS origin in Google Cloud Console.

## Current prototype scope and limitations
- Room state and chat are held in server memory. Restarting the server clears active rooms and messages.
- Temporary chat is kept only for the life of the room process and cleared when a host starts a new round.
- The first mystery scenario is a playable prototype. Add more authored scenarios and stronger mystery logic before a public launch.
- The game currently has a simple vote flow; add a timed discussion/voting phase and a full scoring/reveal system before treating it as production-ready.
- For a public release, add rate limiting, origin restrictions, room expiry, abuse reporting, stronger session controls, automated tests and persistent account handling.
- Use a trusted HTTPS host before sharing links outside your local network.

## Project structure
- `src/main/java`: Spring Boot API, room state, Google token verification and WebSocket handler.
- `src/main/resources/static`: frontend pages, styling, JavaScript and Google client configuration.

## Privacy
Guest names and room chat are temporary. Google sign-in uses the Google identity token to identify the player; it does not request Gmail inbox access.
