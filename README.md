# Online Complaint Tracking System

A simple Java Servlet + MySQL application that lets users submit complaints and track their status, while an admin can view and update complaint status.

## Features

- Complaint registration form.
- Admin login and complaint dashboard.
- Status update (pending/resolved).
- Tracking panel for users to check status by name or email.

## Tech Stack

- Java Servlets (Jakarta Servlet API)
- Apache Tomcat 10.1
- MySQL
- HTML/CSS/JavaScript

## Project Structure

```
Demo/
  admin.html
  admin.js
  form.html
  form.js
  style.css
  README.md
  WEB-INF/
    web.xml
    classes/
      Admin.java
      Hello1.java
      Track.java
```

## Database Setup

### 1) Create the database

```sql
CREATE DATABASE IF NOT EXISTS spk ;
```

### 2) Create the complaints table

```sql
USE spk;

CREATE TABLE IF NOT EXISTS complaints (
  complaint_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  complaint_type VARCHAR(100) NOT NULL,
  description TEXT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'pending'
);
```

### 3) Optional sample data

```sql
INSERT INTO complaints (name, email, complaint_type, description, status)
VALUES
('Asha', 'asha@example.com', 'pricing', 'Price mismatch in invoice', 'pending'),
('Vikram', 'vikram@example.com', 'lack of service', 'No response from support', 'resolved');
```

### 4) DB credentials used by the app

These are hardcoded in the servlets and must match your MySQL user:

- Database: `spk`
- User: `root`
- Password: `1234`
- URL: `jdbc:mysql://localhost:3306/spk`

If you change credentials, update them in:

- `Hello1.java`
- `Admin.java`
- `Track.java`

## How It Works

### Complaint Submission

The user fills in [form.html](form.html), which posts to the servlet at `/form` implemented by `Hello1.java`. The complaint is stored in the `complaints` table with status set to `pending`.

### Tracking

On the right side of the form page, users can check their complaint status by entering their name or email. The browser calls `/track?query=...` and the response is shown in the UI.

### Admin Dashboard

- Login page: `/admin.html`
- Servlet endpoint: `/admin`

After login, the admin sees all complaints with a drop-down to update status. Status updates are saved back to the database.

## URLs to Use

- User form: `http://localhost:8080/Demo/form.html`
- Admin login: `http://localhost:8080/Demo/admin.html`
- Admin dashboard: `http://localhost:8080/Demo/admin`
- Tracking API: `http://localhost:8080/Demo/track?query=someone@example.com`

## Build/Deploy (Manual)

You can compile the servlets from `WEB-INF/classes`:

```powershell
cd "C:\Program Files\Apache Software Foundation\Tomcat 10.1\webapps\Demo\WEB-INF\classes"

javac -cp "C:\Program Files\Apache Software Foundation\Tomcat 10.1\lib\servlet-api.jar" Hello1.java
javac -cp "C:\Program Files\Apache Software Foundation\Tomcat 10.1\lib\servlet-api.jar" Admin.java
javac -cp "C:\Program Files\Apache Software Foundation\Tomcat 10.1\lib\servlet-api.jar" Track.java
```

Then restart Tomcat.

## Notes

- This is a simple learning project. Admin credentials are hardcoded in `Admin.java`.
- Tracking matches the exact name or email. You can change the SQL to use `LIKE` if needed.
- MySQL Connector/J JAR must be available to Tomcat. If not already installed, drop the MySQL Connector/J JAR into `Tomcat/lib` and restart.
