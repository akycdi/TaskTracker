# TaskTracker API

A comprehensive task management system built with Spring Boot that allows users to manage tasks, collaborate with team members, and track progress efficiently.

## Features

### User Management
- User registration and authentication
- JWT-based secure authentication
- Profile management
- Secure logout functionality

### Task Management
- Create, read, update, and delete tasks
- Assign tasks to team members
- Set due dates and track task status
- Search tasks by title or description
- Filter tasks by status (e.g., OPEN, IN_PROGRESS, COMPLETED)
- Task comments and attachments support

### Team Collaboration
- Create and manage teams
- Join existing teams
- Assign tasks to teams
- Team-based task organization

## Technology Stack

- Java 17
- Spring Boot 3.x
- Spring Security with JWT
- Spring Data JPA
- PostgreSQL
- Maven
- Lombok

## Database Schema

The application uses a relational database with the following structure. The complete database diagram can be found in `docs/database_schema.puml`.

### Database Tables

#### Users Table
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,  -- BCrypt hashed
    role VARCHAR(50),
    created_at TIMESTAMP
);
```

#### Tasks Table
```sql
CREATE TABLE tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(4096),
    due_date DATE,
    status VARCHAR(50),
    created_by_id BIGINT NOT NULL,
    assigned_to_id BIGINT,
    team_id BIGINT,
    FOREIGN KEY (created_by_id) REFERENCES users(id),
    FOREIGN KEY (assigned_to_id) REFERENCES users(id),
    FOREIGN KEY (team_id) REFERENCES teams(id)
);
```

#### Teams Table
```sql
CREATE TABLE teams (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    created_by_id BIGINT NOT NULL,
    FOREIGN KEY (created_by_id) REFERENCES users(id)
);
```

#### Team Members Table
```sql
CREATE TABLE team_members (
    team_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (team_id, user_id),
    FOREIGN KEY (team_id) REFERENCES teams(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

#### Comments Table
```sql
CREATE TABLE comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    content TEXT NOT NULL,
    author_id BIGINT NOT NULL,
    task_id BIGINT NOT NULL,
    created_at TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id),
    FOREIGN KEY (task_id) REFERENCES tasks(id)
);
```

#### Attachments Table
```sql
CREATE TABLE attachments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(255) NOT NULL,
    task_id BIGINT NOT NULL,
    uploaded_at TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES tasks(id)
);
```

### Key Relationships

1. **User Relations**
   - A user can create multiple tasks (one-to-many)
   - A user can be assigned to multiple tasks (one-to-many)
   - A user can be a member of multiple teams (many-to-many)
   - A user can create multiple teams (one-to-many)
   - A user can author multiple comments (one-to-many)

2. **Task Relations**
   - Each task must have a creator (many-to-one with users)
   - A task can be assigned to one user (many-to-one with users)
   - A task can belong to one team (many-to-one with teams)
   - A task can have multiple comments (one-to-many)
   - A task can have multiple attachments (one-to-many)

3. **Team Relations**
   - A team must have a creator (many-to-one with users)
   - A team can have multiple members (many-to-many with users)
   - A team can have multiple tasks (one-to-many)

### Data Constraints

1. **Required Fields**
   - Users: username, email, password
   - Tasks: title, created_by_id
   - Teams: name, created_by_id
   - Comments: content, author_id, task_id
   - Attachments: file_name, file_url, task_id

2. **Unique Constraints**
   - Users: username, email
   - Team Members: combination of team_id and user_id

3. **Status Values**
   Tasks can have the following status values:
   - OPEN
   - IN_PROGRESS
   - COMPLETED

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher

### Installation

1. Clone the repository:
```bash
git clone https://github.com/akycdi/TaskTracker.git
cd TaskTracker
```

2. Configure the database in `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/tasktracker
    username: your_username
    password: your_password
```

3. Build the project:
```bash
mvn clean install
```

4. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

### Authentication Endpoints

#### Register a new user
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "user",
  "email": "user@example.com",
  "password": "password"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "user",
  "password": "password"
}
```

#### Logout
```http
POST /api/auth/logout
Authorization: Bearer {token}
```

### Task Endpoints

#### Create a new task
```http
POST /api/tasks
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Task title",
  "description": "Task description",
  "dueDate": "2025-12-31",
  "status": "OPEN"
}
```

#### Get all tasks
```http
GET /api/tasks
Authorization: Bearer {token}
```

#### Search tasks
```http
GET /api/tasks/search?query=keyword
Authorization: Bearer {token}
```

#### Filter tasks by status
```http
GET /api/tasks/filter?status=COMPLETED
Authorization: Bearer {token}
```

#### Assign task to user
```http
POST /api/tasks/{taskId}/assign/{userId}
Authorization: Bearer {token}
```

#### Update task status
```http
PUT /api/tasks/{taskId}/status?status=COMPLETED
Authorization: Bearer {token}
```

### Team Endpoints

#### Create a new team
```http
POST /api/teams
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Team name",
  "description": "Team description"
}
```

#### Join a team
```http
POST /api/teams/{teamId}/join
Authorization: Bearer {token}
```

## Testing

The project includes a comprehensive Postman collection for testing all API endpoints. You can find it in the `postman` directory.

To use the Postman collection:
1. Import `Tasktracker.postman_collection.json` into Postman
2. Create an environment with the following variables:
   - `baseUrl`: Your API base URL (default: http://localhost:8080)
   - `accessToken`: Will be automatically set after login
   - `tokenType`: Will be automatically set after login

## Error Handling

The API uses standard HTTP status codes and returns error responses in the following format:
```json
{
  "status": 400,
  "message": "Error message",
  "timestamp": "2025-10-10T10:10:10Z"
}
```

## Security

- All endpoints except `/api/auth/register` and `/api/auth/login` require authentication
- JWT tokens are used for authentication
- Passwords are hashed using BCrypt
- CORS is configured for secure cross-origin requests

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.