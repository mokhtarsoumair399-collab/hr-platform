import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { Button } from "../../components/ui/button";
import { api } from "../../lib/api";
import { getErrorMessage } from "../../lib/errors";
import type { Employee } from "../../types/hr";
import { employeeName } from "../../types/hr";

type EmployeeDocument = {
  id: string;
  employeeId: string;
  documentType: string;
  originalFilename: string;
  contentType: string;
  sizeBytes: number;
  uploadedAt: string;
};

function formatBytes(value: number) {
  if (value < 1024) {
    return `${value} B`;
  }
  if (value < 1024 * 1024) {
    return `${(value / 1024).toFixed(1)} KB`;
  }
  return `${(value / 1024 / 1024).toFixed(1)} MB`;
}

export function DocumentsPage() {
  const queryClient = useQueryClient();
  const [employeeId, setEmployeeId] = useState("");
  const [documentType, setDocumentType] = useState("Contract");
  const [file, setFile] = useState<File | null>(null);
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

  const documents = useQuery({
    queryKey: ["documents", employeeId],
    enabled: employeeId.length > 0,
    queryFn: async () => (await api.get<EmployeeDocument[]>(`/employees/${employeeId}/documents`)).data
  });

  const upload = useMutation({
    mutationFn: async () => {
      if (!file) {
        throw new Error("Choose a file first.");
      }
      const body = new FormData();
      body.append("documentType", documentType);
      body.append("file", file);
      return api.post(`/employees/${employeeId}/documents`, body);
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["documents", employeeId] });
      setFile(null);
      setMessage("File uploaded.");
    },
    onError: (error) => setMessage(getErrorMessage(error, "Could not upload file."))
  });

  return (
    <div className="grid gap-5">
      <header>
        <h1 className="text-2xl font-semibold">File Uploads</h1>
        <p className="text-sm text-foreground/70">Attach employee documents and review the upload history.</p>
      </header>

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
          Document type
          <select className="h-10 rounded-md border border-border bg-background px-3" value={documentType} onChange={(event) => setDocumentType(event.target.value)}>
            <option>Contract</option>
            <option>ID</option>
            <option>Resume</option>
            <option>Certificate</option>
            <option>Other</option>
          </select>
        </label>
        <label className="grid gap-2 text-sm">
          File
          <input className="h-10 rounded-md border border-border bg-background px-3 py-2" type="file" onChange={(event) => setFile(event.target.files?.[0] ?? null)} />
        </label>
        <Button className="self-end" disabled={!employeeId || !file || upload.isPending} onClick={() => upload.mutate()}>
          {upload.isPending ? "Uploading..." : "Upload File"}
        </Button>
        {message && <p className="text-sm text-foreground/70 md:col-span-3">{message}</p>}
      </section>

      <section className="overflow-hidden rounded-lg border border-border bg-card">
        <table className="w-full text-left text-sm">
          <thead className="bg-muted">
            <tr>
              <th className="p-3">File</th>
              <th className="p-3">Type</th>
              <th className="p-3">Content</th>
              <th className="p-3">Size</th>
              <th className="p-3">Uploaded</th>
            </tr>
          </thead>
          <tbody>
            {(documents.data ?? []).map((document) => (
              <tr className="border-t border-border" key={document.id}>
                <td className="p-3 font-medium">{document.originalFilename}</td>
                <td className="p-3">{document.documentType}</td>
                <td className="p-3">{document.contentType}</td>
                <td className="p-3">{formatBytes(document.sizeBytes)}</td>
                <td className="p-3">{new Date(document.uploadedAt).toLocaleString()}</td>
              </tr>
            ))}
            {documents.data?.length === 0 && (
              <tr className="border-t border-border">
                <td className="p-3 text-foreground/70" colSpan={5}>No files uploaded for this employee yet.</td>
              </tr>
            )}
          </tbody>
        </table>
      </section>
    </div>
  );
}
