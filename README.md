# 📄 ResumeInsight AI: Automated Resume Analyzer

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![HTML/CSS/JS](https://img.shields.io/badge/Frontend-Vanilla_JS-f59e0b?style=for-the-badge)

A Full-Stack web application that automates resume screening. By leveraging Java Spring Boot and Apache PDFBox, this tool parses uploaded PDF resumes, extracts text, and evaluates the candidate's skills against an automated scoring algorithm to provide actionable feedback, a dynamic skills gap analysis, and tailored course recommendations.

## ✨ Key Features

* **🔐 Secure Google Authentication:** Users must log in via Google Identity Services (OAuth) to access the dashboard.
* **📄 PDF Parsing Engine:** Extracts raw text from binary PDF files in milliseconds using Apache PDFBox.
* **🧠 Smart Scoring Logic:** Evaluates resumes based on core technical keywords, penalizing missing critical information (e.g., missing contact details).
* **📊 Visual Skills Gap Analysis:** Dynamically generates horizontal bar charts using **Chart.js** to visualize proficiency versus expected industry standards.
* **💡 Actionable Insights:** Provides tailored suggestions to improve the resume and recommends specific learning courses (e.g., Udemy, Coursera) to bridge skill gaps.
* **💾 Database Persistence:** Automatically logs and saves candidate scan history and scores to a MySQL database using Spring Data JPA.

## 🛠️ Technology Stack

**Backend**
* Java 17
* Spring Boot 3.x
* Spring Data JPA (Hibernate)
* Apache PDFBox (PDF Processing)
* MySQL (Database)

**Frontend**
* HTML5, CSS3, Vanilla JavaScript
* Chart.js (Data Visualization)
* Google Identity Services API (OAuth 2.0)

## 📸 Screenshots

*(Add the screenshots of your login page and beautiful dashboard here by dragging and dropping them into GitHub!)*

## 🚀 Getting Started

### Prerequisites
* JDK 17 or higher
* MySQL Server running on port `3306`
* VS Code with "Live Server" extension

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/smithaherkar/AI-Resume-Analyzer.git](https://github.com/smithaherkar/AI-Resume-Analyzer.git)
