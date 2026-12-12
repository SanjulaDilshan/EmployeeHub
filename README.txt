EmployeeHub Attendance ABSENT check-in/check-out fix

Copy the included backend and frontend folders into your existing project folder:
E:\JavaProjects\EmployeeHub
Allow the two files to be replaced.

Changes:
1. Backend rejects check-in when today's attendance status is ABSENT.
2. Backend rejects check-out when today's attendance status is ABSENT.
3. Admin/HR manual attendance records saved as ABSENT always clear check-in time, check-out time, and working hours.
4. Frontend hides self check-in/check-out buttons and displays an absent notice when today's status is ABSENT.
5. Frontend clears and disables manual check-in/check-out time fields when ABSENT is selected, and sends null times.

Restart the Spring Boot backend and Vite frontend after copying.
