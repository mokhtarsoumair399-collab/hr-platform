import { createBrowserRouter } from "react-router-dom";
import { AttendancePage } from "../features/attendance/AttendancePage";
import { AdminPage } from "../features/admin/AdminPage";
import { DashboardPage } from "../features/dashboard/DashboardPage";
import { DocumentsPage } from "../features/documents/DocumentsPage";
import { EmployeesPage } from "../features/employees/EmployeesPage";
import { LeavesPage } from "../features/leaves/LeavesPage";
import { PayrollPage } from "../features/payroll/PayrollPage";
import { LoginPage } from "../features/auth/LoginPage";
import { AppLayout } from "./AppLayout";
import { RequireRole } from "./RequireRole";

export const router = createBrowserRouter([
  { path: "/login", element: <LoginPage /> },
  {
    element: <RequireRole roles={["ADMIN", "HR", "EMPLOYEE"]} />,
    children: [
      {
        element: <AppLayout />,
        children: [
          { index: true, element: <DashboardPage /> },
          {
            element: <RequireRole roles={["ADMIN", "HR"]} />,
            children: [{ path: "employees", element: <EmployeesPage /> }]
          },
          {
            element: <RequireRole roles={["ADMIN", "HR"]} />,
            children: [{ path: "documents", element: <DocumentsPage /> }]
          },
          {
            element: <RequireRole roles={["ADMIN"]} />,
            children: [{ path: "admin", element: <AdminPage /> }]
          },
          { path: "leaves", element: <LeavesPage /> },
          { path: "attendance", element: <AttendancePage /> },
          { path: "payroll", element: <PayrollPage /> }
        ]
      }
    ]
  }
]);
