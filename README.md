# TaskMate – To-Do List Android Application

TaskMate is an Android to-do list application designed to help users organize and manage their daily tasks. It allows users to create an account, manage personal tasks, track task completion, and keep their task lists organized.

## UI/UX Design

The application's user interface was designed using Figma.

[View TaskMate UI/UX Design](https://www.figma.com/design/Q6vDnBu92c5EkFmlzgfrUg/To-Do-App?node-id=0-1&p=f)

## Features

- **User Registration:** Create an account using a username, email, and password.
- **User Login:** Sign in using registered account credentials.
- **Add Tasks:** Create new tasks with a task title.
- **View Tasks:** Display tasks associated with the logged-in user.
- **Task Completion:** Mark tasks as completed using checkboxes.
- **Delete Tasks:** Remove tasks from the task list.
- **Task Summary:** View the number of completed and pending tasks.
- **User Profile:** Access user-related information through the profile section.

## Technologies Used

- Java
- Android Studio
- XML (UI Design)
- Firebase Authentication
- Cloud Firestore
- Material Design Components
- Gradle

## Getting Started

### Prerequisites

- Android Studio
- Android SDK
- Internet connection
- Firebase project configuration

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/Ramuthu20/TaskMate_To_Do_App.git
   ```

2. Open Android Studio.

3. Select **Open** and choose the downloaded project folder.

4. Allow Gradle to sync and download the required dependencies.

5. Configure the Firebase project if needed.

6. Run the application using an Android emulator or a connected Android device.

## Backend and Database

The application uses Firebase services:

- **Firebase Authentication:** Handles user registration and login.
- **Cloud Firestore:** Stores user information and task records.

Tasks are associated with individual user accounts.

## Project Type

Android mobile application developed as a university project.
