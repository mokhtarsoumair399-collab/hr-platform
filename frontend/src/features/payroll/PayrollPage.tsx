import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { Button } from "../../components/ui/button";
import { api } from "../../lib/api";
import { getErrorMessage } from "../../lib/errors";
import type { Employee } from "../../types/hr";
import { employeeName } from "../../types/hr";

type Payroll = {
  id: string;
  payrollMonth: string;
  basicSalary: number;
  allowances: number;
  deductions: number;
  netPay: number;
  payslipPath: string;
};

export function PayrollPage() {
  const queryClient = useQueryClient();
  const [employeeId, setEmployeeId] = useState("");
  const [payrollMonth, setPayrollMonth] = useState(new Date().toISOString().slice(0, 7));
  const [basicSalary, setBasicSalary] = useState("5000");
  const [allowances, setAllowances] = useState("500");
  const [deductions, setDeductions] = useState("250");
  const [message, setMessage] = useState("");

  const employees = useQuery({
    queryKey: ["employees"],
    queryFn: async () => (await api.get<Employee[]>("/employees")).data
  });

  useEffect(() => {
    const firstEmployeeId = employees.data?.[0]?.id;
    if (!employeeId && firstEmployeeId) {
      setEmployeeId(firstEmployeeId);
    }
  }, [employeeId, employees.data]);

  const payroll = useQuery({
    queryKey: ["payroll", employeeId],
    enabled: employeeId.length > 0,
    queryFn: async () => (await api.get<Payroll[]>(`/payroll/employee/${employeeId}`)).data
  });

  const savePayroll = useMutation({
    mutationFn: async () => api.post("/payroll", {
      employeeId,
      payrollMonth,
      basicSalary: Number(basicSalary),
      allowances: Number(allowances),
      deductions: Number(deductions)
    }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["payroll"] });
      setMessage("Payroll saved.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not save payroll."))
  });

  const canSave = employeeId && payrollMonth && Number(basicSalary) >= 0 && Number(allowances) >= 0 && Number(deductions) >= 0;

  return (
    <div className="grid gap-5">
      <h1 className="text-2xl font-semibold">Payroll</h1>
      <section className="grid gap-4 rounded-lg border border-border bg-card p-5 md:grid-cols-3">
        <label className="grid gap-2 text-sm md:col-span-3">
          Employee
          <select className="h-10 rounded-md border border-border bg-background px-3" value={employeeId} onChange={(event) => setEmployeeId(event.target.value)}>
            <option value="">Select employee</option>
            {(employees.data ?? []).map((employee) => (
              <option value={employee.id} key={employee.id}>{employeeName(employee)} - {employee.employeeNumber}</option>
            ))}
          </select>
        </label>
        <label className="grid gap-2 text-sm">
          Month
          <input className="h-10 rounded-md border border-border bg-background px-3" type="month" value={payrollMonth} onChange={(event) => setPayrollMonth(event.target.value)} />
        </label>
        <label className="grid gap-2 text-sm">
          Basic salary
          <input className="h-10 rounded-md border border-border bg-background px-3" type="number" min="0" value={basicSalary} onChange={(event) => setBasicSalary(event.target.value)} />
        </label>
        <label className="grid gap-2 text-sm">
          Allowances
          <input className="h-10 rounded-md border border-border bg-background px-3" type="number" min="0" value={allowances} onChange={(event) => setAllowances(event.target.value)} />
        </label>
        <label className="grid gap-2 text-sm">
          Deductions
          <input className="h-10 rounded-md border border-border bg-background px-3" type="number" min="0" value={deductions} onChange={(event) => setDeductions(event.target.value)} />
        </label>
        <Button className="self-end" disabled={!canSave || savePayroll.isPending} onClick={() => savePayroll.mutate()}>
          {savePayroll.isPending ? "Saving..." : "Save Payroll"}
        </Button>
        {message && <p className="self-end text-sm text-foreground/70">{message}</p>}
      </section>
      <section className="overflow-hidden rounded-lg border border-border bg-card">
        <table className="w-full text-left text-sm">
          <thead className="bg-muted">
            <tr>
              <th className="p-3">Month</th>
              <th className="p-3">Gross</th>
              <th className="p-3">Deductions</th>
              <th className="p-3">Net</th>
            </tr>
          </thead>
          <tbody>
            {(payroll.data ?? []).map((run) => (
              <tr className="border-t border-border" key={run.id}>
                <td className="p-3">{run.payrollMonth}</td>
                <td className="p-3">{(run.basicSalary + run.allowances).toLocaleString()}</td>
                <td className="p-3">{run.deductions.toLocaleString()}</td>
                <td className="p-3 font-medium">{run.netPay.toLocaleString()}</td>
              </tr>
            ))}
            {payroll.data?.length === 0 && (
              <tr className="border-t border-border">
                <td className="p-3 text-foreground/70" colSpan={4}>No payroll runs for this employee yet.</td>
              </tr>
            )}
          </tbody>
        </table>
      </section>
    </div>
  );
}
