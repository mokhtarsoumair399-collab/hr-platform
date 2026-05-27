import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { Button } from "../../components/ui/button";
import { api } from "../../lib/api";
import { getErrorMessage } from "../../lib/errors";
import type { Employee } from "../../types/hr";
import { employeeName } from "../../types/hr";

type Attendance = {
  id: string;
  workDate: string;
  clockInAt?: string;
  clockOutAt?: string;
  late: boolean;
  earlyDeparture: boolean;
};

export function AttendancePage() {
  const queryClient = useQueryClient();
  const [employeeId, setEmployeeId] = useState("");
  const [location, setLocation] = useState("");
  const [message, setMessage] = useState("");
  const month = new Date().toISOString().slice(0, 7);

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

  const report = useQuery({
    queryKey: ["attendance", employeeId, month],
    enabled: employeeId.length > 0,
    queryFn: async () => (await api.get<Attendance[]>(`/attendance/employee/${employeeId}`, { params: { month } })).data
  });

  const clockIn = useMutation({
    mutationFn: async () => api.post("/attendance/clock-in", { employeeId, location }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["attendance"] });
      setMessage("Clock in saved.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not clock in."))
  });

  const clockOut = useMutation({
    mutationFn: async () => api.post("/attendance/clock-out", { employeeId, location }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["attendance"] });
      setMessage("Clock out saved.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not clock out."))
  });

  return (
    <div className="grid gap-5">
      <h1 className="text-2xl font-semibold">Attendance</h1>
      <section className="grid gap-4 rounded-lg border border-border bg-card p-5 md:grid-cols-2">
        <label className="grid gap-2 text-sm">
          Employee
          <select className="h-10 rounded-md border border-border bg-background px-3" value={employeeId} onChange={(event) => setEmployeeId(event.target.value)}>
            <option value="">Select employee</option>
            {(employees.data ?? []).map((employee) => (
              <option value={employee.id} key={employee.id}>{employeeName(employee)} - {employee.employeeNumber}</option>
            ))}
          </select>
        </label>
        <label className="grid gap-2 text-sm">
          Location
          <input className="h-10 rounded-md border border-border bg-background px-3" placeholder="Office, remote, site..." value={location} onChange={(event) => setLocation(event.target.value)} />
        </label>
        <div className="flex flex-wrap gap-3 md:col-span-2">
          <Button disabled={!employeeId || clockIn.isPending} onClick={() => clockIn.mutate()}>
            {clockIn.isPending ? "Clocking in..." : "Clock In"}
          </Button>
          <Button variant="secondary" disabled={!employeeId || clockOut.isPending} onClick={() => clockOut.mutate()}>
            {clockOut.isPending ? "Clocking out..." : "Clock Out"}
          </Button>
        </div>
        {message && <p className="text-sm text-foreground/70 md:col-span-2">{message}</p>}
      </section>
      <section className="overflow-hidden rounded-lg border border-border bg-card">
        <table className="w-full text-left text-sm">
          <thead className="bg-muted">
            <tr>
              <th className="p-3">Date</th>
              <th className="p-3">Clock in</th>
              <th className="p-3">Clock out</th>
              <th className="p-3">Flags</th>
            </tr>
          </thead>
          <tbody>
            {(report.data ?? []).map((record) => (
              <tr className="border-t border-border" key={record.id}>
                <td className="p-3">{record.workDate}</td>
                <td className="p-3">{record.clockInAt ? new Date(record.clockInAt).toLocaleTimeString() : "-"}</td>
                <td className="p-3">{record.clockOutAt ? new Date(record.clockOutAt).toLocaleTimeString() : "-"}</td>
                <td className="p-3">{[record.late && "Late", record.earlyDeparture && "Early"].filter(Boolean).join(", ") || "-"}</td>
              </tr>
            ))}
            {report.data?.length === 0 && (
              <tr className="border-t border-border">
                <td className="p-3 text-foreground/70" colSpan={4}>No attendance records for this month.</td>
              </tr>
            )}
          </tbody>
        </table>
      </section>
    </div>
  );
}
