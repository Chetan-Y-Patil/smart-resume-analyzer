# Smart Resume Analyzer - Network Issue Prevention Guide

## Table of Contents
1. [Overview](#overview)
2. [Preparation Steps](#preparation-steps)
3. [Troubleshooting Steps](#troubleshooting-steps)
4. [Quick Recovery Procedures](#quick-recovery-procedures)
5. [Advanced Troubleshooting](#advanced-troubleshooting)
6. [Maintenance Best Practices](#maintenance-best-practices)
7. [Emergency Recovery](#emergency-recovery)
8. [Reference Commands](#reference-commands)

---

## Overview

This guide provides step-by-step instructions to prevent and resolve network issues with the Smart Resume Analyzer application. The application runs on Apache Tomcat server using Java Servlets and provides AI-enhanced resume analysis features.

### Application Details
- **Server Location**: http://localhost:8081/smart-resume-analyzer
- **Public Test Page**: http://localhost:8081/smart-resume-analyzer/public-test.html
- **Features**: TF-IDF skill weighting, resume strength classification, career path recommendations

---

## Preparation Steps

### 1. System Prerequisites Check
Before starting the server, ensure your system meets the requirements:

- Java Development Kit (JDK) 11 or higher installed
- Apache Maven installed and configured
- MySQL database running and accessible
- Sufficient RAM (minimum 2GB free)
- Stable internet connection (for initial Maven downloads)

### 2. Project Directory Setup
Navigate to the correct project directory:
```cmd
cd "d:\Java Projects\Java Project"
```

### 3. Clean Previous Builds
Remove any previous build artifacts:
```cmd
mvn clean
```

---

## Troubleshooting Steps

### 1. Check Current Server Status
First, verify if the server is already running:
```cmd
netstat -ano | findstr :8081
```

### 2. Identify Port Conflicts
If the command above shows a process using port 8081:
- Note the PID (Process ID) from the output
- Check if it's a Java process: `tasklist | findstr [PID]`
- If it's a Java process, terminate it before proceeding

### 3. Terminate Conflicting Processes
Kill any Java processes that might be using the port:
```cmd
taskkill /F /IM java.exe
```

### 4. Verify Port Availability
Confirm port 8081 is now free:
```cmd
netstat -ano | findstr :8081
```
(Should return no results if port is free)

### 5. Build and Start Server
Execute the complete build and start process:
```cmd
mvn clean package tomcat7:run-war
```

---

## Quick Recovery Procedures

### Method 1: Using Automated Script (Recommended)
1. Navigate to project directory: `cd "d:\Java Projects\Java Project"`
2. Run the automated recovery script: `.\start_server.bat`
3. Wait for the script to complete (approximately 30-60 seconds)
4. Access the application at: `http://localhost:8081/smart-resume-analyzer`

### Method 2: Manual Recovery
1. **Stop all Java processes:**
   ```cmd
   taskkill /F /IM java.exe
   ```

2. **Clean and rebuild:**
   ```cmd
   cd "d:\Java Projects\Java Project"
   mvn clean package
   ```

3. **Start server:**
   ```cmd
   mvn tomcat7:run-war
   ```

4. **Verify operation:**
   Open browser and navigate to `http://localhost:8081/smart-resume-analyzer`

### Method 3: Alternative Port Start
If port 8081 continues to have issues:
```cmd
mvn clean package tomcat7:run-war -Dmaven.tomcat.port=8082
```
Then access at: `http://localhost:8082/smart-resume-analyzer`

---

## Advanced Troubleshooting

### 1. Detailed Port Analysis
To see all listening ports and their associated processes:
```cmd
netstat -anb | findstr LISTENING
```

### 2. Check for Firewall Issues
Ensure Windows Firewall allows:
- Java applications
- Port 8081 traffic
- Localhost connections

### 3. Memory Issues Resolution
If experiencing OutOfMemory errors:
- Close unnecessary applications
- Increase JVM heap size: `set MAVEN_OPTS=-Xmx2g -Xms1g`
- Restart your system to free up memory

### 4. Database Connectivity Check
Verify MySQL is running:
- Start MySQL service if stopped
- Check connection settings in application
- Verify database credentials

### 5. Network Adapter Reset
As a last resort for network issues:
```cmd
ipconfig /flushdns
netsh winsock reset
netsh int ip reset
```
(Requires system restart to take effect)

---

## Maintenance Best Practices

### Daily Practices
- Always stop the server properly using Ctrl+C in the terminal
- Don't close the terminal window directly (avoids orphaned processes)
- Monitor server logs for unusual activity
- Close unnecessary applications to preserve system resources

### Weekly Maintenance
- Restart your computer to clear system caches
- Update your project with latest changes
- Clean Maven cache: `mvn dependency:purge-local-repository`
- Verify all application features are working correctly

### Monthly Maintenance
- Update Java and Maven if newer versions are available
- Review and optimize server configuration
- Backup project files
- Test backup recovery procedures

### Before Major Work Sessions
- Perform a clean server restart
- Verify all features are working
- Close unnecessary background applications
- Ensure stable internet connection

---

## Emergency Recovery

### Immediate Actions
1. **Stay calm** - Network issues are typically resolvable
2. **Save any unsaved work** in other applications
3. **Try the automated script first**: `.\start_server.bat`

### If Automated Script Fails
1. **Manually kill all Java processes:**
   ```cmd
   taskkill /F /IM java.exe
   ```
   
2. **Reboot system** if multiple processes are problematic

3. **Verify project integrity:**
   ```cmd
   cd "d:\Java Projects\Java Project"
   mvn validate
   ```

4. **Clean start procedure:**
   ```cmd
   mvn clean package tomcat7:run-war
   ```

### When All Else Fails
1. **Restart your computer**
2. **Verify all prerequisites** are still installed
3. **Check for system updates** that might affect Java
4. **Contact administrator** if on corporate network

---

## Reference Commands

### Essential Commands
| Purpose | Command |
|---------|---------|
| Start server | `mvn clean package tomcat7:run-war` |
| Start on different port | `mvn clean package tomcat7:run-war -Dmaven.tomcat.port=8082` |
| Check port usage | `netstat -ano \| findstr :8081` |
| Kill Java processes | `taskkill /F /IM java.exe` |
| Clean build | `mvn clean package` |

### Diagnostic Commands
| Purpose | Command |
|---------|---------|
| View all processes | `tasklist` |
| Check network connections | `netstat -an` |
| Detailed network info | `netstat -ano` |
| Check Maven installation | `mvn -version` |
| Validate project | `mvn validate` |

### Alternative Ports
| Port | Command | URL |
|------|---------|-----|
| 8081 | `-Dmaven.tomcat.port=8081` | `http://localhost:8081` |
| 8082 | `-Dmaven.tomcat.port=8082` | `http://localhost:8082` |
| 8083 | `-Dmaven.tomcat.port=8083` | `http://localhost:8083` |
| 9090 | `-Dmaven.tomcat.port=9090` | `http://localhost:9090` |

---

## Important Notes

### Application Features
- **TF-IDF Skill Scoring**: Analyzes skill importance and frequency
- **Resume Strength Classification**: Rates resumes as Strong/Average/Weak
- **Career Path Recommendations**: Suggests suitable career paths based on skills
- **Domain-Specific Analysis**: Evaluates Java Full Stack, AI/ML, and MERN skills

### Common Indicators of Success
- Server log shows: "Starting ProtocolHandler [\"http-bio-8081\"]"
- Browser loads index page without errors
- Upload functionality works correctly
- AI analysis completes successfully

### Warning Signs to Watch For
- Multiple Java processes appearing in Task Manager
- Slow response times during analysis
- Frequent timeout errors
- Database connection failures

---

## Contact Support

If issues persist after following this guide:
- Check project documentation
- Verify system requirements
- Consult with system administrator
- Review recent system changes