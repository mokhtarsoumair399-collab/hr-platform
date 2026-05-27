export type Employee = {
  id: string;
  employeeNumber: string;
  firstName: string;
  lastName: string;
  workEmail: string;
  phone?: string;
  department?: string;
  jobTitle?: string;
  hireDate?: string;
  status?: string;
};

export function employeeName(employee: Employee) {
  return `${employee.firstName} ${employee.lastName}`;
}
