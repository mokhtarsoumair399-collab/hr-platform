import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { Button } from "../../components/ui/button";
import { api } from "../../lib/api";
import { getErrorMessage } from "../../lib/errors";
import type { Employee } from "../../types/hr";
import { employeeName } from "../../types/hr";

type Leave = {
  id: string;
  employeeId: string;
  leaveType: string;
  startsOn: string;
  endsOn: string;
  reason: string;
  status: string;
  decisionReason?: string;
};

export function LeavesPage() {
  const queryClient = useQueryClient();
  const [employeeId, setEmployeeId] = useState("");
  const [reviewerId, setReviewerId] = useState("");
  const [leaveType, setLeaveType] = useState("Annual");
  const [startsOn, setStartsOn] = useState("");
  const [endsOn, setEndsOn] = useState("");
  const [reason, setReason] = useState("");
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
    if (!reviewerId && firstEmployeeId) {
      setReviewerId(firstEmployeeId);
    }
  }, [employeeId, employees.data, reviewerId]);

  const leaves = useQuery({
    queryKey: ["leaves", employeeId],
    enabled: employeeId.length > 0,
    queryFn: async () => (await api.get<Leave[]>(`/leaves/employee/${employeeId}`)).data
  });

  const submit = useMutation({
    mutationFn: async () => api.post("/leaves", { employeeId, leaveType, startsOn, endsOn, reason }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["leaves"] });
      setReason("");
      setMessage("Leave request submitted.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not submit leave."))
  });

  const decide = useMutation({
    mutationFn: async ({ leaveId, action }: { leaveId: string; action: "approve" | "reject" }) =>
      api.post(`/leaves/${leaveId}/${action}`, {
        reviewerId,
        reason: action === "approve" ? "Approved from HR console" : "Rejected from HR console"
      }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["leaves"] });
      setMessage("Leave status updated.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not update leave status."))
  });

  const canSubmit = employeeId && startsOn && endsOn && reason;
  const selectedEmployee = employees.data?.find((employee) => employee.id === employeeId);

  return (
    <div className="grid gap-5">
      <h1 className="text-2xl font-semibold">Leave Management</h1>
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
          Type
          <select className="h-10 rounded-md border border-border bg-background px-3" value={leaveType} onChange={(event) => setLeaveType(event.target.value)}>
            <option>Annual</option>
            <option>Sick</option>
            <option>Maternity</option>
            <option>Unpaid</option>
          </select>
        </label>
        <label className="grid gap-2 text-sm">
          Starts
          <input className="h-10 rounded-md border border-border bg-background px-3" type="date" value={startsOn} onChange={(event) => setStartsOn(event.target.value)} />
        </label>
        <label className="grid gap-2 text-sm">
          Ends
          <input className="h-10 rounded-md border border-border bg-background px-3" type="date" value={endsOn} onChange={(event) => setEndsOn(event.target.value)} />
        </label>
        <label className="grid gap-2 text-sm md:col-span-2">
          Reason
          <textarea className="min-h-24 rounded-md border border-border bg-background p-3" placeholder="Reason" value={reason} onChange={(event) => setReason(event.target.value)} />
        </label>
        <Button className="md:col-span-2" disabled={!canSubmit || submit.isPending} onClick={() => submit.mutate()}>
          {submit.isPending ? "Submitting..." : "Submit Leave"}
        </Button>
        {message && <p className="text-sm text-foreground/70 md:col-span-2">{message}</p>}
      </section>

      <section className="grid gap-4 rounded-lg border border-border bg-card p-5 md:grid-cols-2">
        <label className="grid gap-2 text-sm">
          Reviewer
          <select className="h-10 rounded-md border border-border bg-background px-3" value={reviewerId} onChange={(event) => setReviewerId(event.target.value)}>
            <option value="">Select reviewer</option>
            {(employees.data ?? []).map((employee) => (
              <option value={employee.id} key={employee.id}>{employeeName(employee)} - {employee.employeeNumber}</option>
            ))}
          </select>
        </label>
        <p className="self-end text-sm text-foreground/70">{selectedEmployee ? `Showing requests for ${employeeName(selectedEmployee)}.` : "Create an employee before submitting leave."}</p>
      </section>

      <section className="overflow-hidden rounded-lg border border-border bg-card">
        <table className="w-full text-left text-sm">
          <thead className="bg-muted">
            <tr>
              <th className="p-3">Type</th>
              <th className="p-3">Dates</th>
              <th className="p-3">Reason</th>
              <th className="p-3">Status</th>
              <th className="p-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            {(leaves.data ?? []).map((leave) => (
              <tr className="border-t border-border" key={leave.id}>
                <td className="p-3">{leave.leaveType}</td>
                <td className="p-3">{leave.startsOn} to {leave.endsOn}</td>
                <td className="p-3">{leave.decisionReason ?? leave.reason}</td>
                <td className="p-3">{leave.status}</td>
                <td className="flex flex-wrap gap-2 p-3">
                  <Button variant="secondary" disabled={!reviewerId || leave.status !== "SUBMITTED" || decide.isPending} onClick={() => decide.mutate({ leaveId: leave.id, action: "approve" })}>
                    Approve
                  </Button>
                  <Button variant="ghost" disabled={!reviewerId || leave.status !== "SUBMITTED" || decide.isPending} onClick={() => decide.mutate({ leaveId: leave.id, action: "reject" })}>
                    Reject
                  </Button>
                </td>
              </tr>
            ))}
            {leaves.data?.length === 0 && (
              <tr className="border-t border-border">
                <td className="p-3 text-foreground/70" colSpan={5}>No leave requests for this employee yet.</td>
              </tr>
            )}
          </tbody>
        </table>
      </section>
    </div>
  );
}
