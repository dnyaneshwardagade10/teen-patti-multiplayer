# Teen Patti Multiplayer

A real-time multiplayer Teen Patti web application built using Java Spring Boot and React.

## Project Overview

Teen Patti Multiplayer is a web-based card game where users can register, manage virtual chips, create or join game rooms, and play Teen Patti with other players in real time.

The backend controls all game rules, card distribution, player turns, and chip transactions to ensure fair and consistent gameplay.

**Note:** This project uses virtual play-money chips only. It does not support real-money deposits, wagering, or withdrawals.

## Technology Stack

### Backend
- Java 21
- Spring Boot 3
- Spring Security
- Spring Data JPA / Hibernate
- MySQL 8.4
- WebSocket (STOMP)

### Frontend
- React
- Vite
- JavaScript
- HTML5
- CSS3

### Development and Testing
- Maven
- Docker
- Docker Compose
- JUnit 5
- Mockito
- Git and GitHub

## Project Structure

```text
teen-patti-multiplayer/
├── backend/
├── frontend/
├── docs/
├── docker-compose.yml
├── pom.xml
├── .env.example
├── .gitignore
├── README.md
└── CHANGELOG.md
```

## Getting Started

### Prerequisites
- Java 21
- Maven
- Node.js and npm
- Docker Desktop
- Git

### Database Setup

1. Clone the repository.
2. Create a local `.env` file using `.env.example` as a reference.
3. Configure your local database credentials in `.env`.
4. Start MySQL using:

```bash
docker compose up -d
```

5. Verify the database container:

```bash
docker compose ps
```

## Planned Features

- User registration and login
- JWT-based authentication
- Virtual chip wallet and transaction history
- Multiplayer game rooms
- Real-time gameplay using WebSockets
- Server-authoritative Teen Patti game engine
- Blind and Seen gameplay
- Chaal, Pack, Side Show, and Show
- Reconnection support
- Match history and leaderboard

## Project Status

Currently in initial development.

## License

This project is developed for educational and portfolio purposes.