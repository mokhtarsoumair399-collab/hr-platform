import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { Button } from "../../components/ui/button";
import { api } from "../../lib/api";
import { getErrorMessage } from "../../lib/errors";
import type { Employee } from "../../types/hr";

type EmployeeForm = {
  employeeNumber: string;
  firstName: string;
  lastName: string;
  workEmail: string;
  phone: string;
  department: string;
  jobTitle: string;
  hireDate: string;
};

const emptyForm: EmployeeForm = {
  employeeNumber: "",
  firstName: "",
  lastName: "",
  workEmail: "",
  phone: "",
  department: "",
  jobTitle: "",
  hireDate: new Date().toISOString().slice(0, 10)
};

function toForm(employee: Employee): EmployeeForm {
  return {
    employeeNumber: employee.employeeNumber,
    firstName: employee.firstName,
    lastName: employee.lastName,
    workEmail: employee.workEmail,
    phone: employee.phone ?? "",
    department: employee.department ?? "",
    jobTitle: employee.jobTitle ?? "",
    hireDate: employee.hireDate ?? new Date().toISOString().slice(0, 10)
  };
}

export function EmployeesPage() {
  const queryClient = useQueryClient();
  const [form, setForm] = useState<EmployeeForm>(emptyForm);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [message, setMessage] = useState("");

  const employees = useQuery({
    queryKey: ["employees"],
    queryFn: async () => (await api.get<Employee[]>("/employees")).data
  });

  const saveEmployee = useMutation({
    mutationFn: async () => {
      if (editingId) {
        return api.put(`/employees/${editingId}`, form);
      }
      return api.post("/employees", form);
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["employees"] });
      setMessage(editingId ? "Employee updated." : "Employee created.");
      setEditingId(null);
      setForm(emptyForm);
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not save employee."))
  });

  const deleteEmployee = useMutation({
    mutationFn: async (id: string) => api.delete(`/employees/${id}`),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["employees"] });
      setMessage("Employee deleted.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not delete employee."))
  });

  const canSave = form.employeeNumber && form.firstName && form.lastName && form.workEmail;

  return (
    <div className="grid gap-5">
      <header>
        <h1 className="text-2xl font-semibold">Employees</h1>
        <p className="text-sm text-foreground/70">Manage profiles, departments, job details, and employment status.</p>
      </header>

      <section className="grid gap-4 rounded-lg border border-border bg-card p-5 md:grid-cols-4">
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="Employee number" value={form.employeeNumber} onChange={(event) => setForm({ ...form, employeeNumber: event.target.value })} />
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="First name" value={form.firstName} onChange={(event) => setForm({ ...form, firstName: event.target.value })} />
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="Last name" value={form.lastName} onChange={(event) => setForm({ ...form, lastName: event.target.value })} />
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="Work email" value={form.workEmail} onChange={(event) => setForm({ ...form, workEmail: event.target.value })} />
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="Phone" value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} />
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="Department" value={form.department} onChange={(event) => setForm({ ...form, department: event.target.value })} />
        <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="Job title" value={form.jobTitle} onChange={(event) => setForm({ ...form, jobTitle: event.target.value })} />
        <input className="h-10 rounded-md border border-border bg-background px-3" type="date" value={form.hireDate} onChange={(event) => setForm({ ...form, hireDate: event.target.value })} />
        <div className="flex flex-wrap gap-3 md:col-span-4">
          <Button disabled={!canSave || saveEmployee.isPending} onClick={() => saveEmployee.mutate()}>
            {saveEmployee.isPending ? "Saving..." : editingId ? "Update Employee" : "Create Employee"}
          </Button>
          {editingId && (
            <Button variant="secondary" onClick={() => { setEditingId(null); setForm(emptyForm); setMessage(""); }}>
              Cancel
            </Button>
          )}
        </div>
        {message && <p className="text-sm text-foreground/70 md:col-span-4">{message}</p>}
      </section>

      <div className="overflow-hidden rounded-lg border border-border bg-card">
        <table className="w-full text-left text-sm">
          <thead className="bg-muted">
            <tr>
              <th className="p-3">Employee</th>
              <th className="p-3">Department</th>
              <th className="p-3">Role</th>
              <th className="p-3">Email</th>
              <th className="p-3">Status</th>
              <th className="p-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            {(employees.data ?? []).map((employee) => (
              <tr key={employee.id} className="border-t border-border">
                <td className="p-3 font-medium">{employee.firstName} {employee.lastName}</td>
                <td className="p-3">{employee.department ?? "-"}</td>
                <td className="p-3">{employee.jobTitle ?? "-"}</td>
                <td className="p-3">{employee.workEmail}</td>
                <td className="p-3">{employee.status ?? "-"}</td>
                <td className="flex flex-wrap gap-2 p-3">
                  <Button variant="secondary" onClick={() => { setEditingId(employee.id); setForm(toForm(employee)); setMessage(""); }}>
                    Edit
                  </Button>
                  <Button variant="ghost" disabled={deleteEmployee.isPending} onClick={() => deleteEmployee.mutate(employee.id)}>
                    Delete
                  </Button>
                </td>
              </tr>
            ))}
            {employees.data?.length === 0 && (
              <tr className="border-t border-border">
                <td className="p-3 text-foreground/70" colSpan={6}>Create an employee to unlock leave, attendance, and payroll actions.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
