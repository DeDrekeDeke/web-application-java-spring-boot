# How to run and build application
* Download docker
* Clone repository
* There are some default environment variables such as sendgrid api key and jwt secret.
* When DOMAIN and CERTBOT_EMAIL variables are set then nginx will automatically tries to acquire certificates and switches over to https. 
* run docker compose up

# Development setup
* Download Visual Studio Code
* Download Docker Desktop
* Clone repository to VS Code
* In VS Code install Extension "Dev Containers"
* Choose Dev containers: open in container (Backend or Frontent)
* Visual studio code automatically starts nginx and postgres
* Start frontend and backend in its own container.

# Technology stack listing
* Database: PostgreSQL
* Frontend framework: React
* Containerization: Docker & Docker Compose
* Development Environment: Visual Studio Code + Dev Containers

# Project introduction/purpose
A portal where users can create their own prediction topics to bet on and later input the actual outcomes themselves. Initially, users can use the credits they win to purchase various virtual cards.

# Prerequisites / Requirements
* Docker installed
* Visual Studio Code installed
* Internet access for dependency installation

# Database diagram
[Diagram](https://docs.google.com/document/d/1VHVFTyqyiaFBtuz8Auv4fgSnpT7vZAaRSmaP8FGZe7A/edit?tab=t.0)
